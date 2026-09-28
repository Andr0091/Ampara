package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.entity.ConversaAraEntity
import com.example.ampara.data.repository.ConversaAraRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversaAraViewModel @Inject constructor(
    private val conversaAraRepository: ConversaAraRepository,
) : ViewModel() {

    private val _historicoState = MutableStateFlow<List<ConversaAraEntity>>(emptyList())
    val historicoState: StateFlow<List<ConversaAraEntity>> = _historicoState.asStateFlow()

    fun carregarHistoricoConversa(usuarioId: String) {
        viewModelScope.launch {
            _historicoState.value = conversaAraRepository.obterHistoricoConversa(usuarioId)
        }
    }

    fun enviarMensagem(mensagem: ConversaAraEntity) {
        viewModelScope.launch {
            conversaAraRepository.guardarMensagem(mensagem)
            carregarHistoricoConversa(mensagem.usuarioId)
        }
    }

    fun excluirMensagem(mensagem: ConversaAraEntity) {
        viewModelScope.launch {
            conversaAraRepository.excluirMensagem(mensagem)
            carregarHistoricoConversa(mensagem.usuarioId)
        }
    }
}
