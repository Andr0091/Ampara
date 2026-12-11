package com.example.ampara

import android.os.Process
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.ui.theme.*
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class FeedbackProcessoTest {
    @get:Rule val compose=createEmptyComposeRule()
    @Test fun preferenciasEContaAposProcessoNovo()=runBlocking {
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val c=EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java)
        val p=ctx.getSharedPreferences("feedback_36b_processo",0)
        fun confirmar()=check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
        when(InstrumentationRegistry.getArguments().getString("fase")) {
            "preparar" -> {
                check(!p.getBoolean("pendente",false))
                val id=checkNotNull(ctx.getSharedPreferences("feedback_36b_fixture",0).getString("a",null))
                check(c.banco().usuarioDao().buscarPorId(id)?.nome=="Feedback fictício A")
                check(p.edit().putString("original",c.sessao().usuarioIdAtual).putBoolean("modo",c.sessao().modoApoiadorAtivo)
                    .putString("id",id).putInt("pid",Process.myPid()).putBoolean("pendente",true).commit())
                c.sessao().usuarioIdAtual=id;confirmar();c.alarmes().reconciliar()
            }
            "verificar","restaurar" -> {
                check(p.getBoolean("pendente",false))
                try {
                    if(InstrumentationRegistry.getArguments().getString("fase")=="verificar") {
                        assertNotEquals(p.getInt("pid",0),Process.myPid())
                        val id=p.getString("id",null)!!
                        assertEquals(id,c.sessao().usuarioIdAtual)
                        assertEquals(PreferenciasFeedback(true,true),AcessibilidadeFeedbackUtils.ler(ctx,id))
                        assertEquals("MEDIO",c.banco().usuarioDao().buscarPorId(id)!!.tamanhoFonte)
                        assertEquals(1,c.banco().checkinLembreteDao().buscarPorUsuario(id).size)
                        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                            compose.waitUntil(30_000){compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty()}
                            scenario.onActivity { activity ->
                                val vibrator=activity.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
                                val audio=activity.getSystemService(android.media.AudioManager::class.java)
                                val notificacoes=activity.getSystemService(android.app.NotificationManager::class.java)
                                InstrumentationRegistry.getInstrumentation().sendStatus(0,android.os.Bundle().apply {
                                    putString("stream","\nAmbiente 3.6B: vibrador=${vibrator?.hasVibrator()}, permissaoVibrate=${activity.checkSelfPermission(android.Manifest.permission.VIBRATE)}, hapticoView=${activity.window.decorView.isHapticFeedbackEnabled}, modoToque=${audio?.ringerMode}, filtroInterrupcao=${notificacoes?.currentInterruptionFilter}.\n")
                                })
                            }
                            compose.onNodeWithText("Concluído: Ocorrência confirmada no aparelho.").assertDoesNotExist()
                            compose.onNodeWithContentDescription("Perfil").performClick()
                            compose.waitUntil(15_000){compose.onAllNodesWithText("Acessibilidade").fetchSemanticsNodes().isNotEmpty()}
                            compose.onNodeWithText("Acessibilidade").performScrollTo().performClick()
                            compose.waitUntil(15_000){compose.onAllNodesWithContentDescription("Vibração de interação").fetchSemanticsNodes().isNotEmpty()}
                            compose.onNodeWithContentDescription("Vibração de interação").assertIsOn()
                            compose.onNodeWithContentDescription("Sons de interação").assertIsOn()
                        }
                    }
                } finally {
                    c.sessao().usuarioIdAtual=p.getString("original",null);c.sessao().modoApoiadorAtivo=p.getBoolean("modo",false)
                    confirmar();c.alarmes().reconciliar();check(p.edit().putBoolean("pendente",false).commit())
                }
            }
            else -> error("Informar fase preparar, verificar ou restaurar.")
        }
    }
}
