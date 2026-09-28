package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.CheckinLembreteDao
import com.example.ampara.data.local.entity.CheckinLembreteEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CheckinLembreteRepository @Inject constructor(
    private val checkinLembreteDao: CheckinLembreteDao,
) {
    suspend fun buscarPorId(id: String): CheckinLembreteEntity? {
        return checkinLembreteDao.buscarPorId(id)
    }

    suspend fun listarCheckinsPorLembrete(lembreteId: String): List<CheckinLembreteEntity> {
        return checkinLembreteDao.buscarPorLembrete(lembreteId)
    }

    suspend fun listarCheckinsPorUsuario(usuarioId: String): List<CheckinLembreteEntity> {
        return checkinLembreteDao.buscarPorUsuario(usuarioId)
    }

    suspend fun inserirCheckin(checkin: CheckinLembreteEntity) {
        checkinLembreteDao.inserir(checkin)
    }

    suspend fun atualizarCheckin(checkin: CheckinLembreteEntity) {
        checkinLembreteDao.atualizar(checkin)
    }

    suspend fun excluirCheckin(checkin: CheckinLembreteEntity) {
        checkinLembreteDao.excluir(checkin)
    }
}
