package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.compose.ui.graphics.Color
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Rule
import org.junit.Assert.*

/** Fases separadas: não cria contas nem apaga fixtures. */
class RedesignProcessoTest {
    @get:Rule val compose=createEmptyComposeRule()
    @Test fun preferenciasAutomaticasEmNovoProcesso(): Unit =runBlocking {
        val i=InstrumentationRegistry.getInstrumentation()
        check(InstrumentationRegistry.getArguments().getString("avdIsolado")=="Ampara_Integrada35")
        val c=EntryPointAccessors.fromApplication(i.targetContext,ComponentesTesteAlarmes::class.java)
        val p=i.targetContext.getSharedPreferences("redesign_fixture",0)
        when(InstrumentationRegistry.getArguments().getString("fase")) {
            "preparar" -> {
                check(!p.getBoolean("pendente",false))
                val id=checkNotNull(p.getString("a",null))
                val a=checkNotNull(c.banco().usuarioDao().buscarPorId(id))
                assertEquals("MEDIO",a.tamanhoFonte);assertTrue(a.altoContraste);assertTrue(a.modoEscuro)
                check(p.edit().putString("original",c.sessao().usuarioIdAtual).putBoolean("modo",c.sessao().modoApoiadorAtivo)
                    .putInt("pid",android.os.Process.myPid()).putBoolean("pendente",true).commit())
                c.sessao().usuarioIdAtual=id
                check(i.targetContext.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
            }
            "verificar", "restaurar" -> {
                check(p.getBoolean("pendente",false))
                try {
                    if(InstrumentationRegistry.getArguments().getString("fase")=="verificar") {
                        assertNotEquals(p.getInt("pid",0),android.os.Process.myPid())
                        assertEquals(p.getString("a",null),c.sessao().usuarioIdAtual)
                        val a=checkNotNull(c.banco().usuarioDao().buscarPorId(c.sessao().usuarioIdAtual!!))
                        assertEquals("MEDIO",a.tamanhoFonte);assertTrue(a.altoContraste);assertTrue(a.modoEscuro)
                        ActivityScenario.launch(MainActivity::class.java).use {
                            compose.waitUntil(25_000){compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty()}
                            compose.onNodeWithContentDescription("Perfil").performClick()
                            compose.estiloVisivel(a.nome,24f,Color.White)
                        }
                    }
                } finally {
                    c.sessao().usuarioIdAtual=p.getString("original",null);c.sessao().modoApoiadorAtivo=p.getBoolean("modo",false)
                    check(i.targetContext.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
                    c.alarmes().reconciliar();check(p.edit().putBoolean("pendente",false).commit())
                }
            }
            else -> error("Informar fase explícita")
        }
    }
}
