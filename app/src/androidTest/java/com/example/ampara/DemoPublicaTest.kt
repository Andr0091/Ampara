package com.example.ampara

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.rememberNavController
import androidx.test.espresso.Espresso
import com.example.ampara.ui.screens.SplashScreen
import com.example.ampara.ui.screens.auth.RegisterScreen
import com.example.ampara.ui.screens.auth.onboarding.OnboardingScreen
import com.example.ampara.ui.theme.AmparaTheme
import org.junit.Rule
import org.junit.Test

class DemoPublicaTest {
    @get:Rule val compose=createComposeRule()
    private fun tocar(texto:String) { compose.onNodeWithText(texto).performScrollTo().performClick() }
    @Test fun capturasDasTelasPublicasReaisSemCriarConta() {
        var tela by mutableStateOf(0)
        compose.setContent { AmparaTheme(darkTheme=false) {
            when(tela) {
                0 -> SplashScreen(rememberNavController(),onSplashFinished={})
                1 -> OnboardingScreen(onNavigateToLogin={tela=2},onConcluirUsuarioPrincipal={_,_->},onConcluirApoiador={_,_->})
                3 -> com.example.ampara.ui.screens.core.home.HomeScreen(userName="Helena Demonstração",
                    pendingReminders=emptyList(),onOpenAgenda={},onOpenHistory={},onOpenProfile={},
                    onConfirmReminder={},onNavigate={})
                else -> RegisterScreen(onBack={},onNavigateToLogin={})
            }
        } }
        capturaDemo(compose,"01-splash","Carregando...")
        compose.runOnIdle { tela=1 }
        capturaDemo(compose,"02-onboarding-1-inicial","Qual desses perfis")
        tocar("Perfil padrão")
        compose.onNodeWithText("Qual desses perfis combina mais com você?").performScrollTo()
        capturaDemo(compose,"03-onboarding-1-padrao","Qual desses perfis")
        tocar("Continuar")
        compose.onNodeWithText("Nome completo").performTextReplacement("Helena Demonstração")
        tocar("Próximo")
        compose.onNodeWithText("Telefone / Celular").performTextReplacement("21900000000")
        tocar("Próximo"); Espresso.closeSoftKeyboard()
        capturaDemo(compose,"04-onboarding-4","Qual é o seu e-mail?")
        tocar("Não sei meu e-mail");tocar("Continuar cadastro sem e-mail")
        capturaDemo(compose,"05-onboarding-5","É você que vai usar")
        tocar("Entrar ou criar conta")
        capturaDemo(compose,"06-cadastro","Criar conta")
        tocar("Termos de Uso e Política de Privacidade")
        capturaDemo(compose,"07-termos","1. Aceitação dos Termos")
        compose.runOnIdle { tela=3 }
        capturaDemo(compose,"home-vazia","Você está em dia com tudo por hoje.")
    }
}
