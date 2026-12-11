package com.example.ampara

import android.os.Bundle
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.data.remote.*
import com.example.ampara.data.repository.IdentidadeOnlineRepository
import com.example.ampara.data.repository.UsuarioRepository
import com.example.ampara.di.DatabaseModule
import com.example.ampara.di.SupabaseModule
import dagger.Lazy
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.logging.LogLevel
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/** Opt-in explícito; executar somente via adb -s no AVD isolado. Não exclui registros. */
class IdentidadeOnlineRealTest {
    @Test fun validarContaFicticiaPersistida() = runBlocking {
        val inst = InstrumentationRegistry.getInstrumentation()
        check(InstrumentationRegistry.getArguments().getString("avdIsolado") == "Ampara_Identidade_Teste")
        check(Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk"))
        val contexto = inst.targetContext
        val banco = DatabaseModule.provideDatabase(contexto)
        var etapa = "leitura local"
        try {
            val sessao = SessaoManager(contexto)
            val localId = checkNotNull(sessao.usuarioIdAtual)
            val usuarios = UsuarioRepository(banco.usuarioDao())
            val local = checkNotNull(usuarios.buscarUsuario(localId))
            check(local.nome == "Tested Amara Online" && local.senha == null && local.email == null)
            val cofre = CofreIdentidadeOnline(contexto)
            val antes = cofre.ler()
            val remotoId = checkNotNull(antes.vinculos[localId])
            check(antes.donoLocal == localId && antes.remotoId == remotoId && !antes.criacaoPendente)
            val cliente = SupabaseModule.provideSupabaseClient(cofre)
            val servico = ServicoSupabaseIdentidade(Lazy { cliente }, cofre, contexto)
            val repository = IdentidadeOnlineRepository(servico, cofre, usuarios)
            etapa = "restauração Auth e perfil"
            val validada = repository.verificar(localId)
            check(validada.confirmado && validada.remotoId == remotoId) { "Vínculo não confirmado" }
            val protegida = checkNotNull(cofre.ler().sessao)
            check(protegida.user?.id == remotoId)
            val arquivo = java.io.File(contexto.noBackupFilesDir, "identidade-online.enc")
            val bytes = arquivo.readBytes().toString(Charsets.ISO_8859_1)
            check(!bytes.contains(protegida.accessToken) && !bytes.contains(protegida.refreshToken))
            val evidencia = contexto.getSharedPreferences("validacao_identidade_ficticia", 0)
            val restauracao = InstrumentationRegistry.getArguments().getString("fase") == "restauracao"
            if (restauracao) {
                check(evidencia.getString("local", null) == localId)
                check(evidencia.getString("remoto", null) == remotoId)
                check(evidencia.getString("usuario", null) == local.toString())
            } else {
                check(evidencia.edit().putString("local", localId).putString("remoto", remotoId)
                    .putString("usuario", local.toString()).commit())
                etapa = "isolamento entre contas locais"
                val b = local.copy(id = UUID.randomUUID().toString(), nome = "Teste Ampara Local B")
                usuarios.criarUsuarioLocal(b)
                sessao.usuarioIdAtual = b.id
                try {
                    check(!repository.conectar(b.id, true, "assistido").confirmado)
                    check(cofre.ler().sessao?.user?.id == remotoId)
                    check(cofre.ler().donoLocal == localId)
                    check(usuarios.buscarUsuario(b.id) == b)
                } finally { sessao.usuarioIdAtual = localId }
                etapa = "RLS com segunda identidade fictícia"
                val outro = createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_PUBLISHABLE_KEY) {
                    defaultLogLevel = LogLevel.NONE
                    install(Postgrest)
                    install(Auth) { autoLoadFromStorage = false; autoSaveToStorage = false; alwaysAutoRefresh = false }
                }
                try {
                    outro.auth.awaitInitialization()
                    outro.auth.signInAnonymously()
                    val outroId = checkNotNull(outro.auth.currentUserOrNull()).id
                    check(outroId != remotoId)
                    outro.from("usuarios").insert(CriacaoPerfilRemoto(outroId, UUID.randomUUID().toString(), "Teste Ampara RLS B", "assistido", true))
                    val proprios = cliente.from("usuarios").select(Columns.list("id", "id_local")).decodeList<PerfilIdentidadeRemota>()
                    check(proprios.size == 1 && proprios.single().id == remotoId)
                    val terceiros = cliente.from("usuarios").select(Columns.list("id", "id_local")) {
                        filter { eq("id", outroId) }
                    }.decodeList<PerfilIdentidadeRemota>()
                    check(terceiros.isEmpty())
                    val terceirosB = outro.from("usuarios").select(Columns.list("id", "id_local")) {
                        filter { eq("id", remotoId) }
                    }.decodeList<PerfilIdentidadeRemota>()
                    check(terceirosB.isEmpty())
                    var negado = false
                    try {
                        cliente.from("usuarios").insert(CriacaoPerfilRemoto(UUID.randomUUID().toString(), UUID.randomUUID().toString(), "Teste Ampara RLS Negado", "assistido", true))
                    } catch (e: RestException) { check(e.statusCode == 403); negado = true }
                    check(negado) { "INSERT de terceiro não foi bloqueado" }
                    evidencia.edit().putString("remoto_rls_b", outroId).commit()
                } finally { outro.close() }
            }
            check(usuarios.buscarUsuario(localId) == local)
            check(cofre.ler().sessao?.user?.id == remotoId)
            inst.sendStatus(0, Bundle().apply {
                putString("evidencia", "fase=${if (restauracao) "restauracao" else "criacao"}; local=$localId; remoto=$remotoId; Room preservado; sessão protegida confirmada")
            })
            cliente.close()
        } catch (e: Throwable) {
            // RestException pode conter headers/token. Nunca repassar mensagem ou causa bruta.
            throw AssertionError("Falha em $etapa; ${e.javaClass.simpleName}" +
                if (e is RestException) "; HTTP ${e.statusCode}" else "")
        } finally { banco.close() }
    }
}
