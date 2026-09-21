package com.example.ampara.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TokenPareamento(
    val id: String,

    @SerialName("gerado_por")
    val geradoPor: String,

    val codigo: String,

    @SerialName("expira_em")
    val expiraEm: String,

    val utilizado: Boolean = false,

    @SerialName("utilizado_por")
    val utilizadoPor: String?,

    @SerialName("criado_em")
    val criadoEm: String
)