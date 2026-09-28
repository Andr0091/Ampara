package com.example.ampara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ampara.data.local.entity.ConversaAraEntity

@Dao
interface ConversaAraDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(conversa: ConversaAraEntity)

    @Query("SELECT * FROM conversas_ara WHERE id = :id")
    suspend fun buscarPorId(id: String): ConversaAraEntity?

    @Query("SELECT * FROM conversas_ara WHERE usuarioId = :usuarioId")
    suspend fun buscarPorUsuario(usuarioId: String): List<ConversaAraEntity>

    @Update
    suspend fun atualizar(conversa: ConversaAraEntity)

    @Delete
    suspend fun excluir(conversa: ConversaAraEntity)
}
