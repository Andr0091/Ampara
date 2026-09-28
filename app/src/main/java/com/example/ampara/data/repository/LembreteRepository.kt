package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.LembreteDao
import com.example.ampara.data.local.entity.LembreteEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LembreteRepository @Inject constructor(
    private val lembreteDao: LembreteDao,
) {
    suspend fun buscarPorId(id: String): LembreteEntity? {
        return lembreteDao.buscarPorId(id)
    }

    suspend fun listarLembretesPorUsuario(usuarioId: String): List<LembreteEntity> {
        return lembreteDao.buscarPorUsuario(usuarioId)
    }

    suspend fun listarLembretesAtivosPorUsuario(usuarioId: String): List<LembreteEntity> {
        return lembreteDao.buscarAtivosPorUsuario(usuarioId)
    }

    suspend fun inserirLembrete(lembrete: LembreteEntity) {
        lembreteDao.inserir(lembrete)
    }

    suspend fun atualizarLembrete(lembrete: LembreteEntity) {
        lembreteDao.atualizar(lembrete)
    }

    suspend fun excluirLembrete(lembrete: LembreteEntity) {
        lembreteDao.excluir(lembrete)
    }
}
