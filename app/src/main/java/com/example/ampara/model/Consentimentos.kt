package com.example.ampara.model

data class Consentimentos(
    val id: String,
    val tipo: String,
    val versaoTermo: String = "1.0",
    val aceito: Boolean = false,
    val aceitoEm: String?,
    val revogadoEm: String?,
    val criadoEm: String,
)