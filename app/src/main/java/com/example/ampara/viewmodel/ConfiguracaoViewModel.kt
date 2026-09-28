package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.entity.ConfiguracaoSaudacaoEntity
import com.example.ampara.data.repository.ConfiguracaoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConfiguracaoViewModel @Inject constructor(
    private val configuracaoRepository: ConfiguracaoRepository,
) : ViewModel() {

    private val _configuracaoState = MutableStateFlow<ConfiguracaoSaudacaoEntity?>(null)
    val configuracaoState: StateFlow<ConfiguracaoSaudacaoEntity?> = _configuracaoState.asStateFlow()

    fun carregarConfiguracao(usuarioId: String) {
        viewModelScope.launch {
            _configuracaoState.value = configuracaoRepository.buscarPorUsuario(usuarioId)
        }
    }

    fun salvarConfiguracao(configuracao: ConfiguracaoSaudacaoEntity) {
        viewModelScope.launch {
            configuracaoRepository.salvarConfiguracaoSaudacao(configuracao)
            _configuracaoState.value = configuracao
        }
    }

    fun atualizarConfiguracao(configuracao: ConfiguracaoSaudacaoEntity) {
        viewModelScope.launch {
            configuracaoRepository.atualizarConfiguracaoSaudacao(configuracao)
            _configuracaoState.value = configuracao
        }
    }
}
