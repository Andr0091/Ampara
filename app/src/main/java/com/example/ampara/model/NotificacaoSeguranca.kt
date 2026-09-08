package com.example.ampara.model

import com.example.ampara.model.enums.TipoEvento

data class NotificacaoSeguranca(
    val id: String,
    val usuarioId: String,
    val cuidadorPrincipal: String,
    val tipoEvento: TipoEvento,
    val membroAfetadoId: String,
    val lida: Boolean = false,
    val enviadaEm: String
)