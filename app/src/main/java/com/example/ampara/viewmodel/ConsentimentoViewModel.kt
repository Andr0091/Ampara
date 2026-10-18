package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.entity.ConsentimentoEntity
import com.example.ampara.data.repository.ConsentimentoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoSalvarConsentimento(val id: String? = null, val usuarioId: String? = null,
    val operacao: OperacaoStatus = OperacaoStatus.Idle)

@HiltViewModel
class ConsentimentoViewModel @Inject constructor(private val consentimentoRepository: ConsentimentoRepository) : ViewModel() {
    private val _consentimentosState = MutableStateFlow<List<ConsentimentoEntity>>(emptyList())
    val consentimentosState: StateFlow<List<ConsentimentoEntity>> = _consentimentosState.asStateFlow()
    private val _gravacao = MutableStateFlow(EstadoSalvarConsentimento())
    val gravacao = _gravacao.asStateFlow()

    fun carregarConsentimentosPorUsuario(usuarioId: String) {
        viewModelScope.launch { _consentimentosState.value = consentimentoRepository.listarConsentimentosPorUsuario(usuarioId) }
    }
    fun recuperarAceite(id: String, usuarioId: String) {
        val inicial = _gravacao.value
        if (inicial.operacao !is OperacaoStatus.Idle) return
        viewModelScope.launch {
            try {
                val salvo = consentimentoRepository.buscarPorId(id)
                if (_gravacao.value === inicial && salvo?.usuarioId == usuarioId && salvo.aceito && salvo.revogadoEm == null)
                    _gravacao.value = EstadoSalvarConsentimento(id, usuarioId, OperacaoStatus.Sucesso("Aceite confirmado."))
            } catch (e: CancellationException) { throw e
            } catch (_: Exception) { /* Não confirmar nem navegar com leitura incerta. */ }
        }
    }
    fun consumir(id: String) {
        if (_gravacao.value.id == id) _gravacao.value = _gravacao.value.copy(operacao = OperacaoStatus.Idle)
    }
    fun salvarConsentimento(consentimento: ConsentimentoEntity, onConcluido: ((Boolean, String?) -> Unit)? = null) {
        if (_gravacao.value.operacao is OperacaoStatus.Carregando) return
        _gravacao.value = EstadoSalvarConsentimento(consentimento.id, consentimento.usuarioId, OperacaoStatus.Carregando)
        viewModelScope.launch {
            val operacao = try {
                consentimentoRepository.salvarConsentimento(consentimento)
                check(consentimentoRepository.buscarPorId(consentimento.id) == consentimento)
                _consentimentosState.value = consentimentoRepository.listarConsentimentosPorUsuario(consentimento.usuarioId)
                OperacaoStatus.Sucesso("Aceite confirmado.")
            } catch (e: CancellationException) { throw e
            } catch (_: Exception) { OperacaoStatus.Erro("Não foi possível confirmar o aceite. Tente novamente.") }
            _gravacao.value = EstadoSalvarConsentimento(consentimento.id, consentimento.usuarioId, operacao)
            // Callback de UI não faz parte da confirmação da transação.
            onConcluido?.invoke(operacao is OperacaoStatus.Sucesso, (operacao as? OperacaoStatus.Erro)?.mensagem)
        }
    }
    fun atualizarConsentimento(consentimento: ConsentimentoEntity) {
        viewModelScope.launch {
            consentimentoRepository.atualizarConsentimento(consentimento)
            carregarConsentimentosPorUsuario(consentimento.usuarioId)
        }
    }
}
