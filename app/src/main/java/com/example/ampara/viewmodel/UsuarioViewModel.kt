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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import javax.inject.Inject

data class EstadoDadosPessoais(val usuarioId: String? = null, val operacao: OperacaoStatus = OperacaoStatus.Idle)

@HiltViewModel
class UsuarioViewModel @Inject constructor(
    private val usuarioRepository: UsuarioRepository,
) : ViewModel() {

    private val _usuarioState = MutableStateFlow<UsuarioEntity?>(null)
    val usuarioState: StateFlow<UsuarioEntity?> = _usuarioState.asStateFlow()

    private val _operacaoState = MutableStateFlow<OperacaoStatus>(OperacaoStatus.Idle)
    val operacaoState: StateFlow<OperacaoStatus> = _operacaoState.asStateFlow()

    private var carregamentoUsuario: Job? = null
    private var gravacaoIdentidadeEmAndamento = false
    private var gravacaoPreferenciasEmAndamento = false
    private val _dadosPessoaisGravacao = MutableStateFlow(EstadoDadosPessoais())
    val dadosPessoaisGravacao = _dadosPessoaisGravacao.asStateFlow()

    fun limparUsuarioEmMemoria() {
        carregamentoUsuario?.cancel()
        carregamentoUsuario = null
        _usuarioState.value = null
        _operacaoState.value = OperacaoStatus.Idle
    }

    fun carregarUsuario(usuarioId: String) {
        if ((gravacaoIdentidadeEmAndamento || gravacaoPreferenciasEmAndamento) && _usuarioState.value?.id == usuarioId) return
        carregamentoUsuario?.cancel()
        if (_usuarioState.value?.id != usuarioId) _usuarioState.value = null
        carregamentoUsuario = viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando
            try {
                val usuario = usuarioRepository.buscarUsuario(usuarioId)
                currentCoroutineContext().ensureActive()
                _usuarioState.value = usuario?.takeIf { it.excluidoEm == null }
                _operacaoState.value = OperacaoStatus.Idle
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _operacaoState.value = OperacaoStatus.Erro("Não foi possível confirmar a operação. Tente novamente.")
            }
        }
    }

    suspend fun buscarUsuarioAtivo(usuarioId: String): UsuarioEntity? {
        return try {
            usuarioRepository.buscarUsuario(usuarioId)
                ?.takeIf { it.excluidoEm == null }
        } catch (e: Exception) {
            _operacaoState.value = OperacaoStatus.Erro(
                "Não foi possível confirmar a operação. Tente novamente."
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
        if (gravacaoIdentidadeEmAndamento) { onResultado(false, "Aguarde a tentativa atual.", null); return }
        gravacaoIdentidadeEmAndamento = true
        viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando
            try {
                val usuario = usuarioRepository.autenticar(email, senha)
                if (usuario != null) {
                    _usuarioState.value = usuario
                    onResultado(true, null, usuario)
                } else onResultado(false, "Não foi possível entrar com os dados informados. Contas apenas locais precisam da sessão já autorizada.", null)
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { onResultado(false, "Não foi possível entrar. Tente novamente.", null) }
            finally { gravacaoIdentidadeEmAndamento = false; _operacaoState.value = OperacaoStatus.Idle }
        }
    }


    fun salvarUsuario(
        usuario: UsuarioEntity,
        onConcluido: ((Boolean, String?) -> Unit)? = null
    ) {
        if (gravacaoIdentidadeEmAndamento) {
            onConcluido?.invoke(false, "Já existe um salvamento em andamento. Aguarde e tente novamente.")
            return
        }
        gravacaoIdentidadeEmAndamento = true
        viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando

            try {
                val verificado = usuarioRepository.criarUsuarioLocal(usuario)

                if (verificado.id == usuario.id) {
                    _usuarioState.value = verificado
                    _operacaoState.value =
                        OperacaoStatus.Sucesso("Usuário salvo com sucesso.")

                    onConcluido?.invoke(true, null)
                } else {
                    val mensagem = "Falha ao confirmar gravação do usuário no banco."
                    _operacaoState.value = OperacaoStatus.Erro(mensagem)
                    onConcluido?.invoke(false, mensagem)
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val mensagem = "Não foi possível confirmar a operação. Tente novamente."
                _operacaoState.value = OperacaoStatus.Erro(mensagem)
                onConcluido?.invoke(false, mensagem)
            } finally {
                gravacaoIdentidadeEmAndamento = false
            }
        }
    }

    fun concluirOnboarding(
        idEsperado: String?,
        novoUsuario: UsuarioEntity,
        aplicarAlteracoes: (UsuarioEntity) -> UsuarioEntity,
        onConcluido: (Boolean, String?) -> Unit
    ) {
        if (gravacaoIdentidadeEmAndamento) {
            onConcluido(false, "Já existe um salvamento em andamento. Aguarde e tente novamente.")
            return
        }
        gravacaoIdentidadeEmAndamento = true
        viewModelScope.launch {
            _operacaoState.value = OperacaoStatus.Carregando
            try {
                val verificado = if (idEsperado != null) {
                    usuarioRepository.atualizarUsuarioNoOnboarding(idEsperado, aplicarAlteracoes)
                } else {
                    usuarioRepository.criarUsuarioLocal(novoUsuario)
                }
                _usuarioState.value = verificado
                _operacaoState.value = OperacaoStatus.Sucesso("Onboarding salvo com sucesso.")
                onConcluido(true, null)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val erro = "Não foi possível confirmar a operação. Tente novamente."
                _operacaoState.value = OperacaoStatus.Erro(erro)
                onConcluido(false, erro)
            } finally {
                gravacaoIdentidadeEmAndamento = false
            }
        }
    }



    fun atualizarUsuario(usuario: UsuarioEntity, onConcluido: ((Boolean, String?) -> Unit)? = null) {
        if (gravacaoPreferenciasEmAndamento) {
            onConcluido?.invoke(false, "Já existe um salvamento em andamento. Aguarde.")
            return
        }
        gravacaoPreferenciasEmAndamento = true
        val contextoEsperado = _usuarioState.value?.id
        _operacaoState.value = OperacaoStatus.Carregando
        viewModelScope.launch {
            val resultado = try {
                check(usuarioRepository.atualizarUsuarioLocal(usuario) == 1)
                val verificado = checkNotNull(usuarioRepository.buscarUsuario(usuario.id))
                check(verificado.id == usuario.id && verificado.tamanhoFonte == usuario.tamanhoFonte &&
                    verificado.altoContraste == usuario.altoContraste && verificado.modoEscuro == usuario.modoEscuro &&
                    verificado.perfilAcessibilidade == usuario.perfilAcessibilidade)
                if (_usuarioState.value?.id == contextoEsperado) {
                    _usuarioState.value = verificado
                    OperacaoStatus.Sucesso("Configurações salvas com sucesso.")
                } else OperacaoStatus.Erro("A conta mudou durante a gravação.")
            } catch (e: CancellationException) { throw e
            } catch (_: Exception) { OperacaoStatus.Erro("Não foi possível confirmar a operação. Tente novamente.")
            } finally { gravacaoPreferenciasEmAndamento = false }
            // Só publicar na interface que iniciou a operação; nunca substituir a conta carregada depois.
            if (_usuarioState.value?.id == usuario.id || _usuarioState.value?.id == contextoEsperado)
                _operacaoState.value = resultado
            onConcluido?.invoke(resultado is OperacaoStatus.Sucesso, (resultado as? OperacaoStatus.Erro)?.mensagem)
        }
    }


    fun salvarDadosPessoais(
        id: String, nome: String, sobrenome: String, telefone: String?,
        sessaoAtual: () -> String?, onResultado: (Boolean, String?) -> Unit
    ) {
        if (gravacaoIdentidadeEmAndamento) {
            onResultado(false, "Já existe um salvamento em andamento. Aguarde.")
            return
        }
        if (sessaoAtual() != id || _usuarioState.value?.id != id) {
            onResultado(false, "A sessão mudou. Volte e tente novamente.")
            return
        }
        gravacaoIdentidadeEmAndamento = true
        _dadosPessoaisGravacao.value = EstadoDadosPessoais(id, OperacaoStatus.Carregando)
        viewModelScope.launch {
            try {
                check(sessaoAtual() == id) { "A sessão mudou." }
                val confirmado = usuarioRepository.atualizarDadosPessoais(id, nome, sobrenome, telefone)
                if (sessaoAtual() == id && _usuarioState.value?.id == id) {
                    _usuarioState.value = confirmado
                    _dadosPessoaisGravacao.value = EstadoDadosPessoais(id, OperacaoStatus.Sucesso("Dados pessoais salvos."))
                    onResultado(true, null)
                } else {
                    _dadosPessoaisGravacao.value = EstadoDadosPessoais(id, OperacaoStatus.Erro("A sessão mudou durante o salvamento."))
                    onResultado(false, "A sessão mudou durante o salvamento.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _dadosPessoaisGravacao.value = EstadoDadosPessoais(id, OperacaoStatus.Erro("Não foi possível confirmar a gravação. Seus campos foram mantidos; tente novamente."))
                onResultado(false, "Não foi possível confirmar a gravação. Seus campos foram mantidos; tente novamente.")
            } finally {
                gravacaoIdentidadeEmAndamento = false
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
                _operacaoState.value = OperacaoStatus.Erro("Não foi possível confirmar a operação. Tente novamente.")
            }
        }
    }

    fun limparStatus() {
        _operacaoState.value = OperacaoStatus.Idle
    }
}
