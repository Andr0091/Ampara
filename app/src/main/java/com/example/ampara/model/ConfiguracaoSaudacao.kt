package com.example.ampara.model

import com.example.ampara.model.enums.FormatoSaudacao

data class ConfiguracaoSaudacao(
    val id: String,
    val usuarioId: String,
    val saudacaoAtiva: Boolean = true,
    val formato: FormatoSaudacao = FormatoSaudacao.VOZ_E_TEXTO,
    val timbreVoz: String?,
    val volumeVoz: Int,
    val velocidadeFala: Double,
    val lerMedicamentos: Boolean = true,
    val lerCompromissos: Boolean = true,
    val lerAlertasEmergencia: Boolean = true,
    val gatilhoAcelerometroAtivo: Boolean = false,
    val atualizadoEm: String
)