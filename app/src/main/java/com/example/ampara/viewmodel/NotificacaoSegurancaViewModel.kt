package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.entity.NotificacaoSegurancaEntity
import com.example.ampara.data.repository.NotificacaoSegurancaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificacaoSegurancaViewModel @Inject constructor(
    private val notificacaoSegurancaRepository: NotificacaoSegurancaRepository,
) : ViewModel() {

    private val _notificacoesState = MutableStateFlow<List<NotificacaoSegurancaEntity>>(emptyList())
    val notificacoesState: StateFlow<List<NotificacaoSegurancaEntity>> = _notificacoesState.asStateFlow()

    fun carregarNotificacoesPorUsuario(usuarioId: String) {
        viewModelScope.launch {
            _notificacoesState.value = notificacaoSegurancaRepository.listarNotificacoesPorUsuario(usuarioId)
        }
    }

    fun salvarNotificacao(notificacao: NotificacaoSegurancaEntity) {
        viewModelScope.launch {
            notificacaoSegurancaRepository.salvarNotificacao(notificacao)
            carregarNotificacoesPorUsuario(notificacao.usuarioId)
        }
    }

    fun marcarComoLida(notificacao: NotificacaoSegurancaEntity) {
        viewModelScope.launch {
            val atualizada = notificacao.copy(lida = true)
            notificacaoSegurancaRepository.atualizarNotificacao(atualizada)
            carregarNotificacoesPorUsuario(notificacao.usuarioId)
        }
    }
}
