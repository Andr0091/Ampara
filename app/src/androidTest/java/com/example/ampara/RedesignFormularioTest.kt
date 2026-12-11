package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.espresso.Espresso
import com.example.ampara.ui.screens.lembretes.CreateReminderScreen
import com.example.ampara.ui.screens.auth.RegisterScreen
import com.example.ampara.ui.theme.AmparaTheme
import org.junit.Test
import org.junit.Rule
import org.junit.Assert.*

class RedesignFormularioTest {
    @get:Rule val compose=createComposeRule()
    private fun captura(nome:String) {
        compose.waitForIdle()
        val i=InstrumentationRegistry.getInstrumentation()
        val f=java.io.File(i.targetContext.getExternalFilesDir(null),"redesign/$nome.png");f.parentFile!!.mkdirs()
        val b=checkNotNull(i.uiAutomation.takeScreenshot());f.outputStream().use{b.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it)};b.recycle()
    }
    @Test fun horaDigitadaSemDeslocamentoEValidacaoDoValorEnviado() {
        var dado:com.example.ampara.model.DadosLembrete?=null
        compose.setContent { AmparaTheme { CreateReminderScreen(onBack={},onSaveLembrete={dado=it}) } }
        compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("Demonstração de horário")
        compose.onNodeWithTag("lembrete-horario").performScrollTo().performTextInput("1")
        compose.onNodeWithTag("lembrete-horario").performTextInput("2")
        compose.onNodeWithTag("lembrete-horario").performTextInput("3")
        compose.onNodeWithTag("lembrete-horario").performTextInput("4")
        compose.onNodeWithTag("lembrete-horario").assertTextContains("1234")
        Espresso.closeSoftKeyboard()
        captura("08-horario")
        compose.onNodeWithText("Salvar lembrete").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("12:34",dado?.horario);assertEquals(12,dado?.programacao()?.hour) }
        compose.onNodeWithTag("lembrete-horario").performScrollTo().performTextReplacement("25:60")
        compose.runOnIdle { dado=null }
        compose.onNodeWithText("Salvar lembrete").performScrollTo().performClick()
        compose.runOnIdle { assertNull(dado) }
    }
    @Test fun cadastroExplicaCriteriosSemMudarAutenticacao() {
        compose.setContent { AmparaTheme { RegisterScreen(onBack={},onNavigateToLogin={}) } }
        compose.onNodeWithText("Senha",useUnmergedTree=false).performScrollTo().performTextInput("abc")
        compose.onNodeWithText("Senha fraca").assertExists()
        compose.onNodeWithText("Senha").performTextReplacement("Frase-ficticia-longa-123")
        compose.onNodeWithText("Senha forte").performScrollTo().assertIsDisplayed()
        Espresso.closeSoftKeyboard();captura("09-cadastro")
    }
}
