package com.example.ampara

import android.os.Process
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Duas execuções explícitas; reutiliza apenas a conta fictícia do teste de onboarding. */
class CuidadorProcessoTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun restaurarCuidadorEmOutroProcesso() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val c = EntryPointAccessors.fromApplication(ctx, ComponentesTesteAlarmes::class.java)
        val prefs = ctx.getSharedPreferences("cuidador_35_processo", 0)
        fun persistirSessao() = check(ctx.getSharedPreferences("ampara_sessao_prefs", 0).edit().commit())
        when (InstrumentationRegistry.getArguments().getString("fase")) {
            "preparar" -> {
                check(!prefs.getBoolean("pendente", false)) { "Restaurar a sessão de teste anterior primeiro." }
                val id = checkNotNull(ctx.getSharedPreferences("cuidador_35_fixture", 0).getString("id", null))
                val conta = checkNotNull(c.banco().usuarioDao().buscarPorId(id))
                check(conta.cuidadorLocal && conta.onBoardingConcluido && conta.excluidoEm == null)
                check(prefs.edit().putString("original", c.sessao().usuarioIdAtual)
                    .putBoolean("modo", c.sessao().modoApoiadorAtivo).putString("id", id)
                    .putInt("pid", Process.myPid()).putBoolean("pendente", true).commit())
                c.sessao().usuarioIdAtual = id
                c.sessao().modoApoiadorAtivo = true
                persistirSessao()
                c.alarmes().reconciliar()
            }
            "verificar", "restaurar" -> {
                check(prefs.getBoolean("pendente", false))
                try {
                    if (InstrumentationRegistry.getArguments().getString("fase") == "verificar") {
                        assertNotEquals(prefs.getInt("pid", 0), Process.myPid())
                        val id = prefs.getString("id", null)!!
                        assertEquals(id, c.sessao().usuarioIdAtual)
                        assertTrue(c.banco().usuarioDao().buscarPorId(id)!!.cuidadorLocal)
                        ActivityScenario.launch(MainActivity::class.java).use {
                            compose.waitUntil(35_000) {
                                compose.onAllNodesWithText("Ampara — Cuidador").fetchSemanticsNodes().isNotEmpty()
                            }
                            compose.onNodeWithText("Agenda").assertDoesNotExist()
                            compose.onNodeWithContentDescription("Perfil / Configurações").performClick()
                            compose.waitUntil(15_000) {
                                compose.onAllNodesWithText("Cuidador fictício 3.5").fetchSemanticsNodes().isNotEmpty()
                            }
                        }
                    }
                } finally {
                    c.sessao().usuarioIdAtual = prefs.getString("original", null)
                    c.sessao().modoApoiadorAtivo = prefs.getBoolean("modo", false)
                    persistirSessao()
                    c.alarmes().reconciliar()
                    check(prefs.edit().putBoolean("pendente", false).commit())
                }
            }
            else -> error("Informar fase=preparar, verificar ou restaurar.")
        }
    }
}
