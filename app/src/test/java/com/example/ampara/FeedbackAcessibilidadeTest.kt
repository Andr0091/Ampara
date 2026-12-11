package com.example.ampara

import com.example.ampara.model.enums.PerfilAcessibilidade as Perfil
import com.example.ampara.ui.theme.*
import org.junit.Assert.*
import org.junit.Test

class FeedbackAcessibilidadeTest {
    @Test fun padraoNaoAtivaSinaisSemEscolhaIndividual() {
        Perfil.entries.forEach { p -> TipoFeedback.entries.forEach { t ->
            assertEquals(PlanoFeedback(), planejarFeedback(t, p, PreferenciasFeedback(), true, true, true, true))
        } }
    }
    @Test fun silencioOuNaoPerturbeSuprimeAmbos() {
        assertEquals(PlanoFeedback(), planejarFeedback(TipoFeedback.ERRO, Perfil.VISUAL, PreferenciasFeedback(true,true), false,true,true,true))
    }
    @Test fun sistemaEHardwarePodemBloquearCadaCanal() {
        val prefs = PreferenciasFeedback(true,true)
        assertEquals(PlanoFeedback(), planejarFeedback(TipoFeedback.SUCESSO, Perfil.VISUAL, prefs, true,false,false,true))
        val semMotor = planejarFeedback(TipoFeedback.SUCESSO, Perfil.VISUAL, prefs, true,true,true,false)
        assertTrue(semMotor.pulsos.isEmpty()); assertTrue(semMotor.sonoro)
    }
    @Test fun escolhasIndependentesNaoConfundemSomComVoz() {
        val som = planejarFeedback(TipoFeedback.SUCESSO, Perfil.AUDITION, PreferenciasFeedback(false,true), true,true,true,true)
        assertTrue(som.pulsos.isEmpty()); assertTrue(som.sonoro)
        val tatil = planejarFeedback(TipoFeedback.SUCESSO, Perfil.AUDITION, PreferenciasFeedback(true,false), true,true,true,true)
        assertTrue(tatil.pulsos.isNotEmpty()); assertFalse(tatil.sonoro)
    }
    @Test fun visualTemPulsosDistintosBrevesSemMudarOutrosPerfis() {
        val prefs = PreferenciasFeedback(true,false)
        val sucesso = planejarFeedback(TipoFeedback.SUCESSO, Perfil.VISUAL,prefs,true,true,true,true)
        val erro = planejarFeedback(TipoFeedback.ERRO, Perfil.VISUAL,prefs,true,true,true,true)
        assertEquals(4,sucesso.pulsos.size); assertEquals(4,erro.pulsos.size)
        assertNotEquals(sucesso,erro); assertTrue(erro.pulsos.sum() <= 200)
        listOf(Perfil.PADRAO,Perfil.ELDER,Perfil.AUDITION,Perfil.MOTORA).forEach {
            assertEquals(listOf(0L,30L),planejarFeedback(TipoFeedback.SUCESSO,it,prefs,true,true,true,true).pulsos)
        }
    }
    @Test fun eventoEConsumidoUmaVezPorUsuario() {
        val controle = ControleFeedback()
        assertTrue(controle.consumir("A","confirmacao")); assertFalse(controle.consumir("A","confirmacao"))
        assertTrue(controle.consumir("B","confirmacao")); assertFalse(controle.consumir("", "evento"))
    }
}
