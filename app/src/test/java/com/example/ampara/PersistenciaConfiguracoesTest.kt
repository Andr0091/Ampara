package com.example.ampara

import com.example.ampara.data.local.MIGRATION_1_2
import com.example.ampara.data.local.MIGRATION_2_3
import com.example.ampara.data.local.MIGRATION_3_4
import com.example.ampara.data.local.entity.ConfiguracaoSaudacaoEntity
import com.example.ampara.model.enums.PerfilAcessibilidade
import org.junit.Assert.assertEquals
import org.junit.Test

class PersistenciaConfiguracoesTest {

    @Test
    fun testRespostasEmVozNaEntidadeConfiguracao() {
        val entity = ConfiguracaoSaudacaoEntity(
            id = "cfg_1",
            usuarioId = "usr_1",
            saudacaoAtiva = true,
            respostasEmVoz = false,
            formato = "TEXTO_E_AUDIO",
            timbreVoz = "PADRAO",
            volumeVoz = 90,
            velocidadeFala = 1.2,
            lerMedicamentos = true,
            lerCompromissos = false,
            lerAlertasEmergencia = true,
            gatilhoAcelerometroAtivo = false,
            atualizadoEm = "2026-03-30T10:00:00Z"
        )

        assertEquals("cfg_1", entity.id)
        assertEquals("usr_1", entity.usuarioId)
        assertEquals(false, entity.respostasEmVoz)
        assertEquals(90, entity.volumeVoz)
    }

    @Test
    fun testConversaoPerfilAcessibilidadeSemPerda() {
        assertEquals(PerfilAcessibilidade.VISUAL, PerfilAcessibilidade.deStringBanco("foco_visual"))
        assertEquals(PerfilAcessibilidade.VISUAL, PerfilAcessibilidade.deStringBanco("deficiencia_visual"))
        assertEquals(PerfilAcessibilidade.AUDITION, PerfilAcessibilidade.deStringBanco("foco_auditivo"))
        assertEquals(PerfilAcessibilidade.AUDITION, PerfilAcessibilidade.deStringBanco("deficiencia_auditiva"))
        assertEquals(PerfilAcessibilidade.MOTORA, PerfilAcessibilidade.deStringBanco("foco_motor"))
        assertEquals(PerfilAcessibilidade.MOTORA, PerfilAcessibilidade.deStringBanco("deficiencia_motora"))
        assertEquals(PerfilAcessibilidade.PADRAO, PerfilAcessibilidade.deStringBanco("padrao"))
    }

    @Test
    fun testVersoesDasMigracoesRoom() {
        assertEquals(1, MIGRATION_1_2.startVersion)
        assertEquals(2, MIGRATION_1_2.endVersion)

        assertEquals(2, MIGRATION_2_3.startVersion)
        assertEquals(3, MIGRATION_2_3.endVersion)

        assertEquals(3, MIGRATION_3_4.startVersion)
        assertEquals(4, MIGRATION_3_4.endVersion)
    }
}
