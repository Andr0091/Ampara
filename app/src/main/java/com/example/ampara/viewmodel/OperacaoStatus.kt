package com.example.ampara.viewmodel

sealed class OperacaoStatus {
    object Idle : OperacaoStatus()
    object Carregando : OperacaoStatus()
    data class Sucesso(val mensagem: String) : OperacaoStatus()
    data class Erro(val mensagem: String) : OperacaoStatus()
}
