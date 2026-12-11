package com.example.ampara

import android.os.Build
import android.os.Bundle
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.remote.CofreIdentidadeOnline
import com.example.ampara.data.remote.ServicoSupabaseIdentidade
import com.example.ampara.data.repository.IdentidadeOnlineRepository
import com.example.ampara.data.repository.UsuarioRepository
import com.example.ampara.di.DatabaseModule
import dagger.Lazy
import kotlinx.coroutines.runBlocking
import org.junit.Test

/** Somente AVD novo e offline. Nunca instancia o cliente remoto nem cria Auth. */
class IdentidadeOfflineRetomadaTest {
    @Test fun preservarContaLocalSemInternet() = runBlocking {
        val inst = InstrumentationRegistry.getInstrumentation()
        val args = InstrumentationRegistry.getArguments()
        check(args.getString("avdIsolado") == "Ampara_Offline_Retomada")
        check(Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk"))
        val contexto = inst.targetContext
        val banco = DatabaseModule.provideDatabase(contexto)
        var etapa = "precondições offline"
        try {
            val usuarios = UsuarioRepository(banco.usuarioDao())
            val sessao = SessaoManager(contexto)
            val cofre = CofreIdentidadeOnline(contexto)
            var clienteSolicitado = false
            val servico = ServicoSupabaseIdentidade(Lazy {
                clienteSolicitado = true
                error("Cliente remoto proibido neste teste offline")
            }, cofre, contexto)
            check(servico.configurado)
            check(!servico.temInternet())
            val evidencia = contexto.getSharedPreferences("validacao_offline_retomada", 0)
            val id = "7eedb3ae-b093-4ce1-9231-36b2b5e0cd57"
            val fase = args.getString("fase")
            check(fase in setOf("inicial", "restauracao", "dados_persistidos"))
            val restauracao = fase != "inicial"
            if (!restauracao) {
                check(sessao.usuarioIdAtual == null && usuarios.buscarUsuario(id) == null)
                val antes = cofre.ler()
                check(antes.sessao == null && antes.donoLocal == null && antes.vinculos.isEmpty())
                val local = UsuarioEntity(
                    id = id, nome = "Teste Offline Retomada", sobrenome = "Ficticio",
                    dataNascimento = null, telefone = null, perfilAcessibilidade = "ELDER",
                    tamanhoFonte = "MEDIO", altoContraste = false, biometriaHabilitada = false,
                    modoAssistidoAtivo = true, onBoardingConcluido = true,
                    criadoEm = "2026-10-17T00:00:00Z", atualizadoEm = "2026-10-17T00:00:00Z",
                    excluidoEm = null
                )
                usuarios.criarUsuarioLocal(local)
                sessao.usuarioIdAtual = id
                val resultado = IdentidadeOnlineRepository(servico, cofre, usuarios)
                    .conectar(id, true, "assistido")
                check(!resultado.confirmado && resultado.mensagem.startsWith("Sem conexão confirmada."))
                check(usuarios.buscarUsuario(id) == local)
                check(evidencia.edit().putString("usuario", local.toString()).commit())
                // O runner termina o processo sem uma transição normal de Activity.
                // Aguardar as escritas apply() deste arquivo antes de encerrar a fase.
                check(contexto.getSharedPreferences("ampara_sessao_prefs", 0).edit().commit())
            } else {
                if (fase == "restauracao") {
                    etapa = "restauração da sessão local"
                    check(sessao.usuarioIdAtual == id)
                }
                etapa = "restauração do Room"
                check(checkNotNull(usuarios.buscarUsuario(id)).toString() == evidencia.getString("usuario", null))
            }
            etapa = "restauração do cofre sem identidade remota"
            val depois = cofre.ler()
            check(depois.sessao == null && depois.remotoId == null && depois.donoLocal == null)
            check(!depois.criacaoPendente && depois.vinculos.isEmpty())
            check(depois.decisoes[id]?.startsWith("ONLINE_TEMPORARIA_NOME_PAPEL:v1:") == true)
            check(!clienteSolicitado)
            inst.sendStatus(0, Bundle().apply {
                putString("evidencia", "offline; fase=$fase; Room preservado; decisão criptografada legível; cliente remoto não instanciado")
            })
        } catch (e: Throwable) {
            throw AssertionError("Validação offline não confirmada em $etapa; ${e.javaClass.simpleName}")
        } finally {
            banco.close()
        }
    }
}
