package com.example.ampara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ampara.data.local.entity.LembreteEntity

@Dao
interface LembreteDao {
    @Query("SELECT * FROM lembretes WHERE usuarioId = :usuarioId ORDER BY criadoEm, id")
    fun observar(usuarioId: String): kotlinx.coroutines.flow.Flow<List<LembreteEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserirNovo(lembrete: LembreteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(lembrete: LembreteEntity)

    @Query("SELECT * FROM lembretes WHERE id = :id")
    suspend fun buscarPorId(id: String): LembreteEntity?

    @Query("SELECT * FROM lembretes WHERE usuarioId = :usuarioId")
    suspend fun buscarPorUsuario(usuarioId: String): List<LembreteEntity>

    @Query("SELECT * FROM lembretes WHERE usuarioId = :usuarioId AND ativo = 1")
    suspend fun buscarAtivosPorUsuario(usuarioId: String): List<LembreteEntity>

    @Update
    suspend fun atualizar(lembrete: LembreteEntity)

    @Delete
    suspend fun excluir(lembrete: LembreteEntity)
}
