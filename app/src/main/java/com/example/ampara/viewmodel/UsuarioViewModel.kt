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

    fun carregarUsuario(usuarioId: String) {
        viewModelScope.launch {
            _usuarioState.value = usuarioRepository.buscarUsuario(usuarioId)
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
        }
    }

    fun salvarUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            usuarioRepository.salvarUsuarioLocal(usuario)
            _usuarioState.value = usuario
        }
    }

    fun atualizarUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            usuarioRepository.atualizarUsuarioLocal(usuario)
            _usuarioState.value = usuario
        }
    }

    fun excluirUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            usuarioRepository.excluirUsuarioLocal(usuario)
            _usuarioState.value = null
        }
    }
}
