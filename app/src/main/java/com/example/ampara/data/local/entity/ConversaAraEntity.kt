package com.example.ampara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversas_ara")
data class ConversaAraEntity(
    @PrimaryKey
    val id: String,
    val usuarioId: String,
    val mensagemUsuario: String,
    val respostaAra: String,
    val criadoEm: String
)