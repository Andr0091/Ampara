package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.repository.TokenPareamentoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class TokenPareamentoViewModel @Inject constructor(
    private val repository: TokenPareamentoRepository
) : ViewModel() {

    val indisponibilidade = com.example.ampara.model.ContencaoRedeApoio.mensagem
    fun gerarToken(usuarioId: String) = Unit // Sem chamada remota durante a contenção.
}
