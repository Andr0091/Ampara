package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.RedeApoioDao
import com.example.ampara.data.local.entity.RedeApoioEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RedeApoioRepository @Inject constructor(
    private val redeApoioDao: RedeApoioDao,
) {
    suspend fun buscarPorId(id: String): RedeApoioEntity? {
        return redeApoioDao.buscarPorId(id)
    }

    suspend fun listarMembrosRedeLocal(usuarioId: String): List<RedeApoioEntity> {
        return redeApoioDao.buscarPorUsuario(usuarioId)
    }

    suspend fun listarPorCuidador(cuidadorId: String): List<RedeApoioEntity> {
        return redeApoioDao.buscarPorCuidador(cuidadorId)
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