package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class CuidadorFluxoTest {
    @get:Rule val compose = createEmptyComposeRule()
    private fun esperar(texto: String) = compose.waitUntil(35_000) {
        compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()
    }
    private fun tocar(texto: String) {
        esperar(texto)
        compose.onNodeWithText(texto).performScrollTo().performClick()
    }

    @Test fun onboardingCuidadorConfiguracoesRedeERecriacao() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val c = EntryPointAccessors.fromApplication(ctx, ComponentesTesteAlarmes::class.java)
        val original = c.sessao().usuarioIdAtual
        val modo = c.sessao().modoApoiadorAtivo
        val evidencia = ctx.getSharedPreferences("cuidador_35_fixture", 0)
        try {
            c.sessao().encerarSessao()
            check(ctx.getSharedPreferences("ampara_sessao_prefs", 0).edit().commit())
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                esperar("Qual desses perfis combina mais com você?")
                tocar("Perfil padrão")
                tocar("Continuar")
                esperar("Como devemos te chamar?")
                compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("Cuidador fictício 3.5")
                tocar("Próximo")
                compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("11900000000")
                tocar("Próximo")
                tocar("Não sei meu e-mail")
                tocar("Continuar cadastro sem e-mail") // Caminho offline explícito.
                tocar("Não, estou configurando para outra pessoa")
                tocar("Continuar")
                tocar("Quero ser um apoio")
                esperar("Quero ser um apoio")
                compose.onAllNodes(hasSetTextAction()).assertCountEquals(0) // Código decorativo removido.
                tocar("Continuar")
                esperar("Ampara — Cuidador")
                capturaDemo(compose,"13-home-cuidador","Ampara — Cuidador")
                val id = c.sessao().usuarioIdAtual!!
                evidencia.edit().putString("id", id).commit()
                assertEquals("CUIDADOR", c.banco().usuarioDao().buscarPorId(id)!!.papelLocal)
                compose.onNodeWithText("Agenda").assertDoesNotExist()
                compose.onNodeWithText("Ara").assertDoesNotExist()
                tocar("Consultar acompanhamento")
                esperar("Solicitar vínculo")
                capturaDemo(compose,"14-rede-apoio","Solicitar vínculo")
                com.example.ampara.model.AcaoRedeApoio.entries.forEach { acao ->
                    compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(acao.titulo))
                    compose.onNodeWithText(acao.titulo).performClick()
                    esperar(acao.titulo + " — indisponível")
                    compose.onNodeWithText("Entendi").performClick()
                }
                assertTrue(c.banco().redeApoioDao().buscarPorUsuario(id).isEmpty())
                compose.onNodeWithContentDescription("Voltar").performClick()
                esperar("Ampara — Cuidador")
                compose.onNodeWithContentDescription("Perfil / Configurações").performClick()
                compose.onNodeWithText("Voz e Saudações").assertDoesNotExist()
                tocar("Dados Pessoais")
                esperar("Salvar alterações")
                compose.onAllNodes(hasSetTextAction())[0].assertTextContains("Cuidador fictício 3.5")
                compose.onNodeWithContentDescription("Voltar").performClick()
                tocar("Acessibilidade")
                compose.onNodeWithContentDescription("Voltar").performClick()
                compose.onNodeWithText("Início").performClick()
                esperar("Ampara — Cuidador")
                scenario.recreate()
                esperar("Ampara — Cuidador")
                assertEquals(id, c.sessao().usuarioIdAtual)
                assertEquals("CUIDADOR", c.banco().usuarioDao().buscarPorId(id)!!.papelLocal)
            }
        } finally {
            c.sessao().usuarioIdAtual = original
            c.sessao().modoApoiadorAtivo = modo
            check(ctx.getSharedPreferences("ampara_sessao_prefs", 0).edit().commit())
            c.alarmes().reconciliar()
        }
    }

    @Test fun onboardingUsoProprioConcluiNoRoomEAbreHome() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val c = EntryPointAccessors.fromApplication(ctx, ComponentesTesteAlarmes::class.java)
        val original = c.sessao().usuarioIdAtual
        val modo = c.sessao().modoApoiadorAtivo
        try {
            c.sessao().encerarSessao()
            check(ctx.getSharedPreferences("ampara_sessao_prefs", 0).edit().commit())
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                esperar("Qual desses perfis combina mais com você?")
                tocar("Deficiência visual"); tocar("Continuar")
                compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("Assistido estrutural fictício")
                tocar("Próximo")
                compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("21900000000")
                tocar("Próximo"); tocar("Não sei meu e-mail")
                tocar("Continuar cadastro sem e-mail")
                tocar("Sim, sou eu que vou usar"); tocar("Continuar")
                compose.waitUntil(35_000) { compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty() }
                val id = c.sessao().usuarioIdAtual!!
                val usuario = c.banco().usuarioDao().buscarPorId(id)!!
                assertEquals("ASSISTIDO", usuario.papelLocal)
                assertTrue(usuario.onBoardingConcluido)
                assertEquals("EXTRA_GRANDE",usuario.tamanhoFonte)
                assertTrue(usuario.altoContraste)
                compose.onNodeWithText("Assistido estrutural fictício", substring=true).assertExists()
                scenario.recreate()
                compose.waitUntil(35_000) { compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty() }
                assertEquals(id,c.sessao().usuarioIdAtual)
            }
        } finally {
            c.sessao().usuarioIdAtual=original
            c.sessao().modoApoiadorAtivo=modo
            check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
            c.alarmes().reconciliar()
        }
    }

    @Test fun sessaoInexistenteRetornaAoFluxoPublico() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val c = EntryPointAccessors.fromApplication(ctx, ComponentesTesteAlarmes::class.java)
        val original = c.sessao().usuarioIdAtual
        val modo = c.sessao().modoApoiadorAtivo
        try {
            val inexistente = "fixture-cuidador-35-inexistente"
            assertNull(c.banco().usuarioDao().buscarPorId(inexistente))
            c.sessao().usuarioIdAtual = inexistente
            check(ctx.getSharedPreferences("ampara_sessao_prefs", 0).edit().commit())
            ActivityScenario.launch(MainActivity::class.java).use {
                esperar("Qual desses perfis combina mais com você?")
                assertNull(c.sessao().usuarioIdAtual)
                compose.onNodeWithText("Cuidador fictício 3.5").assertDoesNotExist()
                compose.onNodeWithText("Ampara — Cuidador").assertDoesNotExist()
                assertNull(c.banco().usuarioDao().buscarPorId(inexistente))
            }
        } finally {
            c.sessao().usuarioIdAtual = original
            c.sessao().modoApoiadorAtivo = modo
            check(ctx.getSharedPreferences("ampara_sessao_prefs", 0).edit().commit())
            c.alarmes().reconciliar()
        }
    }
}
