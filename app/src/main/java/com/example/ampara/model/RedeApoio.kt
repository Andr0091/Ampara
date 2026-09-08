package com.example.ampara.model

import com.example.ampara.model.enums.MetodoVinculo
import com.example.ampara.model.enums.NivelPermissao
import com.example.ampara.model.enums.Status

data class RedeApoio(
    val id: String,
    val usuarioId: String,
    val cuidadorId: String,
    val nivelPermissao: NivelPermissao,
    val metodoVinculo: MetodoVinculo,
    val status: Status = Status.ATIVO,
    val criadoEm: String
)