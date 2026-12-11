package com.example.ampara

import com.example.ampara.seguranca.CredenciaisLocais as C
import org.junit.Assert.*
import org.junit.Test

class CredenciaisLocaisTest {
    @Test fun saltIndividualFormatoVersionadoEVerificacao() {
        val segredo="Apenas-fixture-33"
        val a=C.proteger(segredo);val b=C.proteger(segredo)
        assertTrue("Salt deve ser exclusivo", a != b)
        assertTrue(C.protegida(a));assertTrue(C.verificar(segredo,a))
        assertFalse(C.verificar("diferente",a));assertFalse(a.contains(segredo))
    }
    @Test fun textoPuroFormatoCorrompidoECustoAbusivoNaoAutenticam() {
        assertFalse(C.verificar("x","x"));assertFalse(C.verificar("x",null))
        assertFalse(C.verificar("x","ampara-pbkdf2\$9\$sha256\$999999999\$?\$?"))
    }
    @Test fun emailIndependeDeProvedorENormalizaComLocaleEstavel() {
        assertTrue(C.emailValido("Pessoa+app@exemplo.org.br"))
        assertTrue(C.normalizarEmail("  TESTE@EMPRESA.ORG ")=="teste@empresa.org")
        listOf("x", "a@@b.com", "a b@c.org", ".a@c.org", "a..b@c.org").forEach { assertFalse(C.emailValido(it)) }
    }
}
