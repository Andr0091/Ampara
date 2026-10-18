package com.example.ampara.model

import com.example.ampara.data.local.entity.CheckinLembreteEntity
import com.example.ampara.data.local.entity.LembreteEntity
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.UUID

data class DadosLembrete(
    val nome: String, val tipo: String, val dosagem: String?, val observacoes: String?,
    val data: String, val horario: String, val diario: Boolean
) {
    fun programacao(): LocalDateTime {
        require(nome.isNotBlank()) { "Informe o título." }
        require(tipo in setOf("MEDICAMENTO", "COMPROMISSO")) { "Tipo inválido." }
        return try {
            LocalDate.parse(data, DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT))
                .atTime(LocalTime.parse(horario, DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT)))
        } catch (_: Exception) { throw IllegalArgumentException("Informe data válida (dd/MM/aaaa) e horário válido (HH:mm).") }
    }
}

data class Ocorrencia(
    val id: String, val lembreteId: String, val usuarioId: String,
    val nome: String?, val tipo: String?, val dosagem: String?, val observacoes: String?,
    val prevista: LocalDateTime?, val previstaOriginal: String,
    val confirmadaEm: String?, val status: String, val registrada: Boolean
) {
    fun estado(agora: LocalDateTime): String =
        if (status == "PENDENTE" && prevista != null && prevista.isBefore(agora)) "ATRASADO" else status
}

object Ocorrencias {
    fun dataHora(valor: String?): LocalDateTime? = valor?.let {
        runCatching { LocalDateTime.parse(it) }.getOrNull()
            ?: runCatching { Instant.parse(it).atZone(ZoneId.systemDefault()).toLocalDateTime() }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(it).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime() }.getOrNull()
    }

    fun inicio(l: LembreteEntity): LocalDateTime? {
        // O formulário antigo copiava criadoEm para dataHora e descartava a data escolhida.
        // Não promover esse timestamp de criação a uma data programada comprovada.
        if (l.inicioVersao == null && l.dataHora == l.criadoEm) return null
        val data = dataHora(l.dataHora)?.toLocalDate() ?: return null
        val hora = runCatching { LocalTime.parse(l.horario) }.getOrNull() ?: return null
        return data.atTime(hora)
    }

    fun gerar(l: LembreteEntity, ate: LocalDate): List<Ocorrencia> {
        if (!l.ativo) return emptyList()
        val inicio = inicio(l) ?: return emptyList()
        val versao = dataHora(l.inicioVersao) ?: inicio
        // diasSemana não é reinterpretado como diário: o formulário atual não oferece semanal.
        if (l.recorrente && l.diasSemana != null) return emptyList()
        val fim = if (l.recorrente) ate else minOf(ate, inicio.toLocalDate())
        var dia = maxOf(inicio.toLocalDate(), versao.toLocalDate())
        val saida = mutableListOf<Ocorrencia>()
        while (!dia.isAfter(fim)) {
            emData(l, dia)?.let(saida::add)
            dia = dia.plusDays(1)
        }
        return saida
    }

    // A mesma identidade é compartilhada pelo Planner, Histórico e AlarmManager.
    fun emData(l: LembreteEntity, dia: LocalDate): Ocorrencia? {
        if (!l.ativo || (l.recorrente && l.diasSemana != null)) return null
        val inicio = inicio(l) ?: return null
        val versao = dataHora(l.inicioVersao) ?: inicio
        val prevista = dia.atTime(inicio.toLocalTime())
        if (prevista < inicio || prevista < versao || (!l.recorrente && dia != inicio.toLocalDate())) return null
        val chave = "${l.usuarioId}|${l.id}|$prevista"
        return Ocorrencia(UUID.nameUUIDFromBytes(chave.toByteArray(Charsets.UTF_8)).toString(),
            l.id, l.usuarioId, l.nome, l.tipo, l.dosagem, l.observacoes,
            prevista, prevista.toString(), null, "PENDENTE", false)
    }

    fun registrada(c: CheckinLembreteEntity) = Ocorrencia(c.id, c.lembreteId, c.usuarioId,
        c.nomeLembrete, c.tipoLembrete, c.dosagemLembrete, c.observacoesLembrete,
        dataHora(c.dataHoraPrevista), c.dataHoraPrevista, c.dataHoraConfirmacao, c.status, true)

    fun listar(lembretes: List<LembreteEntity>, checkins: List<CheckinLembreteEntity>, ate: LocalDate): List<Ocorrencia> {
        val registrados = checkins.map(::registrada)
        val chaves = registrados.filter { it.prevista != null }.map { Triple(it.usuarioId, it.lembreteId, it.prevista) }.toSet()
        return (registrados + lembretes.flatMap { gerar(it, ate) }.filter {
            Triple(it.usuarioId, it.lembreteId, it.prevista) !in chaves
        }).sortedWith(compareBy<Ocorrencia> { it.prevista ?: LocalDateTime.MIN }.thenBy { it.id })
    }

    fun snapshot(o: Ocorrencia, agora: Instant) = CheckinLembreteEntity(
        o.id, o.lembreteId, o.usuarioId, o.previstaOriginal, o.confirmadaEm,
        o.status, null, agora.toString(), o.nome, o.tipo, o.dosagem, o.observacoes)
}
