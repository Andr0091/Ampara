package com.example.ampara

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.UsuarioRepository
import com.example.ampara.model.enums.PerfilAcessibilidade as Perfil
import com.example.ampara.ui.theme.textPrimaryLight
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.UUID

internal fun ComposeTestRule.estiloVisivel(texto: String, fonte: Float, cor: Color) {
    waitUntil(25_000) { onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    onNodeWithText(texto).performScrollTo()
    waitUntil(25_000) {
        if (onAllNodesWithText(texto).fetchSemanticsNodes().isEmpty()) false else {
            val resultados = mutableListOf<TextLayoutResult>()
            onNodeWithText(texto).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(resultados) }
            resultados.any { kotlin.math.abs(it.layoutInput.style.fontSize.value - fonte) < .02f && it.layoutInput.style.color == cor }
        }
    }
    onNodeWithText(texto).assertIsDisplayed()
}

class AcessibilidadeUiTest {
    @get:Rule val compose = createEmptyComposeRule()
    private fun esperar(texto: String) = compose.waitUntil(30_000) { compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    private fun tocar(texto: String) {
        esperar(texto)
        val node=compose.onNodeWithText(texto)
        if (runCatching { node.assertIsDisplayed() }.isFailure) node.performScrollTo()
        node.performClick()
    }
    private fun capturar(nome: String) { capturaDemo(compose,"app-$nome") }
    private fun salvo(c:ComponentesTesteAlarmes,id:String,teste:(UsuarioEntity)->Boolean) {
        compose.waitUntil(20_000) { runBlocking { c.banco().usuarioDao().buscarPorId(id)?.let(teste)==true } }
        compose.waitUntil(15_000) { compose.onAllNodesWithText("Salvando preferência…").fetchSemanticsNodes().isEmpty() }
        compose.waitForIdle()
    }
    @Test fun preferenciasAutomaticasPerfisTrocaDeContaERecriacao(): Unit = runBlocking {
        check(InstrumentationRegistry.getArguments().getString("avdIsolado")=="Ampara_Integrada35")
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val c=EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java)
        val original=c.sessao().usuarioIdAtual;val modo=c.sessao().modoApoiadorAtivo
        val repo=UsuarioRepository(c.banco().usuarioDao())
        val a=UsuarioEntity(UUID.randomUUID().toString(),"Demonstração Ampara","",null,null,null,null,"padrao","MEDIO",false,false,true,true,"2026","2026",null,papelLocal="ASSISTIDO")
        val b=a.copy(id=UUID.randomUUID().toString(),nome="Outra conta fictícia",perfilAcessibilidade=Perfil.ELDER.perfil,tamanhoFonte="PEQUENO")
        repo.criarUsuarioLocal(a);repo.criarUsuarioLocal(b)
        val planner=com.example.ampara.data.repository.PlannerRepository(c.banco())
        repeat(6) { n -> planner.salvar(a.id,UUID.randomUUID().toString(),com.example.ampara.model.DadosLembrete("Exemplo ${n+1}","COMPROMISSO",null,null,
            java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")),"00:0$n",false),false) }
        try {
            c.sessao().usuarioIdAtual=a.id
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                compose.waitUntil(30_000) { compose.onAllNodesWithTag("home-agenda").fetchSemanticsNodes().isNotEmpty() }
                esperar("Exemplo 1")
                compose.onNodeWithText("Exemplo 4").assertDoesNotExist()
                compose.onNodeWithTag("home-agenda").assertIsDisplayed()
                compose.onNodeWithTag("home-historico").assertIsDisplayed()
                val density=ctx.resources.displayMetrics.density
                assertTrue(compose.onNodeWithTag("home-agenda").fetchSemanticsNode().touchBoundsInRoot.height/density>=63)
                compose.onNodeWithTag("ara-fab").assertDoesNotExist()
                compose.onNodeWithText("Toque para falar com a Ara").assertDoesNotExist()
                capturar("01-home")
                compose.onNodeWithTag("home-agenda").performClick()
                compose.waitUntil(20_000) { compose.onAllNodesWithContentDescription("Excluir Exemplo 1").fetchSemanticsNodes().isNotEmpty() }
                for (controle in listOf("Criar lembrete", "Excluir Exemplo 1", "Confirmar Exemplo 1")) {
                    val area=compose.onNodeWithContentDescription(controle).fetchSemanticsNode().touchBoundsInRoot
                    assertTrue(controle,area.width/density>=47 && area.height/density>=47)
                }
                capturar("03-agenda")
                compose.onNodeWithContentDescription("Excluir Exemplo 1").performClick();tocar("Excluir")
                esperar("Lembrete excluído. Histórico preservado.")
                compose.onNodeWithText("Início").performClick()
                compose.waitUntil(15_000) { compose.onAllNodesWithTag("home-agenda").fetchSemanticsNodes().isNotEmpty() }
                compose.onNodeWithTag("home-agenda").performClick()
                compose.onNodeWithText("Lembrete excluído. Histórico preservado.").assertDoesNotExist()
                compose.onNodeWithText("Histórico").performClick();esperar("Histórico de lembretes");capturar("02-historico")
                compose.onNodeWithContentDescription("Perfil").performClick();esperar("Dados Pessoais")
                compose.onNodeWithText("Identidade online").assertDoesNotExist()
                capturar("04-ajustes")
                tocar("Dados Pessoais");esperar("E-mail cadastrado")
                compose.onNodeWithText("E-mail cadastrado").performScrollTo()
                compose.onNodeWithText("E-mail não informado. Alteração exige verificação de identidade.").assertExists()
                capturar("05-dados-pessoais")
                compose.onNodeWithContentDescription("Voltar").performClick();tocar("Acessibilidade")
                esperar("Perfil de Acessibilidade")
                compose.onNodeWithText("As alterações são aplicadas e salvas automaticamente nesta conta.").assertDoesNotExist()
                compose.onNodeWithText("Selecionar um perfil aplica uma sugestão inicial. Depois, ajuste fonte e contraste como preferir.").assertDoesNotExist()
                capturar("acessibilidade-perfis")
                compose.onNodeWithText("Salvar Configurações").assertDoesNotExist()
                tocar(Perfil.VISUAL.label)
                salvo(c,a.id){it.tamanhoFonte=="EXTRA_GRANDE" && it.altoContraste && Perfil.deStringBanco(it.perfilAcessibilidade)==Perfil.VISUAL}
                compose.onNodeWithText("Preferências salvas.").assertDoesNotExist()
                compose.onNodeWithText(Perfil.VISUAL.label).assertIsSelected()
                compose.onNodeWithContentDescription("Tamanho da fonte: Grande").performScrollTo().performClick()
                salvo(c,a.id){it.tamanhoFonte=="GRANDE" && it.altoContraste}
                compose.onNodeWithContentDescription("Modo escuro").performScrollTo().performClick()
                salvo(c,a.id){it.modoEscuro}
                scenario.recreate()
                compose.onNodeWithContentDescription("Tamanho da fonte: Grande").performScrollTo().assertIsSelected()
                compose.onNodeWithContentDescription("Modo escuro").performScrollTo().assertIsOn()
                capturar("06-acessibilidade")
                tocar(Perfil.MOTORA.label)
                salvo(c,a.id){Perfil.deStringBanco(it.perfilAcessibilidade)==Perfil.MOTORA && it.tamanhoFonte=="GRANDE" && !it.altoContraste}
                compose.waitUntil(15_000){compose.onNodeWithContentDescription("Voltar").fetchSemanticsNode().touchBoundsInRoot.height/density>=63}
                assertTrue(compose.onNodeWithContentDescription("Voltar").fetchSemanticsNode().touchBoundsInRoot.width/density>=63)
                capturar("07-perfil-motor")
                tocar(Perfil.AUDITION.label);salvo(c,a.id){Perfil.deStringBanco(it.perfilAcessibilidade)==Perfil.AUDITION && it.tamanhoFonte=="MEDIO"}
                tocar(Perfil.ELDER.label);salvo(c,a.id){Perfil.deStringBanco(it.perfilAcessibilidade)==Perfil.ELDER && it.tamanhoFonte=="GRANDE"}
                tocar(Perfil.PADRAO.label);salvo(c,a.id){Perfil.deStringBanco(it.perfilAcessibilidade)==Perfil.PADRAO && it.tamanhoFonte=="MEDIO"}
                // Falha real e restrita à fixture: auto-save deve reverter a prévia e permitir retry.
                val sql=c.banco().openHelper.writableDatabase
                sql.execSQL("CREATE TRIGGER redesign_preferencia_abort BEFORE UPDATE ON usuarios WHEN NEW.id='${a.id}' BEGIN SELECT RAISE(ABORT,'Falha de teste'); END")
                try {
                    compose.onNodeWithContentDescription("Alto contraste").performScrollTo().performClick()
                    esperar("Não foi possível confirmar a operação. Tente novamente.")
                    compose.onNodeWithContentDescription("Alto contraste").assertIsOff()
                    assertFalse(c.banco().usuarioDao().buscarPorId(a.id)!!.altoContraste)
                } finally { sql.execSQL("DROP TRIGGER IF EXISTS redesign_preferencia_abort") }
                tocar("Tentar novamente");salvo(c,a.id){it.altoContraste}
                compose.onNodeWithContentDescription("Vibração de interação").performScrollTo().performClick()
                assertTrue(com.example.ampara.ui.theme.AcessibilidadeFeedbackUtils.ler(ctx,a.id).tatil)
                compose.onNodeWithContentDescription("Voltar").performClick()
                compose.estiloVisivel(a.nome,24f,Color.White)
                val antes=c.banco().usuarioDao().buscarPorId(a.id)
                c.sessao().usuarioIdAtual=b.id
                scenario.recreate()
                compose.waitUntil(20_000){compose.onAllNodesWithText(b.nome).fetchSemanticsNodes().isNotEmpty() || compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty()}
                if (compose.onAllNodesWithText("Dados Pessoais").fetchSemanticsNodes().isEmpty()) compose.onNodeWithContentDescription("Perfil").performClick()
                compose.estiloVisivel(b.nome,20.4f,textPrimaryLight)
                compose.onNodeWithText(a.nome).assertDoesNotExist()
                tocar("Acessibilidade");compose.onNodeWithContentDescription("Tamanho da fonte: Pequeno").performScrollTo().assertIsSelected()
                assertEquals(antes,c.banco().usuarioDao().buscarPorId(a.id))
                check(ctx.getSharedPreferences("redesign_fixture",0).edit().putString("a",a.id).commit())
                compose.onNodeWithContentDescription("Voltar").performClick()
            }
        } finally {
            c.banco().openHelper.writableDatabase.execSQL("DROP TRIGGER IF EXISTS redesign_preferencia_abort")
            c.sessao().usuarioIdAtual=original;c.sessao().modoApoiadorAtivo=modo
            check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit());c.alarmes().reconciliar()
        }
    }
}
