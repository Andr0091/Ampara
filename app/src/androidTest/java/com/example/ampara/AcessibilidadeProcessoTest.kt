package com.example.ampara

import android.os.Process
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.model.enums.PerfilAcessibilidade
import com.example.ampara.ui.theme.textPrimaryLight
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AcessibilidadeProcessoTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun preferenciasPersistidasEmOutroProcesso() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val c = EntryPointAccessors.fromApplication(ctx, ComponentesTesteAlarmes::class.java)
        val p = ctx.getSharedPreferences("acessibilidade_36a_processo", 0)
        val fase = InstrumentationRegistry.getArguments().getString("fase")
        fun confirmar() = check(ctx.getSharedPreferences("ampara_sessao_prefs", 0).edit().commit())
        when (fase) {
            "preparar" -> {
                check(!p.getBoolean("pendente", false))
                val id = checkNotNull(ctx.getSharedPreferences("acessibilidade_36a_fixture", 0).getString("b", null))
                check(c.banco().usuarioDao().buscarPorId(id)?.nome == "Leitura 3.6 B")
                check(p.edit().putString("original", c.sessao().usuarioIdAtual)
                    .putBoolean("modo", c.sessao().modoApoiadorAtivo).putString("id", id)
                    .putInt("pid", Process.myPid()).putBoolean("pendente", true).commit())
                c.sessao().usuarioIdAtual = id
                confirmar(); c.alarmes().reconciliar()
            }
            "verificar", "restaurar" -> {
                check(p.getBoolean("pendente", false))
                try {
                    if (fase == "verificar") {
                        assertNotEquals(p.getInt("pid", 0), Process.myPid())
                        val id = p.getString("id", null)!!
                        assertEquals(id, c.sessao().usuarioIdAtual)
                        val conta = c.banco().usuarioDao().buscarPorId(id)!!
                        assertEquals(PerfilAcessibilidade.ELDER, PerfilAcessibilidade.deStringBanco(conta.perfilAcessibilidade))
                        assertEquals("PEQUENO", conta.tamanhoFonte)
                        assertFalse(conta.altoContraste); assertFalse(conta.modoEscuro)
                        ActivityScenario.launch(MainActivity::class.java).use {
                            compose.waitUntil(30_000) {
                                compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty()
                            }
                            compose.onNodeWithContentDescription("Perfil").performClick()
                            compose.estiloVisivel(conta.nome, 20.4f, textPrimaryLight)
                        }
                    }
                } finally {
                    c.sessao().usuarioIdAtual = p.getString("original", null)
                    c.sessao().modoApoiadorAtivo = p.getBoolean("modo", false)
                    confirmar(); c.alarmes().reconciliar()
                    check(p.edit().putBoolean("pendente", false).commit())
                }
            }
            else -> error("Informar fase preparar, verificar ou restaurar.")
        }
    }
}
