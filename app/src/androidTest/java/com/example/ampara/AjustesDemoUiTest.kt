package com.example.ampara

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.espresso.Espresso
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.ui.screens.profile.DadosPessoaisScreen
import com.example.ampara.ui.screens.core.home.HomeScreen
import com.example.ampara.ui.theme.AmparaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

class AjustesDemoUiTest {
    @get:Rule val compose=createComposeRule()
    @Test fun telefoneTemMascaraSemAlterarValorEnviado() {
        val usuario=UsuarioEntity("fixture-telefone-ui","Pessoa","Demonstração",null,"21900000000",null,null,
            "padrao","MEDIO",false,false,true,true,"2026","2026",null)
        var recebido:String?=null
        compose.setContent { AmparaTheme { DadosPessoaisScreen(usuario,onBack={},onSalvar={_,_,tel,retorno->recebido=tel;retorno(true,null)}) } }
        fun verificar(texto:String) {
            val layout=mutableListOf<TextLayoutResult>()
            compose.onNodeWithText("Telefone").performScrollTo().performSemanticsAction(SemanticsActions.GetTextLayoutResult){it(layout)}
            assertTrue(layout.any { it.layoutInput.text.text==texto })
        }
        verificar("(21) 90000-0000")
        compose.onNodeWithText("Telefone").performTextReplacement("2190000000")
        verificar("(21) 9000-0000")
        Espresso.closeSoftKeyboard()
        compose.onNodeWithText("Salvar alterações").performClick()
        compose.runOnIdle { assertEquals("2190000000",recebido) }
    }
    @Test fun ultimaAtividadeEstaEmCartaoComTituloEEstado() {
        compose.setContent { AmparaTheme { HomeScreen(userName="Demonstração",pendingReminders=emptyList(),
            onOpenAgenda={},onOpenHistory={},onOpenProfile={},onConfirmReminder={},onNavigate={},
            ultimaAtividade="Consulta de rotina · Realizada · 18/10/2026 09:00") } }
        compose.onNodeWithTag("home-ultima-atividade").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Consulta de rotina").assert(hasAnyAncestor(hasTestTag("home-ultima-atividade")))
        compose.onNodeWithText("Realizada · 18/10/2026 09:00").assertExists()
    }
}
