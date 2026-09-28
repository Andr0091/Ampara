package com.example.ampara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ampara.data.local.entity.RedeApoioEntity

@Dao
interface RedeApoioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(rede: RedeApoioEntity)

    @Query("SELECT * FROM rede_apoio WHERE id = :id")
    suspend fun buscarPorId(id: String): RedeApoioEntity?

    @Query("SELECT * FROM rede_apoio WHERE usuarioId = :usuarioId")
    suspend fun buscarPorUsuario(usuarioId: String): List<RedeApoioEntity>

    @Query("SELECT * FROM rede_apoio WHERE cuidadorId = :cuidadorId")
    suspend fun buscarPorCuidador(cuidadorId: String): List<RedeApoioEntity>

    @Update
    suspend fun atualizar(rede: RedeApoioEntity)

    @Delete
    suspend fun excluir(rede: RedeApoioEntity)
}
