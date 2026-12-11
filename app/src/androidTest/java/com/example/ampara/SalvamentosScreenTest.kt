package com.example.ampara

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import com.example.ampara.ui.screens.profile.ConfiguracoesVoz
import com.example.ampara.ui.screens.profile.ConfiguracoesVozScreen
import com.example.ampara.ui.screens.profile.DadosPessoaisScreen
import com.example.ampara.ui.theme.AmparaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SalvamentosScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun dadosPessoaisAguardamResultadoEPreservamEdicaoNaFalha() {
        val nomeInicial = mutableStateOf("Nome original")
        var chamadas = 0
        var voltas = 0
        var nomeEnviado: String? = null
        var resultado: ((Boolean, String?) -> Unit)? = null
        compose.setContent {
            AmparaTheme {
                DadosPessoaisScreen(
                    usuario = com.example.ampara.data.local.entity.UsuarioEntity(
                        id = "teste-ui", nome = nomeInicial.value, sobrenome = "Sobrenome",
                        telefone = null, email = "teste@exemplo.com", dataNascimento = null,
                        perfilAcessibilidade = "padrao", tamanhoFonte = "MEDIO", altoContraste = false,
                        biometriaHabilitada = false, modoAssistidoAtivo = true, onBoardingConcluido = true,
                        criadoEm = "2026-01-01", atualizadoEm = "2026-01-01", excluidoEm = null
                    ),
                    onBack = { voltas++ },
                    onSalvar = { nome, _, _, callback ->
                        chamadas++
                        nomeEnviado = nome
                        resultado = callback
                    }
                )
            }
        }
        compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("Nome editado")
        compose.runOnIdle { nomeInicial.value = "Valor recebido depois" }
        compose.onNodeWithText("Nome editado").assertExists()
        compose.onNodeWithText("Salvar alterações").performClick()
        compose.onNodeWithText("Salvando alterações…").assertIsNotEnabled()
        compose.onNodeWithText("Salvando alterações…").performTouchInput { click() }
        compose.onNodeWithText("Dados pessoais salvos.").assertDoesNotExist()
        compose.onNodeWithContentDescription("Voltar").performClick()
        androidx.test.espresso.Espresso.pressBack()
        compose.runOnIdle { assertEquals(0, voltas) }
        compose.runOnIdle {
            assertEquals(1, chamadas)
            assertEquals("Nome editado", nomeEnviado)
            resultado!!(false, "Falha controlada")
        }
        compose.onNodeWithText("Falha controlada").assertExists()
        compose.onNodeWithText("Nome editado").assertExists()
        compose.onNodeWithText("Dados pessoais salvos.").assertDoesNotExist()
        compose.onNodeWithText("Salvar alterações").performClick()
        compose.runOnIdle {
            assertEquals(2, chamadas)
            resultado!!(true, null)
        }
        compose.onNodeWithText("Dados pessoais salvos.").assertExists()
        compose.onNodeWithText("Falha controlada").assertDoesNotExist()
    }

    @Test
    fun vozAguardaResultadoEPreservaEscolhasNaFalha() {
        val original = ConfiguracoesVoz(
            saudacaoAutomatica = false,
            respostasEmVoz = false,
            volume = 30,
            velocidadeFala = 1.5f,
            lerMedicamentos = false,
            lerAlertasEmergencia = true,
            lerCompromissos = true
        )
        val inicial = mutableStateOf(original)
        var chamadas = 0
        var enviada: ConfiguracoesVoz? = null
        var resultado: ((Boolean, String?) -> Unit)? = null
        compose.setContent {
            AmparaTheme {
                ConfiguracoesVozScreen(
                    configuracoesIniciais = inicial.value,
                    onBack = {},
                    onPerfil = {},
                    onSalvar = { configuracoes, callback ->
                        chamadas++
                        enviada = configuracoes
                        resultado = callback
                    }
                )
            }
        }
        compose.runOnIdle { inicial.value = ConfiguracoesVoz() }
        compose.onNodeWithText("Salvar Preferências").performScrollTo().performClick()
        compose.onNodeWithText("Salvando...").assertIsNotEnabled()
        compose.onNodeWithText("Salvando...").performTouchInput { click() }
        compose.onNodeWithText("Configurações de voz salvas com sucesso.").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(1, chamadas)
            assertEquals(original, enviada)
            resultado!!(false, "Falha controlada de voz")
        }
        compose.onNodeWithText("Falha controlada de voz").assertExists()
        compose.onNodeWithText("Configurações de voz salvas com sucesso.").assertDoesNotExist()
        compose.onNodeWithText("Salvar Preferências").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(2, chamadas)
            assertEquals(original, enviada)
            resultado!!(true, null)
        }
        compose.onNodeWithText("Configurações de voz salvas com sucesso.").assertExists()
        compose.onNodeWithText("Falha controlada de voz").assertDoesNotExist()
    }
}
