package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.ConsentimentoDao
import com.example.ampara.data.local.entity.ConsentimentoEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConsentimentoRepository @Inject constructor(
    private val consentimentoDao: ConsentimentoDao,
) {
    suspend fun buscarPorId(id: String): ConsentimentoEntity? {
        return consentimentoDao.buscarPorId(id)
    }

    suspend fun listarConsentimentosPorUsuario(usuarioId: String): List<ConsentimentoEntity> {
        return consentimentoDao.buscarPorUsuario(usuarioId)
    }

    suspend fun salvarConsentimento(consentimento: ConsentimentoEntity) {
        consentimentoDao.inserir(consentimento)
    }

    suspend fun atualizarConsentimento(consentimento: ConsentimentoEntity) {
        consentimentoDao.atualizar(consentimento)
    }

    suspend fun excluirConsentimento(consentimento: ConsentimentoEntity) {
        consentimentoDao.excluir(consentimento)
    }
}
