package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.runtime.*
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.input.key.Key
import androidx.test.espresso.Espresso
import com.example.ampara.ui.screens.auth.onboarding.*
import com.example.ampara.ui.screens.auth.RegisterScreen
import com.example.ampara.ui.theme.AmparaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

class SegundaPassagemUiTest {
    @get:Rule val compose=createComposeRule()
    private fun tocar(texto:String) {
        val no=compose.onNodeWithText(texto)
        if(runCatching { no.assertIsDisplayed() }.isFailure) no.performScrollTo()
        no.performClick()
    }
    @Test fun cincoEtapasMascaraEdicaoAjudaEEscolhaDoCuidador() {
        var enviado:OnboardingDados?=null
        compose.setContent { AmparaTheme { OnboardingScreen(onNavigateToLogin={},onConcluirUsuarioPrincipal={_,_->error("Papel incorreto")},onConcluirApoiador={d,_->enviado=d}) } }
        compose.onNodeWithText("Idoso").assertExists();compose.onNodeWithText("Deficiência motora").assertExists()
        tocar("Perfil padrão");tocar("Continuar")
        compose.onNodeWithText("Nome completo").performTextReplacement("Teste estrutural")
        tocar("Próximo")
        compose.onNodeWithText("Qual o telefone de contato?").assertExists()
        compose.onNodeWithText("Telefone / Celular").performTextReplacement("21912345678")
        compose.onNodeWithText("Telefone / Celular").performTextInputSelection(TextRange(3,4))
        compose.onNodeWithText("Telefone / Celular").performTextInput("9")
        compose.onNodeWithText("Telefone / Celular").performTextInputSelection(TextRange(4))
        compose.onNodeWithText("Telefone / Celular").performKeyInput { pressKey(Key.Backspace) }
        tocar("Próximo")
        tocar("Não sei meu e-mail");compose.onNodeWithText("Preciso de ajuda").assertExists()
        tocar("Informar meu e-mail")
        compose.onNodeWithText("E-mail").performTextReplacement("  Pessoa@GMAIL.COM ")
        tocar("Próximo")
        tocar("Não, estou configurando para outra pessoa")
        compose.onNodeWithText("Quero ser um apoio").assertDoesNotExist()
        tocar("Continuar");compose.onNodeWithText("Etapa 5 de 5").assertExists()
        tocar("Quero ser um apoio");tocar("Continuar")
        compose.runOnIdle { assertTrue(enviado!!.ehApoiador);assertEquals("2192345678",enviado!!.telefone);assertEquals("pessoa@gmail.com",enviado!!.email);assertFalse(enviado!!.criarIdentidadeOnline) }
    }
    @Test fun termosReutilizadosPreservamCamposESenhaSemAceiteAutomatico() {
        var senhaRecebida:String?=null
        compose.setContent { AmparaTheme { RegisterScreen(onBack={},onNavigateToLogin={},onCriarConta={_,_,_,senha,_->senhaRecebida=senha}) } }
        compose.onNodeWithText("Nome").performTextReplacement("Nome mantido")
        compose.onNodeWithText("Sobrenome").performTextReplacement("Teste")
        compose.onNodeWithText("E-mail").performTextReplacement("fixture@exemplo.org")
        compose.onNodeWithText("Senha").performTextReplacement("Frase-ficticia-longa-123")
        compose.onNodeWithText("Confirmar senha").performTextReplacement("Frase-ficticia-longa-123")
        Espresso.closeSoftKeyboard()
        tocar("Termos de Uso e Política de Privacidade")
        compose.onNodeWithText("1. Aceitação dos Termos").assertExists()
        compose.onNodeWithText("Aceitar Termos").assertDoesNotExist()
        compose.onNodeWithContentDescription("Voltar").performClick()
        compose.onNodeWithText("Nome").assertTextContains("Nome mantido")
        compose.onAllNodesWithText("Criar conta").onLast().performScrollTo().assertIsNotEnabled()
        compose.onNode(isToggleable()).assertIsOff().performClick()
        compose.onAllNodesWithText("Criar conta").onLast().performScrollTo().performClick()
        compose.runOnIdle { assertTrue(senhaRecebida == "Frase-ficticia-longa-123") }
    }

    @Test fun senhaSoAvaliaDepoisDeDigitarEVisibilidadeIndependente() {
        var chamadas=0
        compose.setContent { AmparaTheme { RegisterScreen(onBack={},onNavigateToLogin={},onCriarConta={_,_,_,_,_->chamadas++}) } }
        compose.onNodeWithText("Senha fraca").assertDoesNotExist()
        compose.onNodeWithText("Nome").performTextReplacement("Fixture")
        compose.onNodeWithText("E-mail").performTextReplacement("fixture@exemplo.org")
        compose.onNodeWithText("Senha").performTextReplacement("curta")
        Espresso.closeSoftKeyboard()
        compose.onNodeWithText("Senha fraca").assertExists()
        compose.onNodeWithContentDescription("Mostrar senha").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Ocultar senha").assertExists().performClick()
        compose.onNodeWithContentDescription("Mostrar senha").assertExists()
        compose.onNodeWithContentDescription("Mostrar confirmação da senha").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Ocultar confirmação da senha").assertExists()
        compose.onNode(isToggleable()).performScrollTo().performClick()
        compose.onAllNodesWithText("Criar conta").onLast().performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("Senha").performScrollTo().performTextReplacement("abcdefghijkl")
        compose.onNodeWithText("Confirmar senha").performScrollTo().performTextReplacement("abcdefghijkl")
        Espresso.closeSoftKeyboard()
        compose.onNodeWithText("Senha média").assertExists()
        compose.onAllNodesWithText("Criar conta").onLast().performScrollTo().assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1,chamadas) }
        compose.onNodeWithText("Senha").performScrollTo().performTextReplacement("Frase-ficticia-longa-123")
        compose.onNodeWithText("Confirmar senha").performScrollTo().performTextReplacement("Frase-ficticia-longa-123")
        Espresso.closeSoftKeyboard()
        compose.onNodeWithText("Senha forte").assertExists()
        compose.onAllNodesWithText("Criar conta").onLast().performScrollTo().assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(2,chamadas) }
    }
}
