package com.example.ampara

import android.app.NotificationManager
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AlarmeNavegacaoTest {
    @get:Rule val compose = createEmptyComposeRule()
    @Test fun toqueAbreOcorrenciaSemConfirmar() {
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val prefs=ctx.getSharedPreferences("validacao_alarmes_32",0)
        val id=checkNotNull(prefs.getString("rebootId",null))
        val c=EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java)
        val conta=c.sessao().usuarioIdAtual!!
        val antes=runBlocking { c.banco().checkinLembreteDao().buscarPorUsuario(conta) }
        val aviso=ctx.getSystemService(NotificationManager::class.java).activeNotifications.single { it.tag?.contains(id)==true }
        aviso.notification.contentIntent.send()
        compose.waitUntil(15_000) { compose.onAllNodesWithText("Confirmar ocorrência").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Confirmar ocorrência").assertIsDisplayed()
        compose.onNodeWithText("Programado: ${prefs.getString("rebootHora",null)}. A notificação não confirma a ocorrência.").assertIsDisplayed()
        assertTrue(compose.onAllNodesWithText("Reboot fictício 3.2").fetchSemanticsNodes().isNotEmpty())
        assertEquals(antes,runBlocking { c.banco().checkinLembreteDao().buscarPorUsuario(conta) })
    }
}
