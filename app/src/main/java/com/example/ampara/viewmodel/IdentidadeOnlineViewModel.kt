package com.example.ampara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.data.repository.IdentidadeOnlineRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoIdentidadeOnlineUi(
    val idLocal: String? = null,
    val carregando: Boolean = false,
    val mensagem: String = "Uso local disponível.",
    val confirmado: Boolean = false
)

@HiltViewModel
class IdentidadeOnlineViewModel @Inject constructor(
    private val repository: IdentidadeOnlineRepository,
    private val sessao: SessaoManager,
    private val sincronizacao: com.example.ampara.sincronizacao.SincronizacaoIdentidade
) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoIdentidadeOnlineUi())
    val estado = _estado.asStateFlow()
    private var verificacao: Job? = null
    private var conexao: Job? = null

    init {
        viewModelScope.launch {
            sincronizacao.motor.estados.collect { pedidos ->
                val id = sessao.usuarioIdAtual
                val pedido = pedidos[id] ?: return@collect
                _estado.value = EstadoIdentidadeOnlineUi(id, pedido.estado == "ENVIANDO", pedido.mensagem, pedido.estado == "CONCLUIDO")
            }
        }
    }
    fun verificar(idLocal: String?) {
        if (conexao?.isActive == true && _estado.value.idLocal == idLocal) return
        verificacao?.cancel()
        _estado.value = EstadoIdentidadeOnlineUi(idLocal)
        if (idLocal.isNullOrBlank()) return
        if (conexao?.isActive == true) {
            _estado.value = EstadoIdentidadeOnlineUi(idLocal, mensagem = "Uma operação online está em andamento. O uso local continua disponível.")
            return
        }
        verificacao = viewModelScope.launch {
            val pedido = sincronizacao.motor.estados.value[idLocal]
            if (pedido != null && pedido.estado != "CONCLUIDO") {
                _estado.value = EstadoIdentidadeOnlineUi(idLocal, pedido.estado == "ENVIANDO", pedido.mensagem, pedido.estado == "CONCLUIDO")
                runCatching { sincronizacao.agendar(idLocal) }.onFailure { if (it is kotlinx.coroutines.CancellationException) throw it }
                return@launch
            }
            val resultado = repository.verificar(idLocal)
            if (sessao.usuarioIdAtual == idLocal)
                _estado.value = EstadoIdentidadeOnlineUi(idLocal, mensagem = resultado.mensagem, confirmado = resultado.confirmado)
        }
    }

    fun finalizarCadastro(idLocal: String, autorizado: Boolean, papel: String, concluido: (String?) -> Unit) {
        viewModelScope.launch {
            val erro = try {
                sincronizacao.registrarCadastro(idLocal, papel, autorizado)
                null
            } catch (e: kotlinx.coroutines.CancellationException) { throw e
            } catch (_: Exception) {
                sincronizacao.motor.estados.value[idLocal]?.takeIf { it.estado == "BLOQUEADO" }?.mensagem
                    ?: "Conta salva neste aparelho. Não foi possível confirmar o pedido online; nenhuma nova identidade foi criada por esta solicitação."
            }
            if (sessao.usuarioIdAtual == idLocal) concluido(erro)
        }
    }

    fun registrarSomenteLocal(idLocal: String) {
        viewModelScope.launch {
            val registrado = sincronizacao.motor.suspender(idLocal)
            if (sessao.usuarioIdAtual == idLocal) _estado.value = EstadoIdentidadeOnlineUi(idLocal,
                mensagem = if (registrado) "Uso local selecionado. Solicitação online suspensa; identidade anterior preservada." else
                    "Conta local salva. Não foi possível registrar a decisão online; nenhum dado foi enviado.")
        }
    }

    fun conectar(idLocal: String, autorizado: Boolean, papel: String) {
        if (conexao?.isActive == true || sessao.usuarioIdAtual != idLocal) return
        verificacao?.cancel()
        _estado.value = EstadoIdentidadeOnlineUi(idLocal, carregando = true, mensagem = "Conta local salva. Verificando conexão online...")
        conexao = viewModelScope.launch {
            try {
                if (!autorizado) return@launch
                sincronizacao.autorizar(idLocal, papel)
            } catch (e: kotlinx.coroutines.CancellationException) { throw e
            } catch (_: Exception) {
                if (sessao.usuarioIdAtual == idLocal) _estado.value = EstadoIdentidadeOnlineUi(idLocal,
                    mensagem = "Não foi possível confirmar o agendamento. Seus dados locais continuam salvos; a solicitação, se já gravada, será retomada ao abrir sua conta.")
            }
        }
    }
}
