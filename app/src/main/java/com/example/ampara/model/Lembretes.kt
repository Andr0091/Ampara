package com.example.ampara.model

data class Lembretes(
    val id: String,
    val usuarioId: String,
    val tipo: String,
    val nome: String,
    val dosagem: String?,
    val observacoes: String?,
    val recorrente: Boolean = false,
    val horario: String?,
    val diasSemana: Int?,
    val dataHora: String?,
    val criadoVia: String,
    val ativo: Boolean = true,
    val criadoEm: String,
    val atualizadoEm: String
)