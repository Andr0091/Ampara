package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.ConfiguracaoSaudacaoDao
import com.example.ampara.data.local.entity.ConfiguracaoSaudacaoEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConfiguracaoRepository @Inject constructor(
    private val configuracaoSaudacaoDao: ConfiguracaoSaudacaoDao,
) {
    suspend fun buscarPorId(id: String): ConfiguracaoSaudacaoEntity? {
        return configuracaoSaudacaoDao.buscarPorId(id)
    }

    suspend fun buscarPorUsuario(usuarioId: String): ConfiguracaoSaudacaoEntity? {
        return configuracaoSaudacaoDao.buscarPorUsuario(usuarioId)
    }

    suspend fun salvarConfiguracaoSaudacao(saudacao: ConfiguracaoSaudacaoEntity) {
        configuracaoSaudacaoDao.inserir(saudacao)
    }

    suspend fun atualizarConfiguracaoSaudacao(saudacao: ConfiguracaoSaudacaoEntity) {
        configuracaoSaudacaoDao.atualizar(saudacao)
    }

    suspend fun excluirConfiguracaoSaudacao(saudacao: ConfiguracaoSaudacaoEntity) {
        configuracaoSaudacaoDao.excluir(saudacao)
    }
}
