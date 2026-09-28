package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.entity.CheckinLembreteEntity
import com.example.ampara.data.repository.CheckinLembreteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckinLembreteViewModel @Inject constructor(
    private val checkinLembreteRepository: CheckinLembreteRepository,
) : ViewModel() {

    private val _checkinsState = MutableStateFlow<List<CheckinLembreteEntity>>(emptyList())
    val checkinsState: StateFlow<List<CheckinLembreteEntity>> = _checkinsState.asStateFlow()

    fun carregarCheckinsPorUsuario(usuarioId: String) {
        viewModelScope.launch {
            _checkinsState.value = checkinLembreteRepository.listarCheckinsPorUsuario(usuarioId)
        }
    }

    fun carregarCheckinsPorLembrete(lembreteId: String) {
        viewModelScope.launch {
            _checkinsState.value = checkinLembreteRepository.listarCheckinsPorLembrete(lembreteId)
        }
    }

    fun registrarCheckin(checkin: CheckinLembreteEntity) {
        viewModelScope.launch {
            checkinLembreteRepository.inserirCheckin(checkin)
            carregarCheckinsPorUsuario(checkin.usuarioId)
        }
    }

    fun atualizarCheckin(checkin: CheckinLembreteEntity) {
        viewModelScope.launch {
            checkinLembreteRepository.atualizarCheckin(checkin)
            carregarCheckinsPorUsuario(checkin.usuarioId)
        }
    }

    fun excluirCheckin(checkin: CheckinLembreteEntity) {
        viewModelScope.launch {
            checkinLembreteRepository.excluirCheckin(checkin)
            carregarCheckinsPorUsuario(checkin.usuarioId)
        }
    }
}
