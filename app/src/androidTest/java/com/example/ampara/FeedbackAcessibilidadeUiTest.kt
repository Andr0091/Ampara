package com.example.ampara

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.PlannerRepository
import com.example.ampara.data.repository.UsuarioRepository
import com.example.ampara.model.*
import com.example.ampara.model.enums.PerfilAcessibilidade as Perfil
import com.example.ampara.ui.theme.*
import com.example.ampara.viewmodel.PlannerViewModel
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.util.UUID

class FeedbackAcessibilidadeUiTest {
    @get:Rule val compose = createEmptyComposeRule()
    private fun esperar(texto: String) = compose.waitUntil(30_000) { compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    private fun perfil() {
        compose.waitUntil(30_000) { compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Perfil").performClick()
    }
    private fun tocar(texto: String) { esperar(texto); compose.onNodeWithText(texto).performScrollTo().performClick() }

    @Test fun feedbackAposRoomErroRealLeituraAmpliadaPerfisEIsolamento() = runBlocking {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val c = EntryPointAccessors.fromApplication(ctx, ComponentesTesteAlarmes::class.java)
        val original = c.sessao().usuarioIdAtual; val modo = c.sessao().modoApoiadorAtivo
        val repo = PlannerRepository(c.banco())
        val usuarios = UsuarioRepository(c.banco().usuarioDao())
        val idA = UUID.randomUUID().toString(); val idB = UUID.randomUUID().toString()
        val a = UsuarioEntity(idA,"Feedback fictício A","Teste",null,null,null,null,Perfil.VISUAL.perfil,"MEDIO",false,false,true,true,"2026","2026",null,papelLocal="ASSISTIDO")
        val b = a.copy(id=idB,nome="Feedback fictício B",perfilAcessibilidade=Perfil.AUDITION.perfil)
        fun selecionar(id: String?) { c.sessao().usuarioIdAtual=id;check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit()) }
        try {
            usuarios.criarUsuarioLocal(a);usuarios.criarUsuarioLocal(b)
            selecionar(idA)
            val dados=DadosLembrete("Ocorrência fictícia 3.6B","COMPROMISSO",null,"Detalhes reais da fixture",LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")),"23:59",false)
            val lembrete=repo.salvar(idA,UUID.randomUUID().toString(),dados,false)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                perfil();tocar("Acessibilidade")
                compose.waitUntil(15_000) { compose.onAllNodes(hasContentDescription("Vibração de interação") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
                compose.onNodeWithContentDescription("Vibração de interação").assertIsOff().performScrollTo().performClick()
                compose.onNodeWithContentDescription("Sons de interação").assertIsOff().performScrollTo().performClick()
                assertEquals(PreferenciasFeedback(true,true),AcessibilidadeFeedbackUtils.ler(ctx,idA))
                compose.onNodeWithContentDescription("Voltar").performClick()
                compose.onAllNodesWithText("Agenda").onLast().performClick()
                esperar("Ampliar leitura de ${dados.nome}")
                compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Ampliar leitura de ${dados.nome}"))
                compose.onNodeWithText("Ampliar leitura de ${dados.nome}").performClick()
                esperar("Leitura ampliada")
                val textos=mutableListOf<TextLayoutResult>()
                compose.onAllNodesWithText(dados.nome).onLast().performSemanticsAction(SemanticsActions.GetTextLayoutResult){it(textos)}
                assertTrue(textos.any {it.layoutInput.style.fontSize.value>=26})
                tocarDialogo("Fechar leitura")
                assertTrue(c.banco().checkinLembreteDao().buscarPorUsuario(idA).isEmpty())
                assertEquals("MEDIO",c.banco().usuarioDao().buscarPorId(idA)!!.tamanhoFonte)

                val o=Ocorrencias.gerar(lembrete,LocalDate.now()).single()
                compose.onNodeWithContentDescription("Confirmar ${dados.nome}").performClick()
                esperar("Concluído: Ocorrência confirmada no aparelho.")
                assertEquals(1,c.banco().checkinLembreteDao().buscarPorUsuario(idA).size)
                var vm: PlannerViewModel?=null
                scenario.onActivity {vm=ViewModelProvider(it)[PlannerViewModel::class.java]}
                // Mesmo ID: INSERT real viola PK do Room; não simula exceção de repository.
                scenario.onActivity {vm!!.salvar(idA,lembrete.id,dados.copy(nome="Não substituir"),false){}}
                esperar("Atenção: Não foi possível gravar no Room. Tente novamente.")
                assertEquals(lembrete,c.banco().lembreteDao().buscarPorId(lembrete.id))
                scenario.onActivity {vm!!.confirmar(idA,o)}
                compose.waitUntil(15_000){!vm!!.ocupado.value}
                compose.waitForIdle()
                compose.onNodeWithText("Concluído: Ocorrência confirmada no aparelho.").assertDoesNotExist()
                assertEquals(1,c.banco().checkinLembreteDao().buscarPorUsuario(idA).size)

                scenario.onActivity { activity ->
                    val view=activity.window.decorView
                    val chave=UUID.randomUUID().toString()
                    val primeira=AcessibilidadeFeedbackUtils.executar(view,idA,Perfil.VISUAL,TipoFeedback.ERRO,chave)
                    val segunda=AcessibilidadeFeedbackUtils.executar(view,idA,Perfil.VISUAL,TipoFeedback.ERRO,chave)
                    assertTrue(primeira.aceito);assertFalse(segunda.aceito)
                    InstrumentationRegistry.getInstrumentation().sendStatus(0,android.os.Bundle().apply {
                        putString("stream", "\nAPI 3.6B: vibracaoSolicitada=${primeira.vibracaoSolicitada}, somSolicitado=${primeira.somSolicitado}; percepcao fisica nao verificada.\n")
                    })
                    assertFalse(segunda.vibracaoSolicitada);assertFalse(segunda.somSolicitado)
                    assertFalse(AcessibilidadeFeedbackUtils.executar(view,idB,Perfil.VISUAL,TipoFeedback.ERRO,"outra-conta").aceito)
                }
                selecionar(idB);scenario.recreate()
                compose.waitUntil(30_000) {compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty()}
                assertFalse(AcessibilidadeFeedbackUtils.guardar(ctx,idA,PreferenciasFeedback()))
                assertEquals(PreferenciasFeedback(),AcessibilidadeFeedbackUtils.ler(ctx,idB))
                compose.onNodeWithText(dados.nome).assertDoesNotExist()
                perfil();tocar("Acessibilidade")
                compose.waitUntil(15_000){compose.onAllNodes(hasContentDescription("Vibração de interação") and isEnabled()).fetchSemanticsNodes().isNotEmpty()}
                compose.onNodeWithContentDescription("Vibração de interação").assertIsOff()
                compose.onNodeWithContentDescription("Sons de interação").assertIsOff()
                compose.onNodeWithContentDescription("Voltar").performClick()
                compose.onNodeWithText("Início").performClick()
                selecionar(idA)
                for (p in Perfil.entries) {
                    usuarios.atualizarUsuarioLocal(a.copy(perfilAcessibilidade=p.perfil))
                    scenario.recreate()
                    compose.waitUntil(30_000){compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty()}
                    compose.onAllNodesWithText("Agenda").onLast().performClick()
                    esperar("Dia anterior")
                    if (p==Perfil.ELDER) esperar("Toque no nome para editar. Confirmar registra só esta ocorrência.")
                    if (p==Perfil.MOTORA) {
                        compose.waitUntil(15_000) {compose.onNodeWithText("Dia anterior").fetchSemanticsNode().touchBoundsInRoot.height/ctx.resources.displayMetrics.density>=63}
                        val alvo=compose.onNodeWithText("Dia anterior").fetchSemanticsNode().touchBoundsInRoot
                        assertTrue(alvo.height/ctx.resources.displayMetrics.density>=63)
                    }
                    assertEquals("MEDIO",c.banco().usuarioDao().buscarPorId(idA)!!.tamanhoFonte)
                    assertEquals(PreferenciasFeedback(true,true),AcessibilidadeFeedbackUtils.ler(ctx,idA))
                    compose.onNodeWithText("Concluído: Ocorrência confirmada no aparelho.").assertDoesNotExist()
                }
                check(ctx.getSharedPreferences("feedback_36b_fixture",0).edit().putString("a",idA).commit())
            }
        } finally {
            selecionar(original);c.sessao().modoApoiadorAtivo=modo
            check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
            c.alarmes().reconciliar()
        }
    }
    private fun tocarDialogo(texto:String){esperar(texto);compose.onNodeWithText(texto).performClick()}
}
