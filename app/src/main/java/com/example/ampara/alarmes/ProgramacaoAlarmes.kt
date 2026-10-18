package com.example.ampara.alarmes

import com.example.ampara.data.local.entity.CheckinLembreteEntity
import com.example.ampara.data.local.entity.LembreteEntity
import com.example.ampara.model.Ocorrencia
import com.example.ampara.model.Ocorrencias
import java.time.*

/** Horário de parede no fuso atual. Gap avança pelo tamanho da transição;
 * overlap usa a primeira passagem. A identidade permanece a data/hora local original. */
object ProgramacaoAlarmes {
    fun instante(local: LocalDateTime, fuso: ZoneId): Instant = local.atZone(fuso).toInstant()

    fun pendente(o: Ocorrencia, registros: List<CheckinLembreteEntity>): Boolean = registros.none {
        it.usuarioId == o.usuarioId && it.lembreteId == o.lembreteId &&
            Ocorrencias.dataHora(it.dataHoraPrevista) == o.prevista && it.status !in setOf("PENDENTE", "ATRASADO")
    }

    fun proxima(l: LembreteEntity, registros: List<CheckinLembreteEntity>, enviados: Set<String>,
                agora: Instant, fuso: ZoneId): Ocorrencia? {
        val inicio = Ocorrencias.inicio(l) ?: return null
        val versao = Ocorrencias.dataHora(l.inicioVersao) ?: inicio
        var dia = maxOf(inicio.toLocalDate(), versao.toLocalDate(), agora.atZone(fuso).toLocalDate())
        // Cada registro pode encerrar no máximo um dia. Não percorre anos passados.
        repeat(if (l.recorrente) registros.size + enviados.size + 3 else 1) {
            val o = Ocorrencias.emData(l, dia)
            if (o != null && instante(o.prevista!!, fuso) > agora && o.id !in enviados && pendente(o, registros)) return o
            dia = dia.plusDays(1)
        }
        return null
    }
}
