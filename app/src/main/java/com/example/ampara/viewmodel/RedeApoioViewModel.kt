package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.entity.RedeApoioEntity
import com.example.ampara.data.repository.RedeApoioRepository
import com.example.ampara.data.repository.TokenPareamentoRepository
import com.example.ampara.model.TokenPareamento
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RedeApoioViewModel @Inject constructor(
    private val redeApoioRepository: RedeApoioRepository,
    private val tokenPareamentoRepository: TokenPareamentoRepository,
) : ViewModel() {

    private val _membrosRedeState = MutableStateFlow<List<RedeApoioEntity>>(emptyList())
    val membrosRedeState: StateFlow<List<RedeApoioEntity>> = _membrosRedeState.asStateFlow()

    private val _tokenPareamentoState = MutableStateFlow<TokenPareamento?>(null)
    val tokenPareamentoState: StateFlow<TokenPareamento?> = _tokenPareamentoState.asStateFlow()

    fun carregarMembrosRede(usuarioId: String) {
        viewModelScope.launch {
            _membrosRedeState.value = redeApoioRepository.listarMembrosRedeLocal(usuarioId)
        }
    }

    fun adicionarMembro(membro: RedeApoioEntity) {
        viewModelScope.launch {
            redeApoioRepository.adicionarMembroRedeLocal(membro)
            carregarMembrosRede(membro.usuarioId)
        }
    }

    fun atualizarMembro(membro: RedeApoioEntity) {
        viewModelScope.launch {
            redeApoioRepository.atualizarMembroRedeLocal(membro)
            carregarMembrosRede(membro.usuarioId)
        }
    }

    fun excluirMembro(membro: RedeApoioEntity) {
        viewModelScope.launch {
            redeApoioRepository.excluirMembroRedeLocal(membro)
            carregarMembrosRede(membro.usuarioId)
        }
    }

    fun gerarTokenPareamento(usuarioId: String) {
        viewModelScope.launch {
            _tokenPareamentoState.value = tokenPareamentoRepository.gerarTokenPareamento(usuarioId)
        }
    }
}
