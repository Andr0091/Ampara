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

    private val _carregamentoConcluido = MutableStateFlow(false)
    val carregamentoConcluido: StateFlow<Boolean> = _carregamentoConcluido.asStateFlow()

    fun carregarConfiguracao(usuarioId: String) {
        viewModelScope.launch {
            _carregamentoConcluido.value = false
            _operacaoState.value = OperacaoStatus.Carregando
            try {
                val config = configuracaoRepository.buscarPorUsuario(usuarioId)
                _configuracaoState.value = config
                _carregamentoConcluido.value = true
                _operacaoState.value = OperacaoStatus.Idle
            } catch (e: Exception) {
                _operacaoState.value = OperacaoStatus.Erro("Falha ao carregar configurações de voz: ${e.localizedMessage}")
            }
        }
    }

    fun salvarConfiguracao(
        configuracao: ConfiguracaoSaudacaoEntity,
        onConcluido: ((Boolean, String?) -> Unit)? = null
    ) {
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
                val verificado = configuracaoRepository.buscarPorUsuario(entityParaSalvar.usuarioId)
                if (verificado == entityParaSalvar) {
                    _configuracaoState.value = verificado
                    _operacaoState.value = OperacaoStatus.Sucesso("Configurações de voz salvas com sucesso.")
                    onConcluido?.invoke(true, null)
                } else {
                    val erro = "Não foi possível confirmar o salvamento no banco."
                    _operacaoState.value = OperacaoStatus.Erro(erro)
                    onConcluido?.invoke(false, erro)
                }
            } catch (e: Exception) {
                val erro = "Erro ao salvar configurações no banco: ${e.localizedMessage}"
                _operacaoState.value = OperacaoStatus.Erro(erro)
                onConcluido?.invoke(false, erro)
            }
        }
    }

    fun limparStatus() {
        _operacaoState.value = OperacaoStatus.Idle
    }
}
