package com.example.ampara

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.ampara.model.enums.PerfilAcessibilidade as Perfil
import com.example.ampara.ui.theme.*
import org.junit.Assert.*
import org.junit.Test

class AcessibilidadeTest {
    @Test fun perfisLegadosPreservamIdentidadeInclusiveIdosoEPadrao() {
        Perfil.entries.forEach { assertEquals(it, Perfil.deStringBanco(it.perfil)) }
        assertEquals(Perfil.ELDER, Perfil.deStringBanco("idoso"))
        assertEquals(Perfil.VISUAL, Perfil.deStringBanco("foco_visual"))
        assertEquals(Perfil.AUDITION, Perfil.deStringBanco("foco_auditivo"))
        assertEquals(Perfil.MOTORA, Perfil.deStringBanco("foco_motor"))
        assertEquals(Perfil.PADRAO, Perfil.deStringBanco(null))
    }

    @Test fun textosEAcoesCrescemEmTodasAsEscalas() {
        val bases = amparaTypography(FontScale.MEDIO)
        FontScale.entries.forEach { escala ->
            val t = amparaTypography(escala)
            assertEquals(bases.bodyLarge.fontSize.value * escala.multiplier, t.bodyLarge.fontSize.value, .001f)
            assertEquals(bases.labelLarge.fontSize.value * escala.multiplier, t.labelLarge.fontSize.value, .001f)
            assertEquals(bases.titleLarge.lineHeight.value * escala.multiplier, t.titleLarge.lineHeight.value, .001f)
        }
    }

    @Test fun motorAmpliaToqueSemMudarAsOutrasConfiguracoes() {
        Perfil.entries.forEach {
            assertEquals(if (it == Perfil.MOTORA) 64.dp else 48.dp, tamanhoMinimoToque(it))
        }
    }

    @Test fun paresDeTextoDeAltoContrasteClaroEEscuroAtingemQuatroEMeio() {
        fun razao(a: Color, b: Color): Float {
            val x = a.luminance(); val y = b.luminance()
            return (maxOf(x, y) + .05f) / (minOf(x, y) + .05f)
        }
        listOf(false, true).forEach { escuro ->
            val c = coresAmpara(escuro, true)
            listOf(c.onSurface to c.surface, c.onBackground to c.background,
                c.onSurfaceVariant to c.surfaceVariant, c.onPrimary to c.primary,
                c.onPrimaryContainer to c.primaryContainer, c.onErrorContainer to c.errorContainer)
                .forEach { (texto, fundo) -> assertTrue("Par de texto sem contraste suficiente", razao(texto, fundo) >= 4.5f) }
        }
    }
}
