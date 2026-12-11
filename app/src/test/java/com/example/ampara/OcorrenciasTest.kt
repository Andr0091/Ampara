package com.example.ampara

import com.example.ampara.data.local.entity.*
import com.example.ampara.model.*
import org.junit.Assert.*
import org.junit.Test
import java.time.*

class OcorrenciasTest {
    private val l = LembreteEntity("l", "a", "MEDICAMENTO", "Original", "1", "Nota", true,
        "08:30", null, "2026-10-16T08:30", "MANUAL", true, "2026-10-16T00:00:00Z", "2026-10-16T00:00:00Z")

    @Test fun dataHorarioEDescricaoNaoSaoDescartados() {
        val d = DadosLembrete("Consulta", "COMPROMISSO", null, "Descrição", "20/10/2026", "15:40", false)
        assertEquals(LocalDateTime.of(2026,10,20,15,40), d.programacao())
        assertEquals("Descrição", d.observacoes)
    }
    @Test fun rejeitaDatasEHorasInvalidas() {
        listOf("31/02/2026" to "08:00", "20/10/2026" to "24:00", "20/10/2026" to "10:60").forEach { (d,h) ->
            assertTrue(runCatching { DadosLembrete("X","MEDICAMENTO",null,null,d,h,false).programacao() }.isFailure)
        }
    }
    @Test fun diariaTemIdentidadeEstavelPorDataEHora() {
        val a = Ocorrencias.gerar(l, LocalDate.of(2026,10,18))
        assertEquals(3, a.size)
        assertEquals(3, a.map { it.id }.toSet().size)
        assertEquals(a, Ocorrencias.gerar(l, LocalDate.of(2026,10,18)))
        assertEquals(LocalDateTime.of(2026,10,17,8,30), a[1].prevista)
    }
    @Test fun unicaNaoSeRepete() {
        assertEquals(1, Ocorrencias.gerar(l.copy(recorrente=false), LocalDate.of(2026,10,25)).size)
    }
    @Test fun confirmarHojeNaoConfirmaAmanha() {
        val o = Ocorrencias.gerar(l, LocalDate.of(2026,10,18))
        val c = Ocorrencias.snapshot(o[1], Instant.EPOCH).copy(status="CONCLUIDO",dataHoraConfirmacao="2026-10-17T13:00:00Z")
        val lista = Ocorrencias.listar(listOf(l),listOf(c),LocalDate.of(2026,10,18))
        assertEquals(3,lista.size)
        assertEquals("CONCLUIDO",lista.single { it.prevista?.dayOfMonth==17 }.status)
        assertEquals("PENDENTE",lista.single { it.prevista?.dayOfMonth==18 }.status)
    }
    @Test fun atrasoNaoInventaConfirmacao() {
        val o=Ocorrencias.gerar(l,LocalDate.of(2026,10,16)).single()
        assertEquals("ATRASADO",o.estado(LocalDateTime.of(2026,10,16,9,0)))
        assertNull(o.confirmadaEm)
        assertEquals("PENDENTE",o.estado(LocalDateTime.of(2026,10,16,7,0)))
    }
    @Test fun snapshotNaoMudaQuandoSerieEhEditadaOuExcluida() {
        val c=Ocorrencias.snapshot(Ocorrencias.gerar(l,LocalDate.of(2026,10,16)).single(),Instant.EPOCH)
        val editado=l.copy(nome="Novo",inicioVersao="2026-10-17T10:00",horario="12:00")
        val lista=Ocorrencias.listar(listOf(editado),listOf(c),LocalDate.of(2026,10,17))
        assertEquals(listOf("Original","Novo"),lista.map { it.nome })
        assertEquals(listOf("Original"),Ocorrencias.listar(listOf(editado.copy(ativo=false)),listOf(c),LocalDate.of(2026,10,18)).map{it.nome})
    }
    @Test fun legadoIncompletoNaoGanhaDataOuNomeInventado() {
        val c=CheckinLembreteEntity("c","apagado","a","08:00",null,"PENDENTE",null,"2026-10-17T08:00:00Z")
        val o=Ocorrencias.registrada(c)
        assertNull(o.prevista); assertNull(o.nome); assertNull(o.confirmadaEm)
    }
    @Test fun revisaoNaoRecriaPassadoComNovoHorario() {
        val revisao=l.copy(inicioVersao="2026-10-17T12:00")
        assertEquals(listOf(LocalDateTime.of(2026,10,18,8,30)),Ocorrencias.gerar(revisao,LocalDate.of(2026,10,18)).map{it.prevista})
    }
    @Test fun timestampDeCriacaoLegadoNaoViraAgendamento() {
        val antigo=l.copy(dataHora=l.criadoEm,inicioVersao=null)
        assertNull(Ocorrencias.inicio(antigo))
        assertTrue(Ocorrencias.gerar(antigo,LocalDate.of(2026,10,18)).isEmpty())
    }
}
