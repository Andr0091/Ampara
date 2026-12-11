package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.EntryPointAccessors
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.UsuarioRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.UUID

class SegurancaUiTest {
    @get:Rule val compose=createEmptyComposeRule()
    @Test fun loginLogoutDadosPessoaisETrocaRealDeContas()=runBlocking {
        val ctx=InstrumentationRegistry.getInstrumentation().targetContext
        val c=EntryPointAccessors.fromApplication(ctx,ComponentesTesteAlarmes::class.java)
        val original=c.sessao().usuarioIdAtual;val modo=c.sessao().modoApoiadorAtivo
        val repo=UsuarioRepository(c.banco().usuarioDao())
        val segredo="Fixture-tela-segura-33"
        fun user(nome:String,papel:String):UsuarioEntity { val id=UUID.randomUUID().toString();return UsuarioEntity(id,nome,"Fictício",null,null,"$id@empresa.org",segredo,"PADRAO","MEDIO",false,false,papel=="ASSISTIDO",true,"2026","2026",null,papelLocal=papel) }
        val a=user("Fictício A","ASSISTIDO");val b=user("Fictício B","CUIDADOR")
        fun esperar(texto:String)=compose.waitUntil(35_000){compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()}
        fun login(email:String) {
            esperar("Entrar ou criar conta");compose.onNodeWithText("Entrar ou criar conta").performClick()
            esperar("Entrar")
            compose.onAllNodes(hasSetTextAction())[0].performTextReplacement(email)
            compose.onAllNodes(hasSetTextAction())[1].performTextReplacement(segredo)
            compose.onNodeWithText("Entrar").performScrollTo().performClick()
        }
        try {
            repo.criarUsuarioLocal(a);repo.criarUsuarioLocal(b)
            c.sessao().encerarSessao();ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit()
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                login(a.email!!)
                compose.waitUntil(35_000){compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty()}
                compose.onAllNodesWithText("Agenda").onLast().performClick()
                esperar("Histórico de lembretes")
                compose.onNodeWithText("Histórico de lembretes").performClick()
                esperar("Histórico de lembretes")
                compose.onNodeWithContentDescription("Voltar").performClick()
                esperar("Histórico de lembretes")
                compose.onNodeWithContentDescription("Perfil").performClick()
                esperar("Dados Pessoais");compose.onNodeWithText("Dados Pessoais").performScrollTo().performClick()
                esperar("Salvar alterações")
                compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("Fictício A protegido")
                compose.onAllNodes(hasSetTextAction())[1].performTextReplacement("Apoiador")
                compose.onNodeWithText("Salvar alterações").performClick()
                compose.waitUntil(15_000){runBlocking { repo.buscarUsuario(a.id)?.sobrenome=="Apoiador" }}
                assertFalse(repo.buscarUsuario(a.id)!!.cuidadorLocal)
                esperar("Concluído: Dados pessoais salvos e conferidos.")
                compose.waitUntil(15_000) {
                    compose.onAllNodesWithText("Concluído: Dados pessoais salvos e conferidos.").fetchSemanticsNodes().isEmpty()
                }
                compose.onNodeWithContentDescription("Voltar").performClick()
                // Regressão 3.8: aceite só retorna após releitura real do Room.
                val aceitesAntes=c.banco().consentimentoDao().buscarPorUsuario(a.id).size
                compose.onNodeWithText("Termos e Privacidade").performScrollTo().performClick()
                esperar("Aceitar Termos")
                compose.onNodeWithText("Aceitar Termos").performScrollTo().performClick()
                esperar("Dados Pessoais")
                assertEquals(aceitesAntes+1,c.banco().consentimentoDao().buscarPorUsuario(a.id).size)
                // Recriação conserva a subtela/perfil e o mesmo proprietário.
                scenario.recreate()
                esperar("Dados Pessoais")
                assertEquals(a.id,c.sessao().usuarioIdAtual)
                compose.onNodeWithContentDescription("Voltar").performClick()
                compose.waitUntil(35_000){compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty()}
                compose.onNodeWithContentDescription("Perfil").performClick()
                esperar("Sair da conta");compose.onNodeWithText("Sair da conta").performScrollTo().performClick()
                login(b.email!!)
                compose.waitUntil(35_000){c.sessao().usuarioIdAtual==b.id}
                assertTrue("Papel persistido do cuidador",repo.buscarUsuario(b.id)!!.cuidadorLocal)
                assertTrue("Modo em memória corresponde ao papel persistido",c.sessao().modoApoiadorAtivo)
                compose.waitUntil(35_000){compose.onAllNodesWithContentDescription("Perfil / Configurações").fetchSemanticsNodes().isNotEmpty()}
                compose.onNodeWithContentDescription("Perfil / Configurações").performClick()
                esperar("Fictício B");compose.onNodeWithText("Fictício B").assertExists()
                compose.onNodeWithText("Fictício A protegido").assertDoesNotExist()
                assertTrue(c.sessao().usuarioIdAtual==b.id);assertTrue(repo.buscarUsuario(b.id)!!.cuidadorLocal)
                compose.onNodeWithText("Sair da conta").performScrollTo().performClick()
                login(a.email!!)
                compose.waitUntil(35_000){compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty()}
                compose.onNodeWithContentDescription("Perfil").performClick()
                esperar("Fictício A protegido")
                compose.onNodeWithText("Fictício B").assertDoesNotExist()
                assertEquals(a.id,c.sessao().usuarioIdAtual)
                assertFalse(c.sessao().modoApoiadorAtivo)
            }
        } finally {
            c.sessao().usuarioIdAtual=original;c.sessao().modoApoiadorAtivo=modo
            check(ctx.getSharedPreferences("ampara_sessao_prefs",0).edit().commit())
            c.alarmes().reconciliar()
        }
    }
}
