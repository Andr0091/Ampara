package com.example.ampara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ampara.data.local.entity.NotificacaoSegurancaEntity

@Dao
interface NotificacaoSegurancaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(notificacao: NotificacaoSegurancaEntity)

    @Query("SELECT * FROM notificacoes_seguranca WHERE id = :id")
    suspend fun buscarPorId(id: String): NotificacaoSegurancaEntity?

    @Query("SELECT * FROM notificacoes_seguranca WHERE usuarioId = :usuarioId")
    suspend fun buscarPorUsuario(usuarioId: String): List<NotificacaoSegurancaEntity>

    @Update
    suspend fun atualizar(notificacao: NotificacaoSegurancaEntity)

    @Delete
    suspend fun excluir(notificacao: NotificacaoSegurancaEntity)
}
