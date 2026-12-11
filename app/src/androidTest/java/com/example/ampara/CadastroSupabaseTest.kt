package com.example.ampara

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import com.example.ampara.ui.screens.auth.RegisterScreen
import com.example.ampara.ui.screens.auth.onboarding.*
import com.example.ampara.ui.theme.AmparaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

class CadastroSupabaseTest {
    @get:Rule val compose=createComposeRule()
    private val escolha="Salvar também meu perfil básico online."
    private fun tocar(texto:String)=compose.onNodeWithText(texto).performScrollTo().performClick()
    @Test fun cadastroExigeAdesaoEConservaEscolhaAoConsultarTermos() {
        var autorizado by mutableStateOf(false)
        compose.setContent { AmparaTheme { RegisterScreen(salvarOnline=autorizado,
            onSalvarOnlineChange={autorizado=it},onBack={},onNavigateToLogin={}) } }
        compose.onNodeWithText(escolha).performScrollTo().assertIsDisplayed()
        compose.runOnIdle { assertFalse(autorizado) }
        compose.onAllNodes(isToggleable()).onLast().performScrollTo().performClick()
        compose.runOnIdle { assertTrue(autorizado) }
        tocar("Termos de Uso e Política de Privacidade")
        compose.onNodeWithContentDescription("Voltar").performClick()
        compose.runOnIdle { assertTrue(autorizado) }
        compose.onAllNodes(isToggleable()).onLast().performScrollTo().performClick()
        compose.runOnIdle { assertFalse(autorizado) }
    }
    @Test fun onboardingEscolhaExplicitaSobreviveRecriacaoSemAutorizarPorPadrao() {
        var dados:OnboardingDados?=null
        val restore=StateRestorationTester(compose)
        restore.setContent { AmparaTheme { OnboardingScreen(onNavigateToLogin={},
            onConcluirUsuarioPrincipal={d,_->dados=d},onConcluirApoiador={_,_->error("Papel inesperado")}) } }
        tocar("Perfil padrão");tocar("Continuar")
        compose.onNodeWithText("Nome completo").performTextReplacement("Pessoa fictícia local")
        tocar("Próximo");compose.onNodeWithText("Telefone / Celular").performTextReplacement("21900000000")
        tocar("Próximo");tocar("Não sei meu e-mail");tocar("Continuar cadastro sem e-mail")
        tocar("Continuar");compose.runOnIdle { assertFalse(dados!!.criarIdentidadeOnline) }
        compose.onNode(isToggleable()).performScrollTo().performClick()
        restore.emulateSavedInstanceStateRestore()
        compose.onNode(isToggleable()).performScrollTo().assertIsOn()
        tocar("Continuar");compose.runOnIdle { assertTrue(dados!!.criarIdentidadeOnline) }
    }
}
