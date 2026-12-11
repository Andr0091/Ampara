package com.example.ampara

import com.example.ampara.ui.screens.auth.onboarding.emailOnboardingValido
import org.junit.Test
import org.junit.Assert.*

class OnboardingEmailTest {
    @Test fun aceitaDominiosIndicadosNormalizados() {
        listOf("pessoa@gmail.com", "PESSOA@OUTLOOK.COM", "  pessoa+teste@hotmail.com  ").forEach { assertTrue(it,emailOnboardingValido(it)) }
    }
    @Test fun bloqueiaVaziosMalformadosEDominiosParecidos() {
        listOf("", "   ", "pessoa", "pessoa@gmail", "@gmail.com", "a..b@gmail.com", ".nome@gmail.com", "pessoa@@gmail.com",
            "pessoa@gmail.com.exemplo.org", "pessoa@falsohotmail.com", "pessoa@exemplo.org").forEach { assertFalse(it,emailOnboardingValido(it)) }
    }
}

class TelefoneOnboardingTest {
    @org.junit.Test fun formatosECursorRetornamAoDigitoOriginal() {
        mapOf("2191234567" to "(21) 9123-4567", "21912345678" to "(21) 91234-5678").forEach { (raw, esperado) ->
            val r=com.example.ampara.ui.screens.auth.onboarding.TelefoneBrasilVisual.filter(androidx.compose.ui.text.AnnotatedString(raw))
            org.junit.Assert.assertEquals(esperado,r.text.text)
            for(i in 0..raw.length) org.junit.Assert.assertEquals(i,r.offsetMapping.transformedToOriginal(r.offsetMapping.originalToTransformed(i)))
        }
    }
    @org.junit.Test fun prefixosParciaisMantemMapeamentoValido() {
        val completo="21912345678"
        for(n in 0..11) {
            val raw=completo.take(n)
            val r=com.example.ampara.ui.screens.auth.onboarding.TelefoneBrasilVisual.filter(androidx.compose.ui.text.AnnotatedString(raw))
            for(i in 0..r.text.length) org.junit.Assert.assertTrue(r.offsetMapping.transformedToOriginal(i) in 0..n)
            for(i in 0..n) org.junit.Assert.assertTrue(r.offsetMapping.originalToTransformed(i) in 0..r.text.length)
        }
    }
}
