package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.NotificacaoSegurancaDao
import com.example.ampara.data.local.entity.NotificacaoSegurancaEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificacaoSegurancaRepository @Inject constructor(
    private val notificacaoSegurancaDao: NotificacaoSegurancaDao,
) {
    suspend fun buscarPorId(id: String): NotificacaoSegurancaEntity? {
        return notificacaoSegurancaDao.buscarPorId(id)
    }

    suspend fun listarNotificacoesPorUsuario(usuarioId: String): List<NotificacaoSegurancaEntity> {
        return notificacaoSegurancaDao.buscarPorUsuario(usuarioId)
    }

    suspend fun salvarNotificacao(notificacao: NotificacaoSegurancaEntity) {
        notificacaoSegurancaDao.inserir(notificacao)
    }

    suspend fun atualizarNotificacao(notificacao: NotificacaoSegurancaEntity) {
        notificacaoSegurancaDao.atualizar(notificacao)
    }

    suspend fun excluirNotificacao(notificacao: NotificacaoSegurancaEntity) {
        notificacaoSegurancaDao.excluir(notificacao)
    }
}
