package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.ampara.ui.screens.auth.onboarding.OnboardingScreen
import com.example.ampara.ui.theme.AmparaTheme
import org.junit.Rule
import org.junit.Test

/** Somente interface: sem banco, cadastro de conta ou acesso remoto. */
class OnboardingEmailUiTest {
    @get:Rule val compose=createComposeRule()
    private fun tocar(texto:String) {
        val no=compose.onNodeWithText(texto)
        if(runCatching { no.assertIsDisplayed() }.isFailure) no.performScrollTo()
        no.performClick()
    }
    private fun etapa4() {
        compose.setContent { AmparaTheme { OnboardingScreen(onNavigateToLogin={},onConcluirUsuarioPrincipal={_,_->},onConcluirApoiador={_,_->}) } }
        tocar("Perfil padrão"); tocar("Continuar")
        compose.onNodeWithText("Nome completo").performTextReplacement("Pessoa fictícia")
        tocar("Próximo")
        compose.onNodeWithText("Telefone / Celular").performTextReplacement("11900000000")
        tocar("Próximo")
        compose.onNodeWithText("Etapa 4 de 5").assertExists()
    }
    @Test fun proximoExigeEmailValidoENormalizaOsTresDominios() {
        etapa4()
        for(entrada in listOf("", "pessoa@gmail", "pessoa@gmail.com.exemplo.org")) {
            compose.onNodeWithText("E-mail").performTextReplacement(entrada)
            tocar("Próximo")
            compose.onNodeWithText("Etapa 4 de 5").assertExists()
            compose.onNodeWithText("Informe um e-mail válido do Gmail, Outlook ou Hotmail para continuar.").assertExists()
        }
        for(dominio in listOf("GMAIL.COM","OUTLOOK.COM","HOTMAIL.COM")) {
            compose.onNodeWithText("E-mail").performTextReplacement(" Pessoa@$dominio ")
            tocar("Próximo")
            compose.onNodeWithText("Etapa 5 de 5").assertExists()
            tocar("Voltar")
            compose.onNodeWithText("E-mail").assertTextContains("pessoa@${dominio.lowercase()}")
        }
    }
    @Test fun continuarOfflineExigeEscolhaExplicita() {
        etapa4()
        tocar("Não sei meu e-mail")
        tocar("Continuar cadastro sem e-mail")
        compose.onNodeWithText("Etapa 5 de 5").assertExists()
    }
}
