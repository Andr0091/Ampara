package com.example.ampara.model

import com.example.ampara.model.enums.PerfilAcessibilidade
import com.example.ampara.model.enums.TamanhoFonte

data class Usuario(
    val id: String,
    val nome: String,
    val sobrenome: String,
    val dataNascimento: String?,
    val telefone: String?,
    val perfilAcessibilidade: PerfilAcessibilidade = PerfilAcessibilidade.ELDER,
    val tamanhoFonte: TamanhoFonte = TamanhoFonte.MEDIO,
    val altoContraste: Boolean = false,
    val biometriaHabilitada: Boolean = false,
    val modoAssistidoAtivo: Boolean = false,
    val onBoardingConcluido: Boolean = false,
    val criadoEm: String,
    val atualizadoEm: String,
    val excluidoEm: String?
)