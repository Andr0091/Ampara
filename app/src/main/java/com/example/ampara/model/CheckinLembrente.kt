package com.example.ampara.model

import com.example.ampara.model.enums.StatusLembrete

data class CheckinLembrente(
    val id: String,
    val lembreteId: String,
    val usuarioId: String,
    val dataHoraPrevista: String,
    val dataHoraConfirmacao: String?,
    val confirmadoVia: String?,
    val criadoEm: String,
    val status: StatusLembrete = StatusLembrete.PENDENTE
)