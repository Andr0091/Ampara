package com.example.ampara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ampara.data.local.entity.ConsentimentoEntity

@Dao
interface ConsentimentoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(consentimento: ConsentimentoEntity)

    @Query("SELECT * FROM consentimentos WHERE id = :id")
    suspend fun buscarPorId(id: String): ConsentimentoEntity?

    @Query("SELECT * FROM consentimentos WHERE usuarioId = :usuarioId")
    suspend fun buscarPorUsuario(usuarioId: String): List<ConsentimentoEntity>

    @Update
    suspend fun atualizar(consentimento: ConsentimentoEntity)

    @Delete
    suspend fun excluir(consentimento: ConsentimentoEntity)
}
