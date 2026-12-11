package com.example.ampara

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.ampara.ui.theme.coresAmpara
import org.junit.Assert.assertTrue
import org.junit.Test

class AcabamentoVisualTest {
    private fun contraste(a:Color,b:Color):Float {
        val x=a.luminance();val y=b.luminance()
        return (maxOf(x,y)+.05f)/(minOf(x,y)+.05f)
    }
    @Test fun textosPrincipaisEBotoesMantemContrasteNosQuatroModos() {
        for(escuro in listOf(false,true)) for(alto in listOf(false,true)) {
            val c=coresAmpara(escuro,alto)
            for((frente,fundo) in listOf(c.onBackground to c.background,c.onSurface to c.surface,
                c.onSurfaceVariant to c.surface,c.onPrimary to c.primary,c.onPrimaryContainer to c.primaryContainer)) {
                assertTrue("Contraste insuficiente: escuro=$escuro alto=$alto",contraste(frente,fundo)>=4.5f)
            }
        }
    }
}
