package com.example.ampara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.ampara.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    @Insert
    suspend fun inserir(usuario: UsuarioEntity)

    @Query("SELECT * FROM usuarios WHERE id = :id")
    suspend fun buscarPorId(id: String): Flow<UsuarioEntity?>

    @Update
    suspend fun atualizar(usuario: UsuarioEntity)

    @Delete
    suspend fun excluir(usuario: UsuarioEntity)
}