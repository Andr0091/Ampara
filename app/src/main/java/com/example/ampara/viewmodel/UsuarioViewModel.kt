package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.data.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsuarioViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository,
) : ViewModel() {

    private val _usuarioState = MutableStateFlow<UsuarioEntity?>(null)
    val usuarioState: StateFlow<UsuarioEntity?> = _usuarioState.asStateFlow()

    private val _operacaoState = MutableStateFlow<OperacaoStatus>(OperacaoStatus.Idle)
    val operacaoState: StateFlow<OperacaoStatus> = _operacaoState.asStateFlow()

    fun carregarUsuario(usuarioId: String) {
        viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando
            try {
                _usuarioState.value = usuarioRepository.buscarUsuario(usuarioId)
                _operacaoState.value = OperacaoStatus.Idle
            } catch (e: Exception) {
                _operacaoState.value = OperacaoStatus.Erro("Falha ao carregar dados do usuário: ${e.localizedMessage}")
            }
        }
    }

    // Atualmente o login utiliza somente os dados locais.
    // Futuramente este fluxo poderá consultar a autenticação online.
    fun autenticarLocal(
        email: String,
        senha: String,
        onResultado: (sucesso: Boolean, erro: String?, usuario: UsuarioEntity?) -> Unit
    ) {
        viewModelScope.launch {
            val emailLimpo = email.trim().lowercase()
            if (emailLimpo.isBlank() || senha.isBlank()) {
                onResultado(false, "Preencha o e-mail e a senha para entrar.", null)
                return@launch
            }

            try {
                val usuarioEncontrado = usuarioRepository.buscarPorEmailOuTelefone(emailLimpo)

                if (usuarioEncontrado != null && usuarioEncontrado.excluidoEm == null) {
                    if (usuarioEncontrado.senha == null || usuarioEncontrado.senha == senha) {
                        _usuarioState.value = usuarioEncontrado
                        onResultado(true, null, usuarioEncontrado)
                    } else {
                        onResultado(false, "Senha incorreta. Verifique os dados digitados.", null)
                    }
                } else {
                    onResultado(false, "Usuário não cadastrado no banco local.", null)
                }
            } catch (e: Exception) {
                onResultado(false, "Erro ao autenticar no banco: ${e.localizedMessage}", null)
            }
        }
    }

    fun salvarUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando
            try {
                usuarioRepository.salvarUsuarioLocal(usuario)
                _usuarioState.value = usuario
                _operacaoState.value = OperacaoStatus.Sucesso("Usuário salvo com sucesso.")
            } catch (e: Exception) {
                _operacaoState.value = OperacaoStatus.Erro("Erro ao salvar no banco: ${e.localizedMessage}")
            }
        }
    }

    fun atualizarUsuario(usuario: UsuarioEntity, onConcluido: ((Boolean, String?) -> Unit)? = null) {
        viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando
            try {
                usuarioRepository.atualizarUsuarioLocal(usuario)
                _usuarioState.value = usuario
                _operacaoState.value = OperacaoStatus.Sucesso("Configurações salvas com sucesso.")
                onConcluido?.invoke(true, null)
            } catch (e: Exception) {
                _operacaoState.value = OperacaoStatus.Erro("Erro ao atualizar no banco: ${e.localizedMessage}")
                onConcluido?.invoke(false, e.localizedMessage)
            }
        }
    }

    fun excluirUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando
            try {
                usuarioRepository.excluirUsuarioLocal(usuario)
                _usuarioState.value = null
                _operacaoState.value = OperacaoStatus.Idle
            } catch (e: Exception) {
                _operacaoState.value = OperacaoStatus.Erro("Erro ao excluir usuário: ${e.localizedMessage}")
            }
        }
    }

    fun limparStatus() {
        _operacaoState.value = OperacaoStatus.Idle
    }
}
