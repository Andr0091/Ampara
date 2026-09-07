package com.example.ampara.model

data class Usuario(
    val id: String,
    val nome: String,
    val sobrenome: String,
    val dataNascimento: String?,
    val telefone: String?,
    val perfilAcessibilidade: String?,
    val tamanhoFonte: String,
    val altoContraste: Boolean,
    val biometriaHabilitada: Boolean,
    val modoAssistidoAtivo: Boolean,
    val onBoardingConcluido: Boolean,
    val criadoEm: String,
    val atualizadoEm: String,
    val excluidoEm: String?
)