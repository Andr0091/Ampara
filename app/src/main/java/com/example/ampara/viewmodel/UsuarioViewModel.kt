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

    suspend fun buscarUsuarioAtivo(usuarioId: String): UsuarioEntity? {
        return try {
            usuarioRepository.buscarUsuario(usuarioId)
                ?.takeIf { it.excluidoEm == null }
        } catch (e: Exception) {
            _operacaoState.value = OperacaoStatus.Erro(
                "Erro ao buscar usuário: ${e.localizedMessage}"
            )
            null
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
                    val senhaCadastrada = usuarioEncontrado.senha
                    if (senhaCadastrada.isNullOrBlank()) {
                        onResultado(false, "Esta conta não possui senha cadastrada. Crie uma conta ou recupere seu acesso.", null)
                    } else if (senhaCadastrada == senha) {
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


    fun salvarUsuario(
        usuario: UsuarioEntity,
        onConcluido: ((Boolean, String?) -> Unit)? = null
    ) {
        viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando

            try {
                usuarioRepository.salvarUsuarioLocal(usuario)

                val verificado = usuarioRepository.buscarUsuario(usuario.id)

                if (verificado == usuario) {
                    _usuarioState.value = verificado
                    _operacaoState.value =
                        OperacaoStatus.Sucesso("Usuário salvo com sucesso.")

                    onConcluido?.invoke(true, null)
                } else {
                    val mensagem = "Falha ao confirmar gravação do usuário no banco."
                    _operacaoState.value = OperacaoStatus.Erro(mensagem)
                    onConcluido?.invoke(false, mensagem)
                }

            } catch (e: Exception) {
                val mensagem = "Erro ao salvar no banco: ${e.localizedMessage}"
                _operacaoState.value = OperacaoStatus.Erro(mensagem)
                onConcluido?.invoke(false, mensagem)
            }
        }
    }



    fun atualizarUsuario(
        usuario: UsuarioEntity,
        onConcluido: ((Boolean, String?) -> Unit)? = null
    ) {
        viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando

            try {
                val linhasAtualizadas = usuarioRepository.atualizarUsuarioLocal(usuario)

                if (linhasAtualizadas == 0) {
                    val mensagem = "Usuário não encontrado para atualização."
                    _operacaoState.value = OperacaoStatus.Erro(mensagem)
                    onConcluido?.invoke(false, mensagem)
                    return@launch
                }

                val verificado = usuarioRepository.buscarUsuario(usuario.id)

                if (verificado == usuario) {
                    _usuarioState.value = verificado
                    _operacaoState.value =
                        OperacaoStatus.Sucesso("Configurações salvas com sucesso.")

                    onConcluido?.invoke(true, null)
                } else {
                    val mensagem = "Os dados atualizados não foram confirmados no banco."
                    _operacaoState.value = OperacaoStatus.Erro(mensagem)
                    onConcluido?.invoke(false, mensagem)
                }

            } catch (e: Exception) {
                val mensagem = "Erro ao atualizar no banco: ${e.localizedMessage}"
                _operacaoState.value = OperacaoStatus.Erro(mensagem)
                onConcluido?.invoke(false, mensagem)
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
