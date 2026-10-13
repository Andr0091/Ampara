package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.entity.ConsentimentoEntity
import com.example.ampara.data.repository.ConsentimentoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConsentimentoViewModel @Inject constructor(
    private val consentimentoRepository: ConsentimentoRepository,
) : ViewModel() {

    private val _consentimentosState = MutableStateFlow<List<ConsentimentoEntity>>(emptyList())
    val consentimentosState: StateFlow<List<ConsentimentoEntity>> = _consentimentosState.asStateFlow()

    fun carregarConsentimentosPorUsuario(usuarioId: String) {
        viewModelScope.launch {
            _consentimentosState.value = consentimentoRepository.listarConsentimentosPorUsuario(usuarioId)
        }
    }

    fun salvarConsentimento(consentimento: ConsentimentoEntity, onConcluido: ((Boolean, String?) -> Unit)? = null) {
        viewModelScope.launch {
            try {
                consentimentoRepository.salvarConsentimento(consentimento)
                val verificado = consentimentoRepository.buscarPorId(consentimento.id)
                if (verificado == consentimento) {
                    _consentimentosState.value = consentimentoRepository.listarConsentimentosPorUsuario(consentimento.usuarioId)
                    onConcluido?.invoke(true, null)
                } else {
                    onConcluido?.invoke(false, "Falha ao verificar registro de consentimento no banco.")
                }
            } catch (e: Exception) {
                onConcluido?.invoke(false, e.localizedMessage)
            }
        }
    }

    fun atualizarConsentimento(consentimento: ConsentimentoEntity) {
        viewModelScope.launch {
            consentimentoRepository.atualizarConsentimento(consentimento)
            carregarConsentimentosPorUsuario(consentimento.usuarioId)
        }
    }
}
