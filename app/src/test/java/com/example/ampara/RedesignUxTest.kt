package com.example.ampara

import com.example.ampara.ui.screens.lembretes.normalizarHorarioInput
import com.example.ampara.ui.screens.lembretes.validarHorario
import com.example.ampara.ui.screens.perfil.*
import com.example.ampara.model.enums.PerfilAcessibilidade as Perfil
import org.junit.Test
import org.junit.Assert.*

class RedesignUxTest {
    @Test fun horariosDigitadosEColadosSaoCanonicos() {
        mapOf("0930" to "09:30", "930" to "09:30", "1234" to "12:34", "9:3" to "09:03", " 09:30 " to "09:30", "0000" to "00:00", "2359" to "23:59").forEach { (entrada, esperado) ->
            assertEquals(esperado,normalizarHorarioInput(entrada));assertTrue(validarHorario(normalizarHorarioInput(entrada)))
        }
    }
    @Test fun invalidosNaoViraramHorarioSilenciosamente() {
        listOf("", "12", "12345", "25:00", "23:60", "12:3:4", "ab12").forEach {
            assertFalse(it,validarHorario(normalizarHorarioInput(it)))
        }
    }
    @Test fun perfilExplicitoRecomendaSemAlterarTema() {
        val manual=ConfiguracoesAcessibilidade(TamanhoFonteOpcao.PEQUENO,false,Perfil.PADRAO,true)
        val visual=manual.recomendada(Perfil.VISUAL)
        assertEquals(TamanhoFonteOpcao.EXTRA_GRANDE,visual.tamanhoFonte);assertTrue(visual.altoContraste);assertTrue(visual.modoEscuro)
        assertEquals(TamanhoFonteOpcao.GRANDE,manual.recomendada(Perfil.ELDER).tamanhoFonte)
        assertEquals(TamanhoFonteOpcao.GRANDE,manual.recomendada(Perfil.MOTORA).tamanhoFonte)
        assertFalse(manual.recomendada(Perfil.AUDITION).altoContraste)
        assertEquals(TamanhoFonteOpcao.PEQUENO,visual.copy(tamanhoFonte=TamanhoFonteOpcao.PEQUENO).tamanhoFonte)
    }
}
