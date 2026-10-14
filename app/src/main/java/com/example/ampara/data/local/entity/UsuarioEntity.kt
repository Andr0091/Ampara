package com.example.ampara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey
    val id: String,
    val nome: String,
    val sobrenome: String,
    val dataNascimento: String?,
    val telefone: String?,
    val email: String? = null,
    val senha: String? = null,
    val perfilAcessibilidade: String,
    val tamanhoFonte: String,
    val altoContraste: Boolean,
    val biometriaHabilitada: Boolean,
    val modoAssistidoAtivo: Boolean,
    val onBoardingConcluido: Boolean,
    val criadoEm: String,
    val atualizadoEm: String,
    val excluidoEm: String?,
    val modoEscuro: Boolean = false
)
