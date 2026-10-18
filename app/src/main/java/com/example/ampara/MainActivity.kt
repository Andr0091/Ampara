package com.example.ampara

import android.content.Intent
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.ampara.alarmes.AlarmesLocais
import com.example.ampara.model.Ocorrencia
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.ui.navigation.AmparaNavHost
import com.example.ampara.ui.theme.AmparaTheme
import com.example.ampara.ui.theme.FontScale
import com.example.ampara.viewmodel.UsuarioViewModel
import com.example.ampara.viewmodel.IdentidadeOnlineViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var sessaoManager: SessaoManager

    @Inject lateinit var alarmesLocais: AlarmesLocais
    private var ocorrenciaNotificacao by mutableStateOf<Ocorrencia?>(null)

    private fun receberNotificacao(entrada: Intent) {
        if (entrada.action != AlarmesLocais.ABRIR) return
        lifecycleScope.launch {
            ocorrenciaNotificacao = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                alarmesLocais.abrirValidada(entrada)
            }?.takeIf { it.usuarioId == sessaoManager.usuarioIdAtual }
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        receberNotificacao(intent)
    }
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) { runCatching { alarmesLocais.reconciliar() } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        receberNotificacao(intent)
        setContent {
            val usuarioIdAtual by sessaoManager.usuarioIdState.collectAsState()
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val identidadeOnlineViewModel: IdentidadeOnlineViewModel = hiltViewModel()
            val usuarioState by usuarioViewModel.usuarioState.collectAsState()
            var fonteTemporaria by remember(usuarioIdAtual) {
                mutableStateOf<FontScale?>(null)
            }
            var contrasteTemporario by remember(usuarioIdAtual) {
                mutableStateOf<Boolean?>(null)
            }
            var modoEscuroTemporario by remember(usuarioIdAtual) {
                mutableStateOf<Boolean?>(null)
            }

            LaunchedEffect(usuarioIdAtual) {
                identidadeOnlineViewModel.verificar(usuarioIdAtual)
                usuarioViewModel.limparUsuarioEmMemoria()
                usuarioIdAtual?.takeIf { it.isNotBlank() }?.let {
                    usuarioViewModel.carregarUsuario(it)
                }
            }

            // Não aplicar o usuário anterior enquanto a nova consulta ainda está em andamento.
            val usuarioTema = usuarioState?.takeIf {
                !usuarioIdAtual.isNullOrBlank() && it.id == usuarioIdAtual && it.excluidoEm == null
            }

            LaunchedEffect(usuarioTema?.id, usuarioTema?.papelLocal) {
                if (usuarioTema != null && sessaoManager.usuarioIdAtual == usuarioTema.id)
                    sessaoManager.modoApoiadorAtivo = usuarioTema.cuidadorLocal
            }

            val fontScale = when (usuarioTema?.tamanhoFonte) {
                "PEQUENO" -> FontScale.PEQUENO
                "GRANDE" -> FontScale.GRANDE
                "EXTRA_GRANDE" -> FontScale.EXTRA_GRANDE
                else -> FontScale.MEDIO
            }

            LaunchedEffect(
                contrasteTemporario,
                usuarioTema?.altoContraste,
                modoEscuroTemporario,
                usuarioTema?.modoEscuro
            ) {
                Log.d(
                    "AMPARA_TEMA",
                    "previewContraste=$contrasteTemporario | " +
                            "salvoContraste=${usuarioTema?.altoContraste} | " +
                            "previewModoEscuro=$modoEscuroTemporario | " +
                            "salvoModoEscuro=${usuarioTema?.modoEscuro}"
                )
            }

            AmparaTheme(
                darkTheme = if (usuarioTema != null) modoEscuroTemporario ?: usuarioTema.modoEscuro else false,
                fontScale = if (usuarioTema != null) fonteTemporaria ?: fontScale else FontScale.MEDIO,
                altoContraste = if (usuarioTema != null) contrasteTemporario ?: usuarioTema.altoContraste else false,
                perfil = com.example.ampara.model.enums.PerfilAcessibilidade.deStringBanco(usuarioTema?.perfilAcessibilidade),
            ) {
                AmparaNavHost(
                    sessaoManager = sessaoManager,
                    alarmesLocais = alarmesLocais,
                    ocorrenciaNotificacao = ocorrenciaNotificacao,
                    onNotificacaoConsumida = { ocorrenciaNotificacao = null },
                    identidadeOnlineViewModel = identidadeOnlineViewModel,
                    onPreviewFonte = { novaFonte ->
                        fonteTemporaria = novaFonte
                    },
                    onFonteSalva = {
                        sessaoManager.usuarioIdAtual?.let { id ->
                            usuarioViewModel.carregarUsuario(id)
                        }
                    },
                    onPreviewContraste = { novoContraste ->
                        contrasteTemporario = novoContraste
                    },
                    onPreviewModoEscuro = { novoModoEscuro ->
                        modoEscuroTemporario = novoModoEscuro
                    }
                )
            }

            LaunchedEffect(usuarioTema?.tamanhoFonte, fonteTemporaria) {
                if (
                    fonteTemporaria != null &&
                    usuarioTema?.tamanhoFonte == fonteTemporaria?.name
                ) {
                    fonteTemporaria = null
                }
            }

            LaunchedEffect(usuarioTema?.altoContraste, contrasteTemporario) {
                if (
                    contrasteTemporario != null &&
                    usuarioTema != null &&
                    usuarioTema.altoContraste == contrasteTemporario
                ) {
                    contrasteTemporario = null
                }
            }

            LaunchedEffect(usuarioTema?.modoEscuro, modoEscuroTemporario) {
                if (
                    modoEscuroTemporario != null &&
                    usuarioTema != null &&
                    usuarioTema.modoEscuro == modoEscuroTemporario
                ) {
                    modoEscuroTemporario = null
                }
            }
        }
    }
}
