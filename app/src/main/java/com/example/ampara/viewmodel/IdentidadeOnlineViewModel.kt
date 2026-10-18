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
    private val sessao: SessaoManager
) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoIdentidadeOnlineUi())
    val estado = _estado.asStateFlow()
    private var verificacao: Job? = null
    private var conexao: Job? = null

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
            val resultado = repository.verificar(idLocal)
            if (sessao.usuarioIdAtual == idLocal)
                _estado.value = EstadoIdentidadeOnlineUi(idLocal, mensagem = resultado.mensagem, confirmado = resultado.confirmado)
        }
    }

    fun registrarSomenteLocal(idLocal: String) {
        viewModelScope.launch {
            val registrado = repository.registrarSomenteLocal(idLocal)
            if (sessao.usuarioIdAtual == idLocal) _estado.value = EstadoIdentidadeOnlineUi(idLocal,
                mensagem = if (registrado) "Conta salva somente neste aparelho." else
                    "Conta local salva. Não foi possível registrar a decisão online; nenhum dado foi enviado.")
        }
    }

    fun conectar(idLocal: String, autorizado: Boolean, papel: String) {
        if (conexao?.isActive == true || sessao.usuarioIdAtual != idLocal) return
        verificacao?.cancel()
        _estado.value = EstadoIdentidadeOnlineUi(idLocal, carregando = true, mensagem = "Conta local salva. Verificando conexão online...")
        conexao = viewModelScope.launch {
            val resultado = repository.conectar(idLocal, autorizado, papel)
            if (sessao.usuarioIdAtual == idLocal)
                _estado.value = EstadoIdentidadeOnlineUi(idLocal, mensagem = resultado.mensagem, confirmado = resultado.confirmado)
        }
    }
}
