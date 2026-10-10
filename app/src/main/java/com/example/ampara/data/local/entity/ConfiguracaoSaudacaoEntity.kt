package com.example.ampara.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "configuracoes_saudacao",
    indices = [Index(value = ["usuarioId"], unique = true)]
)
data class ConfiguracaoSaudacaoEntity(
    @PrimaryKey
    val id: String,
    val usuarioId: String,
    val saudacaoAtiva: Boolean,
    val respostasEmVoz: Boolean = true,
    val formato: String,
    val timbreVoz: String?,
    val volumeVoz: Int,
    val velocidadeFala: Double,
    val lerMedicamentos: Boolean,
    val lerCompromissos: Boolean,
    val lerAlertasEmergencia: Boolean,
    val gatilhoAcelerometroAtivo: Boolean,
    val atualizadoEm: String
)
