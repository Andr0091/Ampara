package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.UsuarioDao
import com.example.ampara.data.local.entity.UsuarioEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsuarioRepository @Inject constructor(
    private val usuarioDao: UsuarioDao,
) {
    suspend fun buscarUsuario(id: String): UsuarioEntity? {
        return usuarioDao.buscarPorId(id)
    }

    suspend fun buscarPorEmailOuTelefone(emailOuTelefone: String): UsuarioEntity? {
        return usuarioDao.buscarPorEmailOuTelefone(emailOuTelefone)
    }

    suspend fun salvarUsuarioLocal(usuario: UsuarioEntity) {
        usuarioDao.inserir(usuario)
    }

    suspend fun atualizarUsuarioLocal(usuario: UsuarioEntity): Int {
        return usuarioDao.atualizar(usuario)
    }

    suspend fun excluirUsuarioLocal(usuario: UsuarioEntity) {
        usuarioDao.excluir(usuario)
    }
}
