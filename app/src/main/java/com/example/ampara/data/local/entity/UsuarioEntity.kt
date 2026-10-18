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
    val modoEscuro: Boolean = false,
    @androidx.room.ColumnInfo(defaultValue = "NULL") val papelLocal: String? = null
) {
    // O texto de apresentação e o modo global nunca concedem um papel.
    val cuidadorLocal: Boolean get() = papelLocal == "CUIDADOR"
    override fun toString(): String = "UsuarioEntity(dados privados)"
}
