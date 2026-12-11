package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.UUID

class CadastroLocalFluxoTest {
    @get:Rule val compose=createEmptyComposeRule()
    private fun esperar(texto:String) { compose.waitUntil(30_000) { compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() } }
    private fun tocar(texto:String) {
        esperar(texto)
        val no=compose.onAllNodesWithText(texto).onLast()
        if(runCatching { no.assertIsDisplayed() }.isFailure) no.performScrollTo()
        no.performClick()
    }
    @Test fun cadastroNormalLocalConfirmaRoomTermosEDecisaoAntesDaHome():Unit=runBlocking {
        check(InstrumentationRegistry.getArguments().getString("avdIsolado")=="Ampara_Integrada27")
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val c=EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java)
        val original=c.sessao().usuarioIdAtual;val modo=c.sessao().modoApoiadorAtivo
        val remotoAntes=c.cofre().ler()
        val email="cadastro.${UUID.randomUUID()}@example.invalid"
        val senha="Ficticia-${UUID.randomUUID()}"
        try {
            c.sessao().usuarioIdAtual=null
            ActivityScenario.launch(MainActivity::class.java).use {
                tocar("Entrar ou criar conta");tocar("Criar conta")
                listOf("Nome" to "Cadastro fictício", "Sobrenome" to "Somente local", "E-mail" to email,
                    "Senha" to senha,"Confirmar senha" to senha).forEach { (label,valor) ->
                    compose.onNodeWithText(label).performScrollTo().performTextReplacement(valor)
                }
                Espresso.closeSoftKeyboard()
                // Dois checkboxes: aceite de Termos e adesão online. Apenas Termos é selecionado.
                compose.onAllNodes(isToggleable()).onFirst().performScrollTo().performClick()
                compose.onAllNodes(isToggleable()).onLast().assertIsOff()
                tocar("Criar conta");esperar("Personalize sua experiência")
                val id=checkNotNull(c.sessao().usuarioIdAtual)
                val usuario=checkNotNull(c.banco().usuarioDao().buscarPorId(id))
                assertEquals(email,usuario.email);assertTrue(usuario.onBoardingConcluido)
                c.banco().openHelper.readableDatabase.query(
                    "SELECT COUNT(*) FROM consentimentos WHERE usuarioId=? AND tipo='TERMOS_E_PRIVACIDADE' AND aceito=1",
                    arrayOf(id)).use { cursor -> assertTrue(cursor.moveToFirst());assertEquals(1,cursor.getInt(0)) }
                assertTrue(com.example.ampara.seguranca.CredenciaisLocais.protegida(usuario.senha))
                val registro=c.cofre().ler()
                assertTrue(registro.decisoes.getValue(id).startsWith("LOCAL:"))
                assertFalse(id in registro.pedidos)
                assertEquals(remotoAntes.remotoId,registro.remotoId)
                assertEquals(remotoAntes.vinculos,registro.vinculos)
                tocar("Agora não")
                compose.waitUntil(30_000){compose.onAllNodesWithTag("home-agenda").fetchSemanticsNodes().isNotEmpty()}
                it.recreate()
                compose.waitUntil(30_000){compose.onAllNodesWithTag("home-agenda").fetchSemanticsNodes().isNotEmpty()}
                assertEquals(id,c.sessao().usuarioIdAtual)
                assertTrue("Conta local alterada após recriação",usuario==c.banco().usuarioDao().buscarPorId(id))
            }
        } finally { c.sessao().usuarioIdAtual=original;c.sessao().modoApoiadorAtivo=modo }
    }
}
