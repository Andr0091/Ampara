package com.example.ampara

import android.content.Context
import android.os.Build
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.data.remote.CofreIdentidadeOnline
import com.example.ampara.data.remote.ServicoSupabaseIdentidade
import com.example.ampara.data.repository.UsuarioRepository
import com.example.ampara.di.DatabaseModule
import dagger.Lazy
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

/** Opt-in, AVD isolado offline. Fase ler restaura os campos originais após conferir outro processo. */
class DadosPessoaisTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun editarEConfirmarNoRoom() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        check(args.getString("avdIsolado") == "Ampara_Offline_Retomada")
        check(Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk", ignoreCase = true))
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val cofre = CofreIdentidadeOnline(ctx)
        check(!ServicoSupabaseIdentidade(Lazy { error("Remoto proibido") }, cofre, ctx).temInternet())
        val repo = UsuarioRepository(DatabaseModule.provideDatabase(ctx).usuarioDao())
        val sessao = SessaoManager(ctx)
        val apoiador = args.getString("perfil") == "cuidador"
        val id = if (apoiador) "c4e02d9b-af66-43d3-a624-72dc9499d542" else "7eedb3ae-b093-4ce1-9231-36b2b5e0cd57"
        val antes = checkNotNull(repo.buscarUsuario(id))
        val prefs = ctx.getSharedPreferences("validacao_dados_pessoais", Context.MODE_PRIVATE)
        val novoNome = if (apoiador) "Teste Dados Cuidador" else "Teste Dados Assistido"
        val novoTelefone = "11987654321"
        val ler = args.getString("fase") == "ler"
        if (!ler) {
            if (prefs.contains("pendente")) {
                check(prefs.getString("pendente", null) == id && antes.nome == prefs.getString("nome", null)) {
                    "Conclua a leitura pendente antes de outra edição"
                }
            } else check(prefs.edit().putString("pendente", id).putString("nome", antes.nome)
                .putString("sobrenome", antes.sobrenome).putString("telefone", antes.telefone)
                .putString("sessao", sessao.usuarioIdAtual).putBoolean("apoiador", sessao.modoApoiadorAtivo).commit())
            sessao.usuarioIdAtual = id
            sessao.modoApoiadorAtivo = apoiador
            check(ctx.getSharedPreferences("ampara_sessao_prefs", Context.MODE_PRIVATE).edit().commit())
        } else {
            check(prefs.getString("pendente", null) == id && sessao.usuarioIdAtual == id)
            check(antes.nome == novoNome && antes.telefone == novoTelefone)
        }
        fun abrirDados() {
            val descricao = if (apoiador) "Perfil / Configurações" else "Perfil"
            compose.waitUntil(15_000) { compose.onAllNodesWithContentDescription(descricao).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription(descricao).performClick()
            compose.onNodeWithText("Dados Pessoais").performScrollTo().performClick()
            compose.onNodeWithText("Salvar alterações").assertIsDisplayed().assertIsNotEnabled()
        }
        ActivityScenario.launch(MainActivity::class.java).use {
            abrirDados()
            compose.onNodeWithText(if (ler) novoNome else antes.nome, useUnmergedTree = true).assertExists()
            if (!ler) {
                compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("")
                compose.onNodeWithText("Salvar alterações").assertIsNotEnabled()
                compose.onAllNodes(hasSetTextAction())[0].performTextReplacement(novoNome)
                compose.onAllNodes(hasSetTextAction())[1].performTextReplacement("Silva")
                compose.onAllNodes(hasSetTextAction())[2].performScrollTo().performTextReplacement(novoTelefone)
                compose.onNodeWithText("Salvar alterações").assertIsDisplayed().performClick()
                compose.waitUntil(10_000) { compose.onAllNodesWithText("Dados pessoais salvos.").fetchSemanticsNodes().isNotEmpty() }
                val salvo = checkNotNull(repo.buscarUsuario(id))
                check(salvo == antes.copy(nome = novoNome, sobrenome = "Silva", telefone = novoTelefone, atualizadoEm = salvo.atualizadoEm))
                compose.onNodeWithText("Salvar alterações").assertIsNotEnabled()
                compose.onNodeWithContentDescription("Voltar").performClick()
                compose.onNodeWithText("Dados Pessoais").performScrollTo().performClick()
                compose.onNodeWithText(novoNome, useUnmergedTree = true).assertExists()
            }
        }
        if (ler) {
            repo.atualizarDadosPessoais(id, checkNotNull(prefs.getString("nome", null)),
                prefs.getString("sobrenome", "").orEmpty(), prefs.getString("telefone", null))
            sessao.usuarioIdAtual = prefs.getString("sessao", null)
            sessao.modoApoiadorAtivo = prefs.getBoolean("apoiador", false)
            check(ctx.getSharedPreferences("ampara_sessao_prefs", Context.MODE_PRIVATE).edit().commit())
            check(prefs.edit().clear().commit())
        }
    }
}
