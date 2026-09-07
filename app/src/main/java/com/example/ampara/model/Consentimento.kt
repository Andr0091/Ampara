package com.example.ampara.model

import com.example.ampara.model.enums.TipoConsentimento

data class Consentimento(
    val id: String,
    val usuarioId: String,
    val tipo: TipoConsentimento,
    val versaoTermo: String = "1.0",
    val aceito: Boolean = false,
    val aceitoEm: String?,
    val revogadoEm: String?,
    val criadoEm: String,
)