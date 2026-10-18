package com.example.ampara.data.repository

import androidx.room.withTransaction
import com.example.ampara.data.local.AmparaDatabase
import com.example.ampara.data.local.entity.LembreteEntity
import com.example.ampara.model.*
import java.time.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlannerRepository @Inject constructor(private val db: AmparaDatabase) {
    fun observarLembretes(usuario: String) = db.lembreteDao().observar(usuario)
    fun observarCheckins(usuario: String) = db.checkinLembreteDao().observar(usuario)

    private suspend fun dono(usuario: String, id: String): LembreteEntity =
        checkNotNull(db.lembreteDao().buscarPorId(id)) { "Lembrete não encontrado." }.also {
            check(it.usuarioId == usuario) { "Lembrete indisponível para esta conta." }
        }

    suspend fun salvar(usuario: String, id: String, dados: DadosLembrete, editar: Boolean,
                       instante: Instant = Instant.now()): LembreteEntity = db.withTransaction {
        check(usuario.isNotBlank()) { "Sessão local indisponível." }
        val proprietario = db.usuarioDao().buscarPorId(usuario)
        check(proprietario != null && proprietario.excluidoEm == null) { "Usuário local indisponível." }
        val programada = dados.programacao()
        val antigo = if (editar) dono(usuario, id) else null
        if (antigo != null) {
            check(antigo.ativo) { "Lembrete excluído." }
            check(!antigo.recorrente || antigo.diasSemana == null) { "Recorrência legada não suportada; nenhum dado alterado." }
            preservarVencidas(antigo, instante)
        }
        val novo = LembreteEntity(id, usuario, dados.tipo, dados.nome.trim(),
            dados.dosagem?.trim()?.takeIf { it.isNotBlank() }, dados.observacoes?.trim()?.takeIf { it.isNotBlank() },
            dados.diario, programada.toLocalTime().toString(), null, programada.toString(),
            antigo?.criadoVia ?: "MANUAL", true, antigo?.criadoEm ?: instante.toString(), instante.toString(),
            if (editar && dados.diario) LocalDateTime.ofInstant(instante, ZoneId.systemDefault()).toString() else programada.toString())
        if (editar) db.lembreteDao().atualizar(novo) else db.lembreteDao().inserirNovo(novo)
        check(db.lembreteDao().buscarPorId(id) == novo) { "Gravação não confirmada no Room." }
        novo
    }

    private suspend fun preservarVencidas(l: LembreteEntity, instante: Instant) {
        val agora = LocalDateTime.ofInstant(instante, ZoneId.systemDefault())
        val existentes = db.checkinLembreteDao().buscarPorUsuario(l.usuarioId)
        Ocorrencias.listar(listOf(l), existentes.filter { it.lembreteId == l.id }, agora.toLocalDate())
            .filter { !it.registrada && it.prevista != null && it.prevista <= agora }
            .forEach { db.checkinLembreteDao().inserirNovo(Ocorrencias.snapshot(it, instante)) }
    }

    suspend fun excluir(usuario: String, id: String, instante: Instant = Instant.now()) = db.withTransaction {
        val l = dono(usuario, id)
        if (l.ativo) {
            preservarVencidas(l, instante)
            db.lembreteDao().atualizar(l.copy(ativo = false, atualizadoEm = instante.toString()))
        }
        check(db.lembreteDao().buscarPorId(id)?.ativo == false) { "Exclusão não confirmada." }
    }

    suspend fun confirmar(usuario: String, lembreteId: String, prevista: String,
                          instante: Instant = Instant.now()) = db.withTransaction {
        val l = dono(usuario, lembreteId)
        check(l.ativo) { "Lembrete excluído." }
        val data = checkNotNull(Ocorrencias.dataHora(prevista)) { "Data da ocorrência indisponível." }
        val existente = db.checkinLembreteDao().buscarPorUsuario(usuario).firstOrNull {
            it.lembreteId == lembreteId && Ocorrencias.dataHora(it.dataHoraPrevista) == data
        }
        if (existente?.status == "CONCLUIDO") return@withTransaction existente
        check(existente == null || existente.status == "PENDENTE" || existente.status == "ATRASADO") { "Ocorrência encerrada." }
        val ocorrencia = existente?.let(Ocorrencias::registrada)
            ?: Ocorrencias.gerar(l, data.toLocalDate()).firstOrNull { it.prevista == data }
            ?: error("A programação mudou. Atualize o Planner.")
        val registro = (existente ?: Ocorrencias.snapshot(ocorrencia, instante)).copy(
            status = "CONCLUIDO", dataHoraConfirmacao = instante.toString(), confirmadoVia = "MANUAL")
        if (existente == null) db.checkinLembreteDao().inserirNovo(registro) else db.checkinLembreteDao().atualizar(registro)
        check(db.checkinLembreteDao().buscarPorId(registro.id) == registro) { "Confirmação não persistida." }
        registro
    }
}
