package com.example.ampara.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "configuracoes_saudacao")
data class ConfiguracaoSaudacao(
    @PrimaryKey
    val id: String,
    val usuarioId: String,
    val saudacaoAtiva: Boolean,
    val formato: String,
    val timbreVoz: String?,
    val volumeVoz: Int,
    val velocidadeFala: Float,
    val lerMedicamentos: Boolean,
    val lerCompromissos: Boolean,
    val lerAlertasEmergencia: Boolean,
    val gatilhoAcelerometroAtivo: Boolean,
    val atualizadoEm: String
)