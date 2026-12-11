package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.TextLayoutResult
import com.example.ampara.ui.screens.auth.onboarding.*
import com.example.ampara.ui.theme.AmparaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import androidx.compose.runtime.*
import com.example.ampara.ui.screens.auth.RegisterScreen

class OnboardingAcessibilidadeTest {
    @get:Rule val compose=createComposeRule()
    private fun tocar(texto:String) { compose.onNodeWithText(texto).performScrollTo().performClick() }
    private fun fonte(texto:String,esperado:Float) {
        val resultados=mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(texto).performScrollTo().performSemanticsAction(SemanticsActions.GetTextLayoutResult){it(resultados)}
        assertEquals(esperado,resultados.single().layoutInput.style.fontSize.value,.02f)
    }
    @Test fun modoProvisorioPerfisRestauracaoEErroSemConclusao() {
        val restore=StateRestorationTester(compose)
        restore.setContent { AmparaTheme { OnboardingScreen(onNavigateToLogin={},onConcluirUsuarioPrincipal={_,erro->erro("Falha de teste: tente novamente.")},onConcluirApoiador={_,_->error("Papel incorreto")}) } }
        val titulo="Qual desses perfis combina mais com você?"
        fonte(titulo,31.2f)
        compose.onNodeWithText("Continuar").performScrollTo().assertIsNotEnabled()
        for((perfil,tamanho) in listOf("Perfil padrão" to 24f,"Idoso" to 27.6f,"Deficiência auditiva" to 24f,"Deficiência motora" to 27.6f,"Deficiência visual" to 31.2f)) {
            tocar(perfil); fonte(titulo,tamanho)
            if(perfil=="Deficiência motora") compose.onNodeWithText(perfil).assertHeightIsAtLeast(64.dp)
        }
        tocar("Continuar");fonte("Como devemos te chamar?",31.2f)
        compose.onNodeWithText("Nome completo").performTextReplacement("Fixture visual")
        restore.emulateSavedInstanceStateRestore()
        fonte("Como devemos te chamar?",31.2f)
        compose.onNodeWithText("Nome completo").assertTextContains("Fixture visual")
        tocar("Voltar");fonte(titulo,31.2f);tocar("Continuar")
        tocar("Próximo");fonte("Qual o telefone de contato?",31.2f)
        compose.onNodeWithText("Telefone / Celular").performTextReplacement("21900000000")
        tocar("Próximo");fonte("Qual é o seu e-mail?",31.2f)
        tocar("Não sei meu e-mail");tocar("Continuar cadastro sem e-mail")
        fonte("É você que vai usar o aplicativo?",31.2f)
        tocar("Continuar");compose.onNodeWithText("Falha de teste: tente novamente.").assertExists()
        fonte("É você que vai usar o aplicativo?",31.2f)
    }

    @Test fun cuidadorNaoRecebePresetDoAssistidoESairDescartaPrevia() {
        var dados:OnboardingDados?=null
        var login by mutableStateOf(false)
        compose.setContent { AmparaTheme {
            if(login) RegisterScreen(onBack={login=false},onNavigateToLogin={})
            else OnboardingScreen(onNavigateToLogin={login=true},onConcluirUsuarioPrincipal={_,_->},onConcluirApoiador={d,_->dados=d})
        } }
        tocar("Deficiência visual");tocar("Continuar")
        compose.onNodeWithText("Nome completo").performTextReplacement("Cuidador fixture")
        tocar("Próximo");compose.onNodeWithText("Telefone / Celular").performTextReplacement("21900000000")
        tocar("Próximo");tocar("Não sei meu e-mail");tocar("Continuar cadastro sem e-mail")
        tocar("Não, estou configurando para outra pessoa");tocar("Continuar");tocar("Quero ser um apoio");tocar("Continuar")
        compose.runOnIdle { assertEquals("PADRAO",dados!!.perfil.name);assertEquals("MEDIO",dados!!.tamanhoFonte);assertFalse(dados!!.altoContraste) }
        tocar("Entrar ou criar conta")
        compose.runOnIdle { assertTrue(login) }
        val resultados=mutableListOf<TextLayoutResult>()
        compose.onAllNodesWithText("Criar conta").onFirst().performScrollTo().performSemanticsAction(SemanticsActions.GetTextLayoutResult){it(resultados)}
        assertEquals(26f,resultados.single().layoutInput.style.fontSize.value,.02f)
        compose.onNodeWithContentDescription("Voltar").performClick()
        fonte("Qual desses perfis combina mais com você?",31.2f)
        compose.onNodeWithText("Continuar").performScrollTo().assertIsNotEnabled()
    }
}
