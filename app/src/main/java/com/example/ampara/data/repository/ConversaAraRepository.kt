package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.ConversaAraDao
import com.example.ampara.data.local.entity.ConversaAraEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConversaAraRepository @Inject constructor(
    private val conversaAraDao: ConversaAraDao,
) {
    suspend fun buscarPorId(id: String): ConversaAraEntity? {
        return conversaAraDao.buscarPorId(id)
    }

    suspend fun obterHistoricoConversa(usuarioId: String): List<ConversaAraEntity> {
        return conversaAraDao.buscarPorUsuario(usuarioId)
    }

    suspend fun guardarMensagem(mensagem: ConversaAraEntity) {
        conversaAraDao.inserir(mensagem)
    }

    suspend fun atualizarMensagem(mensagem: ConversaAraEntity) {
        conversaAraDao.atualizar(mensagem)
    }

    suspend fun excluirMensagem(mensagem: ConversaAraEntity) {
        conversaAraDao.excluir(mensagem)
    }
}
