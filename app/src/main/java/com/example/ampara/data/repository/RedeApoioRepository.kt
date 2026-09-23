package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.RedeApoioDao
import com.example.ampara.data.local.entity.RedeApoioEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RedeApoioRepository @Inject constructor(
    private val redeApoioDao: RedeApoioDao
) {
    suspend fun listarMembrosRedeLocal(usuarioId: String): List<RedeApoioEntity> {
        return redeApoioDao.buscarPorId(usuarioId)
    }

    suspend fun adicionarMembroRedeLocal(rede: RedeApoioEntity) {
        redeApoioDao.inserir(rede)
    }

    suspend fun atualizarMembroRedeLocal(rede: RedeApoioEntity) {
        redeApoioDao.atualizar(rede)
    }

    suspend fun excluirMembroRedeLocal(rede: RedeApoioEntity) {
        redeApoioDao.excluir(rede)
    }
}