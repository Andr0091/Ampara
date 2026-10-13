package com.example.ampara

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.ui.navigation.AmparaNavHost
import com.example.ampara.ui.theme.AmparaTheme
import com.example.ampara.ui.theme.FontScale
import com.example.ampara.viewmodel.UsuarioViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val sessaoManager = remember { SessaoManager(context) }
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuarioState by usuarioViewModel.usuarioState.collectAsState()
            var fonteTemporaria by remember {
                mutableStateOf<FontScale?>(null)
            }
            var contrasteTemporario by remember {
                mutableStateOf<Boolean?>(null)
            }

            LaunchedEffect(sessaoManager.usuarioIdAtual) {
                val id = sessaoManager.usuarioIdAtual
                if (!id.isNullOrBlank()) {
                    usuarioViewModel.carregarUsuario(id)
                }
            }

            val fontScale = when (usuarioState?.tamanhoFonte) {
                "PEQUENO" -> FontScale.PEQUENO
                "GRANDE" -> FontScale.GRANDE
                "EXTRA_GRANDE" -> FontScale.EXTRA_GRANDE
                else -> FontScale.MEDIO
            }

            AmparaTheme(
                fontScale = fonteTemporaria ?: fontScale,
                altoContraste = contrasteTemporario
                    ?: (usuarioState?.altoContraste ?: false),
            ) {
                AmparaNavHost(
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

                )
            }
            LaunchedEffect(usuarioState?.tamanhoFonte, fonteTemporaria) {
                if (
                    fonteTemporaria != null &&
                    usuarioState?.tamanhoFonte == fonteTemporaria?.name
                ) {
                    fonteTemporaria = null
                }
            }

            LaunchedEffect(usuarioState?.altoContraste, contrasteTemporario) {
                if (
                    contrasteTemporario != null &&
                    usuarioState != null &&
                    usuarioState?.altoContraste == contrasteTemporario
                ) {
                    contrasteTemporario = null
                }
            }
        }
    }
}
