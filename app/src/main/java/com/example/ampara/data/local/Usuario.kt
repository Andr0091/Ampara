package com.example.ampara.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey
    val id: String,
    val nome: String,
    val sobrenome: String,
    val perfilAcessibilidade: String?,
    val tamanhoFonte: String,
    val altoContraste: Boolean,
    val biometriaHabilitada: Boolean,
    val onboardingConcluido: Boolean,
    val atualizadoEm: String
)