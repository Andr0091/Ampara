package com.example.ampara.data.repository

import com.example.ampara.data.remote.*
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import io.github.jan.supabase.exceptions.RestException

@Singleton
class IdentidadeOnlineRepository @Inject constructor(
    private val servico: ServicoIdentidadeOnline,
    private val persistencia: PersistenciaIdentidadeOnline,
    private val usuarios: UsuarioRepository
) {
    private val mutex = Mutex()

    suspend fun registrarSomenteLocal(idLocal: String) = withContext(Dispatchers.IO) {
        runCatching {
            persistencia.alterar { it.copy(decisoes = it.decisoes + (idLocal to "LOCAL:v1:${Instant.now()}")) }
        }.isSuccess
    }

    suspend fun verificar(idLocal: String): ResultadoIdentidadeOnline = executar(idLocal, false, null)

    suspend fun conectar(idLocal: String, autorizado: Boolean, papel: String, contaAtual: (() -> String?)? = null): ResultadoIdentidadeOnline {
        if (!autorizado) return ResultadoIdentidadeOnline("Nenhum dado foi enviado. Uso somente neste aparelho.")
        if (papel !in setOf("assistido", "cuidador"))
            return ResultadoIdentidadeOnline("Escolha explicitamente seu papel antes de criar a identidade online.")
        return executar(idLocal, true, papel, contaAtual)
    }

    private suspend fun executar(idLocal: String, criar: Boolean, papel: String?, contaAtual: (() -> String?)? = null): ResultadoIdentidadeOnline = withContext(Dispatchers.IO) {
        mutex.withLock {
            fun confirmarConta() { if (contaAtual != null && contaAtual() != idLocal) throw ContaAlterada() }
            var etapa = "leitura local"
            try {
                withTimeout(20_000) {
                    confirmarConta()
                    val local = usuarios.buscarUsuario(idLocal)
                    if (local == null || local.id != idLocal || local.excluidoEm != null)
                        return@withTimeout ResultadoIdentidadeOnline("Conta local não confirmada. Nenhuma identidade online foi criada.")
                    if (criar) {
                        if (!local.onBoardingConcluido || local.nome.isBlank())
                            return@withTimeout ResultadoIdentidadeOnline("Conclua o nome e o onboarding local antes da conexão online.")
                        persistencia.alterar {
                            check(!it.criacaoPendente || it.donoLocal != idLocal ||
                                it.papeis[idLocal] == null || it.papeis[idLocal] == papel) { "Papel da tentativa pendente é diferente" }
                            it.copy(decisoes = it.decisoes + (idLocal to "ONLINE_TEMPORARIA_NOME_PAPEL:v1:${Instant.now()}"),
                                papeis = it.papeis + (idLocal to checkNotNull(papel)))
                        }
                    }
                    if (!servico.configurado) return@withTimeout ResultadoIdentidadeOnline(
                        "Uso local disponível. A conexão online ainda não está configurada.", codigo = CodigoIdentidade.BLOQUEADO)
                    var registro = persistencia.ler()
                    if (registro.donoLocal != null && registro.donoLocal != idLocal) return@withTimeout conflito()
                    if (!servico.temInternet()) return@withTimeout ResultadoIdentidadeOnline(
                        "Sem conexão. Alterações pendentes; sua conta local continua disponível.", codigo = CodigoIdentidade.SEM_REDE)
                    etapa = "restauração Auth"
                    confirmarConta()
                    var autenticada = servico.restaurar()
                    confirmarConta()
                    registro = persistencia.ler()
                    if (registro.donoLocal != null && registro.donoLocal != idLocal) return@withTimeout conflito()
                    if (autenticada == null) {
                        if (registro.remotoId != null || registro.criacaoPendente || idLocal in registro.vinculos)
                            return@withTimeout ResultadoIdentidadeOnline(
                                "Existe uma identidade ou tentativa online anterior sem sessão confirmada. " +
                                    "Uma nova identidade não será criada para evitar duplicação ou perda de acesso. O uso local permanece disponível.", codigo = CodigoIdentidade.AUTENTICACAO)
                        if (!criar) return@withTimeout ResultadoIdentidadeOnline("Uso somente neste aparelho. Nenhuma identidade online confirmada.")
                        // Reservar o proprietário ANTES de Auth. Uma resposta perdida não permite repetir sign-up.
                        persistencia.alterar { it.copy(donoLocal = idLocal, criacaoPendente = true) }
                        etapa = "criação Auth"
                        confirmarConta()
                        val criada = servico.criarAnonima()
                        confirmarConta()
                        autenticada = criada
                        persistencia.alterar { it.copy(remotoId = criada.id) }
                    }
                    val idRemoto = autenticada.id
                    if (registro.remotoId != null && registro.remotoId != idRemoto) return@withTimeout conflito()
                    etapa = "SELECT public.usuarios"
                    confirmarConta()
                    var perfil = servico.buscarPerfil(idRemoto)
                    confirmarConta()
                    if (perfil == null) {
                        val atual = persistencia.ler()
                        if (!criar || atual.donoLocal != idLocal || atual.remotoId != idRemoto)
                            return@withTimeout ResultadoIdentidadeOnline(
                                if (atual.donoLocal == idLocal && atual.remotoId == idRemoto)
                                    "O perfil online ainda não foi confirmado. Autorize uma nova tentativa com a mesma identidade."
                                else "Sessão online sem proprietário local confirmado. A vinculação está bloqueada; continue localmente.")
                        try {
                            etapa = "INSERT public.usuarios"
                            confirmarConta()
                            servico.inserirPerfil(CriacaoPerfilRemoto(idRemoto, idLocal, local.nome, checkNotNull(papel), onboardingConcluido = true))
                        } catch (e: CancellationException) { throw e
                        } catch (e: Exception) {
                            // A inserção pode ter sido concluída antes de uma resposta perdida.
                            confirmarConta()
                            perfil = servico.buscarPerfil(idRemoto)
                            if (perfil == null) throw e
                        }
                        etapa = "confirmação do perfil"
                        confirmarConta()
                        perfil = servico.buscarPerfil(idRemoto)
                    }
                    if (perfil?.id != idRemoto || perfil.idLocal != idLocal) return@withTimeout conflito()
                    confirmarConta()
                    persistencia.alterar {
                        it.copy(donoLocal = idLocal, remotoId = idRemoto, criacaoPendente = false,
                            vinculos = it.vinculos + (idLocal to idRemoto))
                    }
                    ResultadoIdentidadeOnline(
                        if (autenticada.anonima) "Identidade online temporária vinculada. Ainda não há método de recuperação configurado."
                        else "Identidade online vinculada e confirmada pelo servidor.", true, idRemoto, CodigoIdentidade.CONFIRMADO)
                }
            } catch (_: ContaAlterada) {
                ResultadoIdentidadeOnline("Conta alterada. Operação preservada para a conta de origem.", codigo = CodigoIdentidade.CONTA_ALTERADA)
            } catch (e: TimeoutCancellationException) {
                falha(etapa, e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                falha(etapa, e)
            }
        }
    }

    private class ContaAlterada : RuntimeException()

    private fun conflito() = ResultadoIdentidadeOnline(
        "Outra identidade online está reservada neste aparelho, ou o vínculo é diferente. " +
            "Ela não será encerrada ou substituída. Continue localmente; proteger a outra identidade ou gerenciar contas online exige uma etapa posterior.", codigo = CodigoIdentidade.BLOQUEADO)

    private fun falha(etapa: String, erro: Exception) = ResultadoIdentidadeOnline(
        "A conexão online não foi confirmada. Seus dados locais foram preservados. " +
            "Se Auth já criou a identidade, a sessão será reutilizada para tentar completar o vínculo. " +
            "Uma tentativa sem resposta confirmada pode precisar de análise antes de nova criação. " +
            "Detalhe técnico: $etapa; ${erro.javaClass.simpleName}" +
            (if (erro is RestException) "; HTTP ${erro.statusCode}" else "") + ".", codigo = classificarFalhaIdentidade((erro as? RestException)?.statusCode))
}

internal fun classificarFalhaIdentidade(http: Int?): CodigoIdentidade = when {
    http == 401 -> CodigoIdentidade.AUTENTICACAO
    http != null && http in 400..499 && http !in setOf(408, 429) -> CodigoIdentidade.BLOQUEADO
    else -> CodigoIdentidade.RETENTAR
}
