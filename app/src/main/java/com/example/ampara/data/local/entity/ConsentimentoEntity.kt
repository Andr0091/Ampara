package com.example.ampara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "consentimentos")
data class ConsentimentoEntity(
    @PrimaryKey
    val id: String,
    val usuarioId: String,
    val tipo: String,
    val versaoTermo: String = "1.0",
    val aceito: Boolean = false,
    val aceitoEm: String?,
    val revogadoEm: String?,
    val criadoEm: String,
)