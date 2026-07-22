package com.example.ampara.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "checkins_lembretes")
data class CheckinLembrete(
    @PrimaryKey
    val id: String,
    val lembreteId: String,
    val usuarioId: String,
    val dataHoraPrevista: String,
    val dataHoraConfirmacao: String?,
    val status: String,
    val confirmadoVia: String?,
    val criadoEm: String
)
