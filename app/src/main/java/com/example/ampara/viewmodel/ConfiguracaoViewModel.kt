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

    private val _operacaoState = MutableStateFlow<OperacaoStatus>(OperacaoStatus.Idle)
    val operacaoState: StateFlow<OperacaoStatus> = _operacaoState.asStateFlow()

    fun carregarConfiguracao(usuarioId: String) {
        viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando
            try {
                val config = configuracaoRepository.buscarPorUsuario(usuarioId)
                _configuracaoState.value = config
                _operacaoState.value = OperacaoStatus.Idle
            } catch (e: Exception) {
                _operacaoState.value = OperacaoStatus.Erro("Falha ao carregar configurações de voz: ${e.localizedMessage}")
            }
        }
    }

    fun salvarConfiguracao(configuracao: ConfiguracaoSaudacaoEntity) {
        viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando
            try {
                val existente = configuracaoRepository.buscarPorUsuario(configuracao.usuarioId)
                val entityParaSalvar = if (existente != null) {
                    configuracao.copy(id = existente.id)
                } else {
                    configuracao
                }

                configuracaoRepository.salvarConfiguracaoSaudacao(entityParaSalvar)
                _configuracaoState.value = entityParaSalvar
                _operacaoState.value = OperacaoStatus.Sucesso("Configurações de voz salvas com sucesso.")
            } catch (e: Exception) {
                _operacaoState.value = OperacaoStatus.Erro("Erro ao salvar configurações no banco: ${e.localizedMessage}")
            }
        }
    }

    fun limparStatus() {
        _operacaoState.value = OperacaoStatus.Idle
    }
}
