package com.example.ampara

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Process
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.data.remote.CofreIdentidadeOnline
import com.example.ampara.di.DatabaseModule
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Test

/** Fases explícitas, somente no AVD persistente de validação. Não cria Auth. */
class SessaoLocalProcessoTest {
    @Test fun diagnosticarPersistencia() = runBlocking {
        val inst = InstrumentationRegistry.getInstrumentation()
        val args = InstrumentationRegistry.getArguments()
        check(args.getString("avdIsolado") == "Ampara_Offline_Retomada")
        check(Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk"))
        val ctx = inst.targetContext
        val db = DatabaseModule.provideDatabase(ctx)
        var etapa = "precondições"
        try {
            val id = "7eedb3ae-b093-4ce1-9231-36b2b5e0cd57"
            val local = checkNotNull(db.usuarioDao().buscarPorId(id))
            check(local.nome == "Teste Offline Retomada" && local.excluidoEm == null && local.onBoardingConcluido)
            val cofreAntes = CofreIdentidadeOnline(ctx).ler()
            check(cofreAntes.sessao == null && cofreAntes.remotoId == null)
            val prefs = ctx.getSharedPreferences("ampara_sessao_prefs", Context.MODE_PRIVATE)
            val sessao = SessaoManager(ctx)
            val fase = args.getString("fase")
            val arquivo = File(ctx.applicationInfo.dataDir, "shared_prefs/ampara_sessao_prefs.xml")
            if (fase == "gravar_sem_espera" || fase == "gravar_confirmado") {
                etapa = "gravação e leitura em memória"
                check(sessao.usuarioIdAtual == null || sessao.usuarioIdAtual == id)
                sessao.usuarioIdAtual = id
                check(prefs.getString("usuario_id_atual", null) == id)
                check(sessao.usuarioIdState.value == id && SessaoManager(ctx).usuarioIdAtual == id)
                if (fase == "gravar_confirmado") {
                    etapa = "aguardar arquivo real"
                    val limite = System.nanoTime() + 5_000_000_000
                    while ((!arquivo.exists() || !arquivo.readText().contains(id)) && System.nanoTime() < limite) {
                        Thread.sleep(20)
                    }
                    check(arquivo.exists() && arquivo.readText().contains(id))
                }
            } else {
                check(fase == "ler")
                etapa = "leitura da preferência persistida"
                check(prefs.getString("usuario_id_atual", null) == id)
                etapa = "inicialização do StateFlow"
                check(sessao.usuarioIdAtual == id && sessao.usuarioIdState.value == id)
                check(arquivo.exists() && arquivo.readText().contains(id))
            }
            check(db.usuarioDao().buscarPorId(id) == local)
            check(CofreIdentidadeOnline(ctx).ler() == cofreAntes)
            inst.sendStatus(0, Bundle().apply {
                putString("evidencia", "fase=$fase; pid=${Process.myPid()}; prefs=${prefs.javaClass.simpleName}; memória/StateFlow/Room confirmados; arquivo=${arquivo.exists()}; cofre preservado")
            })
        } catch (e: Throwable) {
            throw AssertionError("Falha em $etapa; ${e.javaClass.simpleName}")
        } finally { db.close() }
    }
}
