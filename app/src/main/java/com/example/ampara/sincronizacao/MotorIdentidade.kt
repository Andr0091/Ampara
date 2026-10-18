package com.example.ampara.sincronizacao

import com.example.ampara.data.remote.*
import com.example.ampara.data.repository.IdentidadeOnlineRepository
import com.example.ampara.data.repository.UsuarioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/** Fila de identidade mínima no MESMO cofre atômico/criptografado. Nunca contém dados de saúde. */
class MotorIdentidade(
    private val cofre: PersistenciaIdentidadeOnline,
    private val usuarios: UsuarioRepository,
    private val remoto: IdentidadeOnlineRepository,
    private val contaAtual: () -> String?
) {
    private val mutex = Mutex()
    private val _estados = MutableStateFlow<Map<String, PedidoIdentidade>>(emptyMap())
    val estados = _estados.asStateFlow()
    fun atualizar() { _estados.value = cofre.ler().pedidos }
    private fun salvar(id: String, pedido: PedidoIdentidade) {
        cofre.alterar { it.copy(pedidos = it.pedidos + (id to pedido)) }
        atualizar()
    }
    suspend fun autorizar(id: String, papel: String) = mutex.withLock {
        check(contaAtual() == id) { "Conta alterada. Nenhum envio iniciado." }
        val local = checkNotNull(usuarios.buscarUsuario(id))
        check(local.excluidoEm == null && local.onBoardingConcluido && local.nome.isNotBlank())
        check(papel in setOf("assistido", "cuidador"))
        check(local.papelLocal == papel.uppercase()) { "O papel online deve corresponder ao cadastro local." }
        val registro = cofre.ler()
        check(registro.donoLocal == null || registro.donoLocal == id) { "Outra identidade está protegida neste aparelho." }
        val anterior = registro.pedidos[id]
        val pedido = if (anterior != null && (registro.remotoId != null || registro.criacaoPendente))
            anterior.copy(estado = "PENDENTE", tentativas = 0, mensagem = "Alterações pendentes: verificar vínculo mínimo.")
        else PedidoIdentidade(papel, local.nome, UUID.randomUUID().toString())
        salvar(id, pedido)
    }
    suspend fun suspender(id: String): Boolean = mutex.withLock {
        try {
            check(contaAtual() == id)
            cofre.alterar { registro ->
                val pedido = registro.pedidos[id]
                registro.copy(decisoes = registro.decisoes + (id to "LOCAL:v1:${java.time.Instant.now()}"),
                    pedidos = if (pedido == null) registro.pedidos else registro.pedidos +
                        (id to pedido.copy(estado = "SUSPENSO_LOCAL", mensagem = "Uso local selecionado. Solicitação online suspensa; identidade anterior preservada.")))
            }
            atualizar()
            true
        } catch (e: CancellationException) { throw e
        } catch (_: Exception) { false }
    }
    /** false significa retry controlado. CancellationException conserva ENVIANDO para recuperação. */
    suspend fun executar(id: String): Boolean = mutex.withLock {
        val pedido = cofre.ler().pedidos[id] ?: return@withLock true
        if (pedido.estado in setOf("CONCLUIDO", "BLOQUEADO", "AUTENTICACAO", "ERRO", "SUSPENSO_LOCAL")) return@withLock true
        if (contaAtual() != id) {
            salvar(id, pedido.copy(estado = "AGUARDANDO_CONTA", mensagem = "Operação preservada para sua conta de origem."))
            return@withLock true
        }
        val local = usuarios.buscarUsuario(id)
        if (local == null || local.excluidoEm != null || local.nome != pedido.nomeAutorizado) {
            salvar(id, pedido.copy(estado = "BLOQUEADO", mensagem = "Alteração local preservada. Confirme novamente a identidade; atualizações remotas de perfil estão bloqueadas."))
            return@withLock true
        }
        val tentativa = pedido.copy(estado = "ENVIANDO", tentativas = pedido.tentativas + 1, mensagem = "Sincronizando vínculo mínimo de identidade...")
        salvar(id, tentativa)
        val resultado = remoto.conectar(id, true, pedido.papel, contaAtual)
        val alterado = usuarios.buscarUsuario(id)?.nome != pedido.nomeAutorizado
        val estado = when {
            contaAtual() != id || resultado.codigo == CodigoIdentidade.CONTA_ALTERADA -> "AGUARDANDO_CONTA"
            resultado.confirmado && alterado -> "BLOQUEADO"
            resultado.confirmado -> "CONCLUIDO"
            resultado.codigo == CodigoIdentidade.AUTENTICACAO -> "AUTENTICACAO"
            resultado.codigo in setOf(CodigoIdentidade.BLOQUEADO, CodigoIdentidade.LOCAL) -> "BLOQUEADO"
            tentativa.tentativas >= 8 -> "ERRO"
            else -> "PENDENTE"
        }
        val mensagem = when (estado) {
            "CONCLUIDO" -> "Última sincronização concluída: somente vínculo mínimo de identidade. " + resultado.mensagem
            "BLOQUEADO" -> if (alterado) "Alterações locais preservadas. Atualização do perfil remoto bloqueada pelas permissões atuais." else resultado.mensagem
            "AUTENTICACAO" -> "É necessário entrar novamente. Identidade existente preservada; contas temporárias sem sessão não têm recuperação automática."
            "PENDENTE" -> if (resultado.codigo == CodigoIdentidade.SEM_REDE) "Sem conexão. Alterações pendentes de identidade." else "Não foi possível sincronizar. Nova tentativa controlada pendente."
            "AGUARDANDO_CONTA" -> "Operação preservada para sua conta de origem."
            else -> "Não foi possível sincronizar após oito tentativas. Verifique sua identidade e tente novamente."
        }
        salvar(id, tentativa.copy(estado = estado, mensagem = mensagem))
        estado != "PENDENTE"
    }
    suspend fun verificarAlteracaoLocal(id: String) = mutex.withLock {
        val pedido = cofre.ler().pedidos[id] ?: return@withLock
        if (pedido.estado == "CONCLUIDO" && usuarios.buscarUsuario(id)?.nome != pedido.nomeAutorizado)
            salvar(id, pedido.copy(estado = "BLOQUEADO", mensagem = "Alterações locais preservadas. O servidor não autoriza atualizar o nome remoto nesta etapa."))
        else atualizar()
    }
}
