package com.example.ampara.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lembretes")
data class Lembrete(
    @PrimaryKey
    val id: String,
    val usuarioId: String,
    val tipo: String,
    val nome: String,
    val dosagem: String?,
    val observacoes: String?,
    val recorrente: Boolean,
    val horario: String?,
    val diasSemana: String?,
    val dataHora: String?,
    val criadoVia: String,
    val ativo: Boolean,
    val synced: Boolean = false,
    val atualizadoEm: String
)