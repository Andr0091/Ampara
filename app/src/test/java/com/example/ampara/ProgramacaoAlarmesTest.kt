package com.example.ampara

import com.example.ampara.alarmes.ProgramacaoAlarmes
import com.example.ampara.data.local.entity.LembreteEntity
import com.example.ampara.model.Ocorrencias
import org.junit.Assert.*
import org.junit.Test
import java.time.*

class ProgramacaoAlarmesTest {
    private val fuso = ZoneId.of("America/Sao_Paulo")
    private fun lembrete(diario: Boolean = false) = LembreteEntity("l", "a", "COMPROMISSO", "Fictício",
        null, null, diario, "08:00", null, "2026-10-17T08:00", "MANUAL", true,
        "2026-10-16T00:00Z", "2026-10-16T00:00Z", "2026-10-17T08:00")
    private val antes = Instant.parse("2026-10-17T10:59:00Z")
    @Test fun unicoFuturoIdentidadeDoPlanner() {
        val l=lembrete(); val o=ProgramacaoAlarmes.proxima(l,emptyList(),emptySet(),antes,fuso)!!
        assertEquals(Ocorrencias.gerar(l,LocalDate.of(2026,10,17)).single(),o)
        assertEquals(Instant.parse("2026-10-17T11:00:00Z"),ProgramacaoAlarmes.instante(o.prevista!!,fuso))
    }
    @Test fun vencidosNaoSaoRecuperados() {
        assertNull(ProgramacaoAlarmes.proxima(lembrete(),emptyList(),emptySet(),antes.plusSeconds(61),fuso))
        assertEquals(LocalDate.of(2026,10,18),ProgramacaoAlarmes.proxima(lembrete(true),emptyList(),emptySet(),antes.plusSeconds(61),fuso)!!.prevista!!.toLocalDate())
    }
    @Test fun confirmacaoEEnvioNaoEncerramAmanha() {
        val l=lembrete(true); val hoje=Ocorrencias.emData(l,LocalDate.of(2026,10,17))!!
        val concluido=Ocorrencias.snapshot(hoje,antes).copy(status="CONCLUIDO",dataHoraConfirmacao=antes.toString())
        val porConfirmacao=ProgramacaoAlarmes.proxima(l,listOf(concluido),emptySet(),antes,fuso)!!
        val porEnvio=ProgramacaoAlarmes.proxima(l,emptyList(),setOf(hoje.id),antes,fuso)!!
        assertEquals(hoje.prevista!!.plusDays(1),porConfirmacao.prevista)
        assertEquals(porConfirmacao,porEnvio)
    }
    @Test fun usuariosNaoCompartilhamIdentidade() {
        val l=lembrete();val dia=LocalDate.of(2026,10,17)
        assertNotEquals(Ocorrencias.emData(l,dia)!!.id,Ocorrencias.emData(l.copy(usuarioId="b"),dia)!!.id)
    }
    @Test fun inativoSemanalLegadoOuDataDesconhecidaNaoAgendam() {
        assertNull(ProgramacaoAlarmes.proxima(lembrete().copy(ativo=false),emptyList(),emptySet(),antes,fuso))
        assertNull(ProgramacaoAlarmes.proxima(lembrete(true).copy(diasSemana=3),emptyList(),emptySet(),antes,fuso))
        assertNull(ProgramacaoAlarmes.proxima(lembrete().copy(dataHora=null),emptyList(),emptySet(),antes,fuso))
    }
    @Test fun gapAvancaEOverlapUsaPrimeiraPassagem() {
        val ny=ZoneId.of("America/New_York")
        assertEquals(Instant.parse("2026-03-08T07:30:00Z"),ProgramacaoAlarmes.instante(LocalDateTime.parse("2026-03-08T02:30"),ny))
        assertEquals(Instant.parse("2026-11-01T05:30:00Z"),ProgramacaoAlarmes.instante(LocalDateTime.parse("2026-11-01T01:30"),ny))
    }
    @Test fun fusoMudaInstanteMasPreservaOcorrencia() {
        val l=lembrete();val o=Ocorrencias.emData(l,LocalDate.of(2026,10,17))!!
        assertNotEquals(ProgramacaoAlarmes.instante(o.prevista!!,fuso),ProgramacaoAlarmes.instante(o.prevista,ZoneId.of("UTC")))
        assertEquals(o.id,Ocorrencias.emData(l,LocalDate.of(2026,10,17))!!.id)
    }
    @Test fun diarioRespeitaInicioDaVersaoENaoDuplicaOverlap() {
        val l=lembrete(true).copy(inicioVersao="2026-10-18T09:00")
        assertEquals(LocalDateTime.parse("2026-10-19T08:00"),ProgramacaoAlarmes.proxima(l,emptyList(),emptySet(),antes,fuso)!!.prevista)
        val ny=ZoneId.of("America/New_York")
        val amb=lembrete(true).copy(dataHora="2026-11-01T01:30",horario="01:30",inicioVersao="2026-11-01T01:30")
        val aposPrimeiraPassagem=Instant.parse("2026-11-01T06:00:00Z")
        assertEquals(LocalDate.of(2026,11,2),ProgramacaoAlarmes.proxima(amb,emptyList(),emptySet(),aposPrimeiraPassagem,ny)!!.prevista!!.toLocalDate())
    }
}
