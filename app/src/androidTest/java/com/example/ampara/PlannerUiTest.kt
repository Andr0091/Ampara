package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.di.DatabaseModule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.util.UUID

class PlannerUiTest {
    @get:Rule val compose=createEmptyComposeRule()

    @Test fun criarEditarConfirmarEExcluirPelaInterface() = runBlocking {
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        // Application agora inicia o agendador e o singleton antes da Activity.
        // Usar a mesma sessão observável da UI, não uma segunda instância em memória.
        val sessao=dagger.hilt.android.EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java).sessao()
        val anterior=sessao.usuarioIdAtual
        val apoiador=sessao.modoApoiadorAtivo
        val db=DatabaseModule.provideDatabase(ctx)
        val id="planner-ui-${UUID.randomUUID()}"
        val nome="Consulta de rotina"
        val editado="$nome reagendada"
        val quantidadeAntes=db.openHelper.readableDatabase.query("SELECT COUNT(*) FROM lembretes").use{it.moveToFirst();it.getLong(0)}
        try {
            db.usuarioDao().criarSeAusente(UsuarioEntity(id,"Teste Planner UI","Fictício",null,null,null,null,"PADRAO","MEDIO",false,false,true,true,"2026-10-17","2026-10-17",null))
            sessao.modoApoiadorAtivo=false;sessao.usuarioIdAtual=id
            check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                compose.waitUntil(20_000){compose.onAllNodesWithText("Agenda").fetchSemanticsNodes().isNotEmpty()}
                compose.onAllNodesWithText("Agenda").onFirst().performClick()
                compose.waitUntil(10_000){compose.onAllNodesWithContentDescription("Criar lembrete").fetchSemanticsNodes().isNotEmpty()}
                compose.onNodeWithContentDescription("Criar lembrete").performClick()
                capturaDemo(compose,"09-criar-lembrete","Salvar lembrete")
                // O formulário original usa texto de placeholder; localização pelo campo editável.
                compose.onAllNodes(hasSetTextAction())[0].performTextReplacement(nome)
                compose.onNodeWithText("HH:mm").performTextReplacement("23:59")
                compose.onNodeWithText("Salvar lembrete").performScrollTo().performClick()
                compose.waitUntil(15_000){compose.onAllNodesWithText(nome).fetchSemanticsNodes().isNotEmpty()}
                val criado=db.lembreteDao().buscarPorUsuario(id).single()
                assertEquals(LocalDate.now(),com.example.ampara.model.Ocorrencias.inicio(criado)?.toLocalDate())
                assertEquals("23:59",criado.horario)
                compose.onNodeWithText(nome).performClick()
                compose.onAllNodes(hasSetTextAction())[0].performTextReplacement(editado)
                compose.onNodeWithText("Salvar lembrete").performScrollTo().performClick()
                compose.waitUntil(15_000){compose.onAllNodesWithText(editado).fetchSemanticsNodes().isNotEmpty()}
                assertEquals(criado.id,db.lembreteDao().buscarPorUsuario(id).single().id)
                compose.onNodeWithContentDescription("Confirmar $editado").performClick()
                compose.waitUntil(15_000){compose.onAllNodesWithText("Concluído").fetchSemanticsNodes().isNotEmpty()}
                val registro=db.checkinLembreteDao().buscarPorUsuario(id).single()
                assertNotNull(registro.dataHoraConfirmacao);assertEquals(editado,registro.nomeLembrete)
                compose.onNodeWithText("Histórico de lembretes").performClick()
                compose.onNodeWithText(editado).assertExists()
                capturaDemo(compose,"10-historico-registro","Programado:")
                compose.onNodeWithText("Programado:",substring=true).assertExists()
                scenario.recreate()
                compose.waitUntil(15_000){compose.onAllNodesWithText(editado).fetchSemanticsNodes().isNotEmpty()}
                compose.onNodeWithContentDescription("Voltar").performClick()
                compose.onNodeWithContentDescription("Excluir $editado").performClick()
                compose.onNodeWithText("Excluir",useUnmergedTree=true).performClick()
                compose.waitUntil(15_000){compose.onAllNodesWithText("Nenhum lembrete neste dia").fetchSemanticsNodes().isNotEmpty()}
                compose.onNodeWithText("Histórico de lembretes").performClick()
                compose.onNodeWithText(editado).assertExists()
                assertFalse(db.lembreteDao().buscarPorId(criado.id)!!.ativo)
                assertEquals(registro,db.checkinLembreteDao().buscarPorId(registro.id))
            }
            assertEquals(quantidadeAntes+1,db.openHelper.readableDatabase.query("SELECT COUNT(*) FROM lembretes").use{it.moveToFirst();it.getLong(0)})
        } finally {
            // Só restaura a seleção anterior; não limpa dados de nenhuma conta.
            sessao.modoApoiadorAtivo=apoiador;sessao.usuarioIdAtual=anterior
            check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
            db.close()
        }
    }
}
