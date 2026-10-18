package com.example.ampara.ui.screens.core.planner

import com.example.ampara.model.*
import com.example.ampara.model.enums.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

fun textoData(data: LocalDateTime) = data.format(DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm"))
fun itemAgenda(o: Ocorrencia, agora: LocalDateTime) = AgendaItem(o.id,
    o.nome ?: "Nome original não registrado", o.prevista?.let(::textoData) ?: "Data não registrada: ${o.previstaOriginal}",
    runCatching { TipoLembrete.valueOf(o.tipo ?: "") }.getOrDefault(TipoLembrete.COMPROMISSO),
    runCatching { StatusLembrete.valueOf(o.estado(agora)) }.getOrDefault(StatusLembrete.PENDENTE),
    o.dosagem, o.lembreteId, o.prevista?.toString())

fun itemHistorico(o: Ocorrencia, agora: LocalDateTime) = HistoryItem(o.id,
    o.nome ?: "Nome original não registrado", buildString {
        append("Programado: ")
        append(o.prevista?.let(::textoData) ?: "data completa não registrada (${o.previstaOriginal})")
        append(if (o.registrada) "\nRegistro persistido" else "\nOcorrência calculada da programação")
        append("\nConfirmação: ")
        append(o.confirmadaEm?.let { Ocorrencias.dataHora(it)?.let(::textoData) ?: "formato legado: $it" } ?: "não registrada")
        o.observacoes?.let { append("\n$it") }
    }, runCatching { TipoLembrete.valueOf(o.tipo ?: "") }.getOrNull(),
    runCatching { StatusLembrete.valueOf(o.estado(agora)) }.getOrNull(), o.lembreteId, o.status)
