package com.example.ampara.model

data class TokenPareamento(
    val id: String,
    val geradoPor: String,
    val codigo: String,
    val expiraEm: String,
    val utilizado: Boolean = false,
    val utilizadoPor: String?,
    val criadoEm: String
)