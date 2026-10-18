package com.example.ampara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "lembretes")
data class LembreteEntity(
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
    val atualizadoEm: String,
    @ColumnInfo(defaultValue = "NULL") val inicioVersao: String? = null
)
