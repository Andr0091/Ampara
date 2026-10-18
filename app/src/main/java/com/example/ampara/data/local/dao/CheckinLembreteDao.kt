package com.example.ampara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ampara.data.local.entity.CheckinLembreteEntity

@Dao
interface CheckinLembreteDao {
    @Query("SELECT * FROM checkins_lembretes WHERE usuarioId = :usuarioId ORDER BY dataHoraPrevista, id")
    fun observar(usuarioId: String): kotlinx.coroutines.flow.Flow<List<CheckinLembreteEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserirNovo(checkin: CheckinLembreteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(checkin: CheckinLembreteEntity)

    @Query("SELECT * FROM checkins_lembretes WHERE id = :id")
    suspend fun buscarPorId(id: String): CheckinLembreteEntity?

    @Query("SELECT * FROM checkins_lembretes WHERE lembreteId = :lembreteId")
    suspend fun buscarPorLembrete(lembreteId: String): List<CheckinLembreteEntity>

    @Query("SELECT * FROM checkins_lembretes WHERE usuarioId = :usuarioId")
    suspend fun buscarPorUsuario(usuarioId: String): List<CheckinLembreteEntity>

    @Update
    suspend fun atualizar(checkin: CheckinLembreteEntity)

    @Delete
    suspend fun excluir(checkin: CheckinLembreteEntity)
}
