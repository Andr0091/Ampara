package com.example.ampara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lembretes")
data class LembretesEntity(
    @PrimaryKey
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