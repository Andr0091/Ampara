package com.example.ampara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notificacoes_seguranca")
data class NotificacaoSegurancaEntity(
    @PrimaryKey
    val id: String,
    val usuarioId: String,
    val cuidadorPrincipal: String,
    val tipoEvento: String,
    val membroAfetadoId: String,
    val lida: Boolean = false,
    val enviadaEm: String,
)
