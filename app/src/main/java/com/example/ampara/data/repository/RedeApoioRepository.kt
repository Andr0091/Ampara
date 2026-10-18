package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.RedeApoioDao
import com.example.ampara.data.local.entity.RedeApoioEntity
import com.example.ampara.model.ContencaoRedeApoio
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RedeApoioRepository @Inject constructor(
    private val redeApoioDao: RedeApoioDao,
) {
    suspend fun buscarPorId(id: String): RedeApoioEntity? {
        ContencaoRedeApoio.bloquear()
    }

    suspend fun listarMembrosRedeLocal(usuarioId: String): List<RedeApoioEntity> {
        ContencaoRedeApoio.bloquear()
    }

    suspend fun listarPorCuidador(cuidadorId: String): List<RedeApoioEntity> {
        ContencaoRedeApoio.bloquear()
    }

    suspend fun adicionarMembroRedeLocal(rede: RedeApoioEntity) {
        ContencaoRedeApoio.bloquear()
    }

    suspend fun atualizarMembroRedeLocal(rede: RedeApoioEntity) {
        ContencaoRedeApoio.bloquear()
    }

    suspend fun excluirMembroRedeLocal(rede: RedeApoioEntity) {
        ContencaoRedeApoio.bloquear()
    }
}