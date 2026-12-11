package com.example.ampara

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Process
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.remote.CofreIdentidadeOnline
import com.example.ampara.data.remote.ServicoSupabaseIdentidade
import com.example.ampara.di.DatabaseModule
import com.example.ampara.ui.theme.FontScale
import com.example.ampara.ui.theme.amparaTypography
import com.example.ampara.viewmodel.UsuarioViewModel
import dagger.Lazy
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

/** UI e Hilt reais, somente AVD isolado offline; preserva todas as linhas Room. */
class RestauracaoLocalUiTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun validarInicializacaoLocal() = runBlocking {
        val inst = InstrumentationRegistry.getInstrumentation()
        val args = InstrumentationRegistry.getArguments()
        check(args.getString("avdIsolado") == "Ampara_Offline_Retomada")
        check(Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk"))
        val ctx = inst.targetContext
        val db = DatabaseModule.provideDatabase(ctx)
        var etapa = "precondições"
        try {
            val cofre = CofreIdentidadeOnline(ctx)
            val antes = cofre.ler()
            check(antes.sessao == null && antes.remotoId == null && antes.vinculos.isEmpty())
            check(!ServicoSupabaseIdentidade(Lazy { error("Remoto proibido") }, cofre, ctx).temInternet())
            val a = checkNotNull(db.usuarioDao().buscarPorId("7eedb3ae-b093-4ce1-9231-36b2b5e0cd57"))
            check(a.nome == "Teste Offline Retomada" && a.excluidoEm == null && a.onBoardingConcluido)
            val sessao = SessaoManager(ctx)
            val fase = args.getString("fase")
            fun aguardarEscritas() {
                check(ctx.getSharedPreferences("ampara_sessao_prefs", Context.MODE_PRIVATE).edit().commit())
            }
            fun selecionar(usuario: UsuarioEntity, apoiador: Boolean) {
                sessao.modoApoiadorAtivo = apoiador
                sessao.usuarioIdAtual = usuario.id
                aguardarEscritas()
            }
            fun publico() {
                compose.waitUntil(15_000) {
                    compose.onAllNodesWithText("Qual desses perfis combina mais com você?").fetchSemanticsNodes().isNotEmpty()
                }
                compose.onAllNodesWithText(a.nome, substring = true).assertCountEquals(0)
                compose.onAllNodesWithText("Teste Sessao B", substring = true).assertCountEquals(0)
            }
            fun usuarioNaActivity(scenario: ActivityScenario<MainActivity>, esperado: UsuarioEntity) {
                compose.waitUntil(15_000) {
                    var confirmado = false
                    scenario.onActivity { activity ->
                        confirmado = activity.sessaoManager.usuarioIdState.value == esperado.id &&
                            ViewModelProvider(activity)[UsuarioViewModel::class.java].usuarioState.value == esperado
                    }
                    confirmado
                }
            }
            val b = a.copy(id = "c4e02d9b-af66-43d3-a624-72dc9499d542", nome = "Teste Sessao B",
                tamanhoFonte = "GRANDE", altoContraste = true, modoEscuro = true)
            when (fase) {
                "validar_a", "selecionar_a" -> {
                    if (fase == "selecionar_a") selecionar(a, false)
                    check(sessao.usuarioIdAtual == a.id)
                    etapa = "Activity/Hilt/Room/Home A offline"
                    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                        usuarioNaActivity(scenario, a)
                        compose.waitUntil(15_000) {
                            compose.onAllNodesWithText(a.nome, substring = true).fetchSemanticsNodes().isNotEmpty()
                        }
                        compose.onAllNodesWithText("Teste Sessao B", substring = true).assertCountEquals(0)
                        scenario.recreate()
                        usuarioNaActivity(scenario, a)
                    }
                }
                "selecionar_b", "validar_b" -> {
                    if (fase == "selecionar_b") {
                        db.usuarioDao().criarSeAusente(b)
                        selecionar(b, true)
                    }
                    check(sessao.usuarioIdAtual == b.id && sessao.modoApoiadorAtivo)
                    check(db.usuarioDao().buscarPorId(b.id) == b)
                    etapa = "Activity/Hilt/tema e destino apoiador B offline"
                    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                        usuarioNaActivity(scenario, b)
                        compose.waitUntil(15_000) {
                            compose.onAllNodesWithText("Olá, ${b.nome}").fetchSemanticsNodes().isNotEmpty()
                        }
                        compose.onNodeWithText("Ampara — Rede de Apoio").assertExists()
                        compose.onAllNodesWithText(a.nome, substring = true).assertCountEquals(0)
                        val layouts = mutableListOf<TextLayoutResult>()
                        compose.onNodeWithText("Olá, ${b.nome}").performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                        check(layouts.single().layoutInput.style.fontSize == amparaTypography(FontScale.GRANDE).displaySmall.fontSize)
                        check(layouts.single().layoutInput.style.color == Color.White)
                    }
                }
                "inexistente", "inativo", "onboarding_incompleto" -> {
                    val incompleto = fase == "onboarding_incompleto"
                    val invalido = a.copy(
                        id = if (incompleto) "3bdd169d-e322-488d-9b54-6c031b7b077e" else "029b067e-efba-47fb-a0f2-5093b3195d15",
                        nome = if (incompleto) "Teste Onboarding Pendente" else "Teste Inativo",
                        onBoardingConcluido = !incompleto,
                        excluidoEm = if (incompleto) null else "2026-10-17T00:00:00Z")
                    if (fase != "inexistente") db.usuarioDao().criarSeAusente(invalido)
                    val id = if (fase == "inexistente") "fixture-inexistente-232" else invalido.id
                    check(fase != "inexistente" || db.usuarioDao().buscarPorId(id) == null)
                    fun contarUsuarios(): Long = db.openHelper.readableDatabase.query("SELECT COUNT(*) FROM usuarios").use {
                        check(it.moveToFirst()); it.getLong(0)
                    }
                    val quantidadeAntes = contarUsuarios()
                    sessao.usuarioIdAtual = id
                    aguardarEscritas()
                    etapa = "sessão inválida segue fluxo público"
                    ActivityScenario.launch(MainActivity::class.java).use { publico() }
                    check(SessaoManager(ctx).usuarioIdAtual == if (incompleto) id else null)
                    check(db.usuarioDao().buscarPorId("fixture-inexistente-232") == null)
                    check(contarUsuarios() == quantidadeAntes)
                }
                "logout" -> {
                    selecionar(a, false)
                    etapa = "logout pela UI"
                    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                        usuarioNaActivity(scenario, a)
                        compose.waitUntil(15_000) { compose.onAllNodesWithContentDescription("Perfil").fetchSemanticsNodes().isNotEmpty() }
                        compose.onNodeWithContentDescription("Perfil").performClick()
                        compose.onNodeWithText("Sair da conta").performScrollTo().performClick()
                        publico()
                    }
                    check(SessaoManager(ctx).usuarioIdAtual == null)
                }
                "sem_sessao" -> {
                    etapa = "reinício após logout"
                    check(sessao.usuarioIdAtual == null)
                    ActivityScenario.launch(MainActivity::class.java).use { publico() }
                }
                "validar_c" -> {
                    etapa = "reabertura do cadastro feito pela UI offline"
                    val id = checkNotNull(ctx.getSharedPreferences("validacao_sessao_232", 0).getString("onboarding_id", null))
                    val c = checkNotNull(db.usuarioDao().buscarPorId(id))
                    check(c.nome == "Teste UI Offline C" && c.onBoardingConcluido && c.excluidoEm == null)
                    check(sessao.usuarioIdAtual == id)
                    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                        usuarioNaActivity(scenario, c)
                        compose.waitUntil(15_000) {
                            compose.onAllNodesWithText(c.nome, substring = true).fetchSemanticsNodes().isNotEmpty()
                        }
                        compose.onAllNodesWithText(a.nome, substring = true).assertCountEquals(0)
                        compose.onAllNodesWithText(b.nome, substring = true).assertCountEquals(0)
                    }
                }
                "onboarding_offline" -> {
                    check(sessao.usuarioIdAtual == null)
                    etapa = "onboarding offline pela UI"
                    val evidencia = ctx.getSharedPreferences("validacao_sessao_232", 0)
                    check(evidencia.getString("onboarding_id", null) == null)
                    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                        publico()
                        fun proximo() { compose.onNodeWithText("Próximo").performScrollTo().performClick() }
                        proximo()
                        compose.onNodeWithText("Nome completo").performTextReplacement("Teste UI Offline C")
                        proximo()
                        compose.onNodeWithText("Telefone / Celular").performTextReplacement("00000000000")
                        proximo()
                        compose.onNodeWithText("Não sei meu e-mail").performScrollTo().performClick()
                        compose.onNodeWithText("Continuar cadastro sem e-mail").performScrollTo().performClick()
                        compose.onNodeWithText("Continuar").performScrollTo().performClick()
                        compose.waitUntil(15_000) {
                            var pronto = false
                            scenario.onActivity { activity ->
                                pronto = ViewModelProvider(activity)[UsuarioViewModel::class.java].usuarioState.value?.nome == "Teste UI Offline C"
                            }
                            pronto
                        }
                        var idNovo: String? = null
                        scenario.onActivity { idNovo = it.sessaoManager.usuarioIdAtual }
                        check(idNovo != null && idNovo != a.id && idNovo != b.id)
                        val novo = checkNotNull(db.usuarioDao().buscarPorId(checkNotNull(idNovo)))
                        check(novo.nome == "Teste UI Offline C" && novo.onBoardingConcluido && novo.senha == null)
                        check(evidencia.edit().putString("onboarding_id", idNovo).commit())
                    }
                }
                else -> error("Fase não autorizada")
            }
            aguardarEscritas()
            check(db.usuarioDao().buscarPorId(a.id) == a)
            val depois = cofre.ler()
            check(depois.sessao == antes.sessao && depois.remotoId == antes.remotoId && depois.vinculos == antes.vinculos)
            check(depois.decisoes[a.id] == antes.decisoes[a.id])
            inst.sendStatus(0, Bundle().apply {
                putString("evidencia", "fase=$fase; pid=${Process.myPid()}; Activity/Room/StateFlow offline aprovados; A e cofre preservados")
            })
        } catch (e: Throwable) {
            throw AssertionError("Falha em $etapa; ${e.javaClass.simpleName}")
        } finally { db.close() }
    }
}
