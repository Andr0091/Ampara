package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.data.local.entity.*
import com.example.ampara.data.repository.PlannerRepository
import com.example.ampara.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDateTime
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class EstadoPlanner(val usuario: String? = null, val lembretes: List<LembreteEntity> = emptyList(),
    val checkins: List<CheckinLembreteEntity> = emptyList(), val erro: String? = null)
data class RetornoPlanner(val usuario: String, val evento: String, val sucesso: Boolean, val mensagem: String)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlannerViewModel @Inject constructor(private val repo: PlannerRepository, private val sessao: SessaoManager) : ViewModel() {
    val agora = flow { while (true) { emit(LocalDateTime.now()); delay(15_000) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LocalDateTime.now())
    val estado = sessao.usuarioIdState.flatMapLatest { id ->
        if (id.isNullOrBlank()) flowOf(EstadoPlanner()) else
            combine(repo.observarLembretes(id), repo.observarCheckins(id)) { l, c -> EstadoPlanner(id, l, c) }
                .onStart { emit(EstadoPlanner(id)) }
                .catch { emit(EstadoPlanner(id, erro = "Não foi possível ler o Planner. Tente abrir novamente.")) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoPlanner())
    private val _ocupado = MutableStateFlow(false)
    val ocupado = _ocupado.asStateFlow()
    private val _mensagem = MutableStateFlow<String?>(null)
    val mensagem = _mensagem.asStateFlow()
    private val _retornos = MutableSharedFlow<RetornoPlanner>(extraBufferCapacity = 8)
    val retornos = _retornos.asSharedFlow() // Sem replay após recriação ou reinício.

    fun limparMensagem() { _mensagem.value = null }
    private fun operar(idUsuario: String, sucesso: String, callback: (Boolean) -> Unit = {},
                       chave: String = java.util.UUID.randomUUID().toString(), acao: suspend () -> Unit) {
        if (_ocupado.value) return
        _ocupado.value = true
        viewModelScope.launch {
            try {
                check(sessao.usuarioIdAtual == idUsuario && idUsuario.isNotBlank()) { "A sessão mudou. Reabra o Planner." }
                acao()
                if (sessao.usuarioIdAtual == idUsuario) {
                    _mensagem.value = sucesso
                    _retornos.tryEmit(RetornoPlanner(idUsuario, chave, true, sucesso))
                    callback(true)
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                if (sessao.usuarioIdAtual == idUsuario) {
                    _mensagem.value = if (e is IllegalArgumentException || e is IllegalStateException) e.message else "Não foi possível gravar no Room. Tente novamente."
                    _retornos.tryEmit(RetornoPlanner(idUsuario, "erro:${java.util.UUID.randomUUID()}", false, _mensagem.value ?: "Operação não confirmada."))
                    callback(false)
                }
            } finally { _ocupado.value = false }
        }
    }
    fun salvar(usuario: String, id: String, dados: DadosLembrete, editar: Boolean, callback: (Boolean) -> Unit) =
        operar(usuario, "Lembrete salvo e conferido no aparelho.", callback) { repo.salvar(usuario, id, dados, editar) }
    fun excluir(usuario: String, id: String) = operar(usuario, "Lembrete excluído. Histórico preservado.") { repo.excluir(usuario, id) }
    fun confirmar(usuario: String, o: Ocorrencia) = operar(usuario, "Ocorrência confirmada no aparelho.", chave = "confirmar:${o.id}") { repo.confirmar(usuario, o.lembreteId, o.previstaOriginal) }
}
