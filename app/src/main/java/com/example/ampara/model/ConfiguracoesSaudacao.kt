package com.example.ampara.model

data class ConfiguracoesSaudacao(
    val id: String,
    val usuarioId: String,
    val saudacaoAtiva: Boolean,
    val formato: String,
    val timbreVoz: String?,
    val volumeVoz: Int,
    val velocidadeFala: Double,
    val lerMedicamentos: Boolean,
    val lerCompromissos: Boolean,
    val lerAlertasEmergencia: Boolean,
    val gatilhoAcelerometroAtivo: Boolean,
    val atualizadoEm: Boolean
)