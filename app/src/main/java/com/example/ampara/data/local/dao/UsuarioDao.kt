package com.example.ampara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ampara.data.local.entity.UsuarioEntity

@Dao
interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(usuario: UsuarioEntity)

    @Query("SELECT * FROM usuarios WHERE id = :id")
    suspend fun buscarPorId(id: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE email = :emailOuTelefone OR telefone = :emailOuTelefone OR id = :emailOuTelefone LIMIT 1")
    suspend fun buscarPorEmailOuTelefone(emailOuTelefone: String): UsuarioEntity?

    @Update
    suspend fun atualizar(usuario: UsuarioEntity): Int
    @Delete
    suspend fun excluir(usuario: UsuarioEntity)
}
