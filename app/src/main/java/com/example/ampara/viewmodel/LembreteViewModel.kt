package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.entity.LembreteEntity
import com.example.ampara.data.repository.LembreteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LembreteViewModel @Inject constructor(
    private val lembreteRepository: LembreteRepository,
) : ViewModel() {

    private val _lembretesState = MutableStateFlow<List<LembreteEntity>>(emptyList())
    val lembretesState: StateFlow<List<LembreteEntity>> = _lembretesState.asStateFlow()

    private val _lembretesAtivosState = MutableStateFlow<List<LembreteEntity>>(emptyList())
    val lembretesAtivosState: StateFlow<List<LembreteEntity>> = _lembretesAtivosState.asStateFlow()

    fun carregarLembretesPorUsuario(usuarioId: String) {
        viewModelScope.launch {
            _lembretesState.value = lembreteRepository.listarLembretesPorUsuario(usuarioId)
        }
    }

    fun carregarLembretesAtivosPorUsuario(usuarioId: String) {
        viewModelScope.launch {
            _lembretesAtivosState.value = lembreteRepository.listarLembretesAtivosPorUsuario(usuarioId)
        }
    }

    fun criarLembrete(lembrete: LembreteEntity) {
        viewModelScope.launch {
            lembreteRepository.inserirLembrete(lembrete)
            carregarLembretesPorUsuario(lembrete.usuarioId)
        }
    }

    fun atualizarLembrete(lembrete: LembreteEntity) {
        viewModelScope.launch {
            lembreteRepository.atualizarLembrete(lembrete)
            carregarLembretesPorUsuario(lembrete.usuarioId)
        }
    }

    fun excluirLembrete(lembrete: LembreteEntity) {
        viewModelScope.launch {
            lembreteRepository.excluirLembrete(lembrete)
            carregarLembretesPorUsuario(lembrete.usuarioId)
        }
    }
}
