package com.example.ampara.data.repository

import com.example.ampara.model.TokenPareamento
import com.example.ampara.model.ContencaoRedeApoio
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenPareamentoRepository @Inject constructor() {
    suspend fun gerarTokenPareamento(
        usuarioId: String,
    ): TokenPareamento {
        ContencaoRedeApoio.bloquear()
    }
}
