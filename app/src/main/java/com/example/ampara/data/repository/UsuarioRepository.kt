package com.example.ampara.data.repository

import com.example.ampara.data.local.dao.UsuarioDao
import com.example.ampara.data.local.entity.UsuarioEntity
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsuarioRepository @Inject constructor(
    private val usuarioDao: UsuarioDao,
    private val postgrest: Postgrest
) {
    suspend fun getUsuario(id: String): Flow<UsuarioEntity?> {
        return usuarioDao.buscarPorId(id)
    }

    suspend fun salvarUsuarioLocal(usuario: UsuarioEntity) {
        usuarioDao.inserir(usuario)
    }

    suspend fun atualizarUsuarioLocal(usuario: UsuarioEntity) {
        usuarioDao.atualizar(usuario)
    }

    suspend fun excluirUsuarioLocal(usuario: UsuarioEntity) {
        usuarioDao.excluir(usuario)
    }
}