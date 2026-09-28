package com.example.ampara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ampara.data.local.entity.ConfiguracaoSaudacaoEntity

@Dao
interface ConfiguracaoSaudacaoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(saudacao: ConfiguracaoSaudacaoEntity)

    @Query("SELECT * FROM configuracoes_saudacao WHERE id = :id")
    suspend fun buscarPorId(id: String): ConfiguracaoSaudacaoEntity?

    @Query("SELECT * FROM configuracoes_saudacao WHERE usuarioId = :usuarioId")
    suspend fun buscarPorUsuario(usuarioId: String): ConfiguracaoSaudacaoEntity?

    @Update
    suspend fun atualizar(saudacao: ConfiguracaoSaudacaoEntity)

    @Delete
    suspend fun excluir(saudacao: ConfiguracaoSaudacaoEntity)
}
