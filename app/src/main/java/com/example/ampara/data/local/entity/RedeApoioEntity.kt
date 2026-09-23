package com.example.ampara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rede_apoio")
data class RedeApoioEntity(
    @PrimaryKey
    val id: String,
    val usuarioId: String,
    val cuidadorId: String,
    val nivelPermissao: String,
    val metodoVinculo: String?,
    val status: String,
    val criadoEm: String
)