package com.example.ampara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "checkins_lembretes")
data class CheckinLembreteEntity(
    @PrimaryKey
    val id: String,
    val lembreteId: String,
    val usuarioId: String,
    val dataHoraPrevista: String,
    val dataHoraConfirmacao: String?,
    val status: String,
    val confirmadoVia: String?,
    val criadoEm: String,
    @ColumnInfo(defaultValue = "NULL") val nomeLembrete: String? = null,
    @ColumnInfo(defaultValue = "NULL") val tipoLembrete: String? = null,
    @ColumnInfo(defaultValue = "NULL") val dosagemLembrete: String? = null,
    @ColumnInfo(defaultValue = "NULL") val observacoesLembrete: String? = null
)
