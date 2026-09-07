package com.example.ampara.model

import com.example.ampara.model.enums.CriadoVia
import com.example.ampara.model.enums.TipoLembrete

data class Lembrete(
    val id: String,
    val usuarioId: String,
    val tipo: TipoLembrete,
    val nome: String,
    val dosagem: String?,
    val observacoes: String?,
    val recorrente: Boolean = false,
    val horario: String?,
    val diasSemana: Int?,
    val dataHora: String?,
    val criadoVia: CriadoVia = CriadoVia.MANUAL,
    val ativo: Boolean = true,
    val criadoEm: String,
    val atualizadoEm: String
)