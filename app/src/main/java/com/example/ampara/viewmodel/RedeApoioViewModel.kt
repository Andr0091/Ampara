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

    private val _indisponibilidade = MutableStateFlow(com.example.ampara.model.ContencaoRedeApoio.mensagem)
    val indisponibilidade: StateFlow<String> = _indisponibilidade.asStateFlow()

    private fun informarBloqueio() {
        _membrosRedeState.value = emptyList()
        _tokenPareamentoState.value = null
        _indisponibilidade.value = com.example.ampara.model.ContencaoRedeApoio.mensagem
    }

    // Não transformar vínculos locais legados em autorização ou em lista remota.
    fun carregarMembrosRede(usuarioId: String) = informarBloqueio()
    fun adicionarMembro(membro: RedeApoioEntity) = informarBloqueio()
    fun atualizarMembro(membro: RedeApoioEntity) = informarBloqueio()
    fun excluirMembro(membro: RedeApoioEntity) = informarBloqueio()
    fun gerarTokenPareamento(usuarioId: String) = informarBloqueio()
}
