package com.example.ampara.ui.navigation

import com.example.ampara.alarmes.AlarmesLocais
import com.example.ampara.alarmes.PermissoesAlarmes
import com.example.ampara.model.Ocorrencia
import androidx.navigation.compose.currentBackStackEntryAsState
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import com.example.ampara.viewmodel.OperacaoStatus
import java.time.Instant
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ampara.data.local.SessaoManager
import com.example.ampara.data.local.entity.CheckinLembreteEntity
import com.example.ampara.data.local.entity.ConfiguracaoSaudacaoEntity
import com.example.ampara.data.local.entity.ConsentimentoEntity
import com.example.ampara.data.local.entity.ConversaAraEntity
import com.example.ampara.data.local.entity.LembreteEntity
import com.example.ampara.data.local.entity.UsuarioEntity
import com.example.ampara.model.Lembrete
import com.example.ampara.model.enums.CriadoVia
import com.example.ampara.model.enums.NivelPermissao
import com.example.ampara.model.enums.PerfilAcessibilidade
import com.example.ampara.model.enums.Status
import com.example.ampara.model.enums.StatusLembrete
import com.example.ampara.model.enums.TipoLembrete
import com.example.ampara.ui.components.MainDestination
import com.example.ampara.ui.screens.PrivacyPolicyScreen
import com.example.ampara.ui.screens.SplashScreen
import com.example.ampara.ui.screens.ara.ConversaAraScreen
import com.example.ampara.ui.screens.auth.LoginScreen
import com.example.ampara.ui.screens.auth.RecoverPasswordScreen
import com.example.ampara.ui.screens.auth.RegisterScreen
import com.example.ampara.ui.screens.auth.onboarding.OnboardingDados
import com.example.ampara.ui.screens.auth.onboarding.OnboardingScreen
import com.example.ampara.ui.screens.core.home.HomeScreen
import com.example.ampara.ui.screens.core.home.ReminderSummary
import com.example.ampara.ui.screens.core.planner.AgendaItem
import com.example.ampara.ui.screens.core.planner.HistoryItem
import com.example.ampara.ui.screens.core.planner.HistoryScreen
import com.example.ampara.ui.screens.core.planner.PlannerScreen
import com.example.ampara.ui.screens.lembretes.ConfirmReminderScreen
import com.example.ampara.ui.screens.lembretes.CreateReminderScreen
import com.example.ampara.ui.screens.network.HomeScreenApoio
import com.example.ampara.ui.screens.network.SupportNetworkScreen
import com.example.ampara.ui.screens.perfil.AcessibilidadeScreen
import com.example.ampara.ui.screens.perfil.ConfiguracoesAcessibilidade
import com.example.ampara.ui.screens.perfil.ExcluirContaScreen
import com.example.ampara.ui.screens.perfil.TamanhoFonteOpcao
import com.example.ampara.ui.screens.profile.ConfiguracoesVoz
import com.example.ampara.ui.screens.profile.ConfiguracoesVozScreen
import com.example.ampara.ui.screens.profile.DadosPessoaisScreen
import com.example.ampara.ui.screens.profile.ProfileScreen
import com.example.ampara.viewmodel.CheckinLembreteViewModel
import com.example.ampara.viewmodel.ConfiguracaoViewModel
import com.example.ampara.viewmodel.ConsentimentoViewModel
import com.example.ampara.viewmodel.ConversaAraViewModel
import com.example.ampara.viewmodel.LembreteViewModel
import com.example.ampara.viewmodel.UsuarioViewModel
import com.example.ampara.viewmodel.IdentidadeOnlineViewModel
import com.example.ampara.ui.components.DialogoIdentidadeOnline
import com.example.ampara.viewmodel.PlannerViewModel
import com.example.ampara.viewmodel.EstadoPlanner
import com.example.ampara.model.Ocorrencias
import com.example.ampara.model.DadosLembrete
import com.example.ampara.ui.screens.core.planner.itemAgenda
import com.example.ampara.ui.screens.core.planner.itemHistorico
import com.example.ampara.ui.screens.core.planner.textoData
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.runtime.key
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import java.util.UUID
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.ampara.ui.theme.FontScale
import com.example.ampara.ui.theme.AcessibilidadeFeedbackUtils
import com.example.ampara.ui.theme.TipoFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.example.ampara.model.enums.PerfilAcessibilidade as PerfilLocal
import com.example.ampara.ui.components.DialogoLeituraOcorrencia

object AmparaRotas {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val CADASTRO = "cadastro"
    const val RECUPERAR_SENHA = "recuperar_senha"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val HOME_APOIO = "home_apoio"
    const val AGENDA = "agenda"
    const val CRIAR_LEMBRETE = "criar_lembrete"
    const val HISTORICO = "historico"
    const val CHAT_ARA = "chat_ara"
    const val REDE_APOIO = "rede_apoio"
    const val CONVIDAR_REDE = "convidar_rede"
    const val PAREAMENTO_REDE = "pareamento_rede"
    const val PERFIL = "perfil"
    const val DADOS_PESSOAIS = "dados_pessoais"
    const val ACESSIBILIDADE_PERFIL = "acessibilidade_perfil"
    const val CONFIGURACOES_VOZ = "configuracoes_voz"
    const val EXCLUIR_CONTA = "excluir_conta"
    const val TERMOS_PRIVACIDADE = "termos_privacidade"
}

internal fun rotaPrincipal(cuidador: Boolean, destino: MainDestination): String = when (destino) {
    MainDestination.HOME -> if (cuidador) AmparaRotas.HOME_APOIO else AmparaRotas.HOME
    MainDestination.PLANNER -> if (cuidador) AmparaRotas.REDE_APOIO else AmparaRotas.AGENDA
    MainDestination.ARA -> if (cuidador) AmparaRotas.REDE_APOIO else AmparaRotas.CHAT_ARA
    MainDestination.SETTINGS -> AmparaRotas.PERFIL
    MainDestination.HISTORY -> if (cuidador) AmparaRotas.REDE_APOIO else AmparaRotas.HISTORICO
}

/** Trocas de abas descartam subtelas, mantendo somente a Home da sessão. */
internal fun NavHostController.navegarParaDestinoPrincipal(rota: String) {
    val home = listOf(AmparaRotas.HOME, AmparaRotas.HOME_APOIO).firstOrNull {
        runCatching { getBackStackEntry(it) }.isSuccess
    }
    navigate(rota) {
        if (home != null) popUpTo(home) { inclusive = rota == home }
        else popUpTo(graph.id) { inclusive = false }
        launchSingleTop = true
        restoreState = false
    }
}

/** Autenticação/onboarding encerram o fluxo público, sem formulários no Voltar. */
internal fun NavHostController.iniciarFluxoDaSessao(rota: String) {
    navigate(rota) {
        popUpTo(graph.id) { inclusive = false }
        launchSingleTop = true
        restoreState = false
    }
}

internal fun NavHostController.voltarAoLogin() {
    if (!popBackStack(AmparaRotas.LOGIN, inclusive = false)) {
        navigate(AmparaRotas.LOGIN) { launchSingleTop = true }
    }
}

@Composable
fun AmparaNavHost(
    sessaoManager: SessaoManager,
    identidadeOnlineViewModel: IdentidadeOnlineViewModel,
    alarmesLocais: AlarmesLocais? = null,
    ocorrenciaNotificacao: Ocorrencia? = null,
    onNotificacaoConsumida: () -> Unit = {},
    navController: NavHostController = rememberNavController(),
    startDestination: String = AmparaRotas.SPLASH,
    onPreviewFonte: (FontScale?) -> Unit = {},
    onFonteSalva: () -> Unit = {},
    onPreviewContraste: (Boolean?) -> Unit = {},
    onPreviewModoEscuro: (Boolean?) -> Unit = {}
) {
    val usuarioIdSessao by sessaoManager.usuarioIdState.collectAsState()
    val usuarioAtualId = usuarioIdSessao.orEmpty()
    val contaNavegacao: UsuarioViewModel = hiltViewModel(key = "conta_navegacao")
    val contaBruta by contaNavegacao.usuarioState.collectAsState()
    val operacaoConta by contaNavegacao.operacaoState.collectAsState()
    val conta = contaBruta?.takeIf { it.id == usuarioAtualId && it.excluidoEm == null }
    val cuidador = conta?.cuidadorLocal == true
    LaunchedEffect(usuarioAtualId) {
        contaNavegacao.limparUsuarioEmMemoria()
        if (usuarioAtualId.isNotBlank()) contaNavegacao.carregarUsuario(usuarioAtualId)
    }
    // Uma rota privada nunca compõe dados antes de confirmar a conta no Room.
    fun NavGraphBuilder.destinoLocal(
        rota: String, apenasAssistido: Boolean = false, apenasCuidador: Boolean = false,
        conteudo: @Composable (NavBackStackEntry) -> Unit
    ) {
        composable(rota) { entrada ->
            if (conta == null) {
                Column {
                    if (operacaoConta is OperacaoStatus.Carregando) CircularProgressIndicator()
                    Text((operacaoConta as? OperacaoStatus.Erro)?.mensagem ?: "Aguardando confirmação da sua conta local.")
                    TextButton(onClick = { if (usuarioAtualId.isNotBlank()) contaNavegacao.carregarUsuario(usuarioAtualId) }) { Text("Tentar novamente") }
                    TextButton(onClick = {
                        sessaoManager.encerarSessao()
                        navController.navigate(AmparaRotas.ONBOARDING) { popUpTo(0) { inclusive = true } }
                    }) { Text("Entrar novamente") }
                }
            } else if ((apenasAssistido && cuidador) || (apenasCuidador && !cuidador)) {
                LaunchedEffect(conta.id, rota) {
                    navController.navegarParaDestinoPrincipal(if (cuidador) AmparaRotas.HOME_APOIO else AmparaRotas.HOME)
                }
                Text("Redirecionando para o seu perfil.")
            } else conteudo(entrada)
        }
    }
    var plannerDia by rememberSaveable(usuarioAtualId) { mutableStateOf(LocalDate.now().toString()) }
    val planner: PlannerViewModel = hiltViewModel()
    val plannerEstadoBruto by planner.estado.collectAsState()
    val plannerEstado = plannerEstadoBruto.takeIf { it.usuario == usuarioAtualId } ?: EstadoPlanner()
    val plannerAgora by planner.agora.collectAsState()
    val plannerOcupado by planner.ocupado.collectAsState()
    val plannerMensagem by planner.mensagem.collectAsState()
    val viewFeedback = LocalView.current
    val scopeFeedback = rememberCoroutineScope()
    val avisosFeedback = remember(usuarioAtualId) { SnackbarHostState() }
    var leitura by remember(usuarioAtualId) { mutableStateOf<Ocorrencia?>(null) }
    fun informarResultado(id: String, ok: Boolean, mensagem: String, evento: String = UUID.randomUUID().toString(),
                          perfil: PerfilLocal = PerfilLocal.deStringBanco(conta?.perfilAcessibilidade)) {
        if (sessaoManager.usuarioIdAtual != id || conta?.id != id) return
        val retorno = AcessibilidadeFeedbackUtils.executar(viewFeedback, id,
            perfil, if (ok) TipoFeedback.SUCESSO else TipoFeedback.ERRO, evento)
        if (retorno.aceito) scopeFeedback.launch {
            avisosFeedback.currentSnackbarData?.dismiss()
            avisosFeedback.showSnackbar((if (ok) "Concluído: " else "Atenção: ") + mensagem)
        }
    }
    LaunchedEffect(planner, usuarioAtualId, conta) {
        planner.retornos.collect { retorno ->
            informarResultado(retorno.usuario, retorno.sucesso, retorno.mensagem, retorno.evento)
        }
    }
    val entradaAtual by navController.currentBackStackEntryAsState()
    var avisoAberto by remember(usuarioAtualId) { mutableStateOf<Ocorrencia?>(null) }
    LaunchedEffect(ocorrenciaNotificacao, usuarioAtualId, entradaAtual) {
        val o = ocorrenciaNotificacao ?: return@LaunchedEffect
        if (o.usuarioId != usuarioAtualId) { onNotificacaoConsumida(); return@LaunchedEffect }
        if (entradaAtual?.destination?.route == null || entradaAtual?.destination?.route == AmparaRotas.SPLASH) return@LaunchedEffect
        plannerDia = o.prevista!!.toLocalDate().toString()
        avisoAberto = o
        navController.navegarParaDestinoPrincipal(AmparaRotas.AGENDA)
        onNotificacaoConsumida()
    }
    fun navegarPrincipal(destino: MainDestination) {
        val rota = rotaPrincipal(cuidador, destino)
        if (conta != null && entradaAtual?.destination?.route != rota) {
            AcessibilidadeFeedbackUtils.executar(viewFeedback, usuarioAtualId,
                PerfilLocal.deStringBanco(conta.perfilAcessibilidade), TipoFeedback.NAVEGACAO, UUID.randomUUID().toString())
        }
        navController.navegarParaDestinoPrincipal(rota)
    }
    var personalizacaoInicial by rememberSaveable { mutableStateOf(false) }


    Box(Modifier.fillMaxSize()) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AmparaRotas.SPLASH) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()

            SplashScreen(
                navController = navController,
                onSplashFinished = {
                    val idSalvo = sessaoManager.usuarioIdAtual
                    if (!idSalvo.isNullOrBlank()) {
                        MainScope().launch {
                            val usuarioValido = usuarioViewModel.buscarUsuarioAtivo(idSalvo)
                            if (sessaoManager.usuarioIdAtual != idSalvo) return@launch
                            if (usuarioValido != null && usuarioValido.onBoardingConcluido) {
                                sessaoManager.modoApoiadorAtivo = usuarioValido.cuidadorLocal
                                if (usuarioValido.cuidadorLocal) {
                                    navController.navigate(AmparaRotas.HOME_APOIO) {
                                        popUpTo(AmparaRotas.SPLASH) { inclusive = true }
                                    }
                                } else {
                                    navController.navigate(AmparaRotas.HOME) {
                                        popUpTo(AmparaRotas.SPLASH) { inclusive = true }
                                    }
                                }
                            } else {
                                // Um cadastro incompleto continua com o mesmo UUID local.
                                // Somente ausência/inatividade invalida a sessão persistida.
                                if (usuarioValido == null) sessaoManager.encerarSessao()
                                navController.navigate(AmparaRotas.ONBOARDING) {
                                    popUpTo(AmparaRotas.SPLASH) { inclusive = true }
                                }
                            }
                        }
                    } else {
                        navController.navigate(AmparaRotas.ONBOARDING) {
                            popUpTo(AmparaRotas.SPLASH) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(AmparaRotas.LOGIN) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()

            LoginScreen(
                onRegisterAccount = { navController.navigate(AmparaRotas.CADASTRO) },
                onForgotPassword = { navController.navigate(AmparaRotas.RECUPERAR_SENHA) },
                onLoginSuccess = {
                    if (usuarioViewModel.usuarioState.value?.onBoardingConcluido != true) {
                        navController.iniciarFluxoDaSessao(AmparaRotas.ONBOARDING)
                    } else if (sessaoManager.modoApoiadorAtivo) {
                        navController.iniciarFluxoDaSessao(AmparaRotas.HOME_APOIO)
                    } else {
                        navController.iniciarFluxoDaSessao(AmparaRotas.HOME)
                    }
                },
                onLoginGoogle = {
                    navController.iniciarFluxoDaSessao(AmparaRotas.HOME)
                },
                onAutenticar = { email, senha, callback ->
                    val sessaoEsperada = sessaoManager.usuarioIdAtual
                    usuarioViewModel.autenticarLocal(email, senha) { sucesso, erro, usuario ->
                        if (sessaoManager.usuarioIdAtual != sessaoEsperada) {
                            callback(false, "A sessão mudou. Tente novamente.")
                        } else if (sucesso && usuario != null) {
                            sessaoManager.usuarioIdAtual = usuario.id
                            sessaoManager.modoApoiadorAtivo = usuario.cuidadorLocal
                            callback(true, null)
                        } else {
                            callback(false, erro)
                        }
                    }
                }
            )
        }

        composable(AmparaRotas.CADASTRO) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val consentimentoViewModel: ConsentimentoViewModel = hiltViewModel()
            val cadastroUsuarioId by rememberSaveable { mutableStateOf(UUID.randomUUID().toString()) }
            val cadastroCriadoEm by rememberSaveable { mutableStateOf(Instant.now().toString()) }
            var cadastroEmAndamento by remember { mutableStateOf(false) }
            androidx.activity.compose.BackHandler(enabled = cadastroEmAndamento) {}
            var mostrarPersonalizacao by rememberSaveable { mutableStateOf(false) }

            RegisterScreen(
                salvando = cadastroEmAndamento,
                onBack = { if (!cadastroEmAndamento) navController.popBackStack() },
                onNavigateToLogin = { if (!cadastroEmAndamento) navController.voltarAoLogin() },
                onCriarConta = cadastro@{ nome, sobrenome, email, senha, onErro ->
                    if (cadastroEmAndamento) return@cadastro
                    cadastroEmAndamento = true
                    val sessaoEsperada = sessaoManager.usuarioIdAtual
                    val novoId = cadastroUsuarioId
                    val agora = cadastroCriadoEm
                    val usuario = UsuarioEntity(
                        id = novoId,
                        nome = nome,
                        sobrenome = sobrenome,
                        telefone = null,
                        email = email,
                        senha = senha,
                        dataNascimento = null,
                        perfilAcessibilidade = PerfilAcessibilidade.PADRAO.perfil,
                        tamanhoFonte = "MEDIO",
                        altoContraste = false,
                        biometriaHabilitada = false,
                        modoAssistidoAtivo = true,
                        papelLocal = "ASSISTIDO",
                        onBoardingConcluido = true,
                        criadoEm = agora,
                        atualizadoEm = agora,
                        excluidoEm = null
                    )

                    usuarioViewModel.salvarUsuario(usuario) { sucessoUsuario, erroUsuario ->
                        if (sucessoUsuario) {
                            val consentimento = ConsentimentoEntity(
                                id = UUID.randomUUID().toString(),
                                usuarioId = novoId,
                                tipo = "TERMOS_E_PRIVACIDADE",
                                versaoTermo = "1.0",
                                aceito = true,
                                aceitoEm = agora,
                                revogadoEm = null,
                                criadoEm = agora
                            )
                            consentimentoViewModel.salvarConsentimento(consentimento) { sucessoConsentimento, erroConsentimento ->
                                cadastroEmAndamento = false
                                if (sessaoManager.usuarioIdAtual != sessaoEsperada) {
                                    onErro("A sessão mudou durante o cadastro. Volte e tente novamente.")
                                } else if (sucessoConsentimento) {
                                    sessaoManager.usuarioIdAtual = usuario.id
                                    sessaoManager.modoApoiadorAtivo = false
                                    mostrarPersonalizacao = true
                                } else {
                                    onErro(erroConsentimento ?: "Falha ao gravar consentimento no banco.")
                                }
                            }
                        } else {
                            cadastroEmAndamento = false
                            onErro(erroUsuario ?: "Falha ao gravar conta no banco.")
                        }
                    }
                }
            )

            if (mostrarPersonalizacao) {
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("Personalize sua experiência") },
                    text = {
                        Text(
                            "Deseja ajustar o tamanho da fonte, o contraste e a acessibilidade agora? " +
                                    "Você também pode fazer isso mais tarde nas Configurações."
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            mostrarPersonalizacao = false
                            personalizacaoInicial = true
                            // Coloca a Home atrás da tela de acessibilidade para o botão Voltar funcionar.
                            navController.iniciarFluxoDaSessao(AmparaRotas.HOME)
                            navController.navigate(AmparaRotas.ACESSIBILIDADE_PERFIL)
                        }) {
                            Text("Personalizar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            mostrarPersonalizacao = false
                            personalizacaoInicial = false
                            navController.iniciarFluxoDaSessao(AmparaRotas.HOME)
                        }) {
                            Text("Agora não")
                        }
                    }
                )
            }
        }

        composable(AmparaRotas.RECUPERAR_SENHA) {
            RecoverPasswordScreen(
                onNavigateToLogin = { navController.voltarAoLogin() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(AmparaRotas.ONBOARDING) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val novoUsuarioId by rememberSaveable { mutableStateOf(UUID.randomUUID().toString()) }
            val criadoEm by rememberSaveable { mutableStateOf(Instant.now().toString()) }
            var onboardingEmAndamento by remember { mutableStateOf(false) }
            androidx.activity.compose.BackHandler(enabled = onboardingEmAndamento) {}
            var identidadeLocalConfirmada by remember { mutableStateOf<String?>(null) }
            var destinoApoiador by remember { mutableStateOf(false) }
            val estadoOnline by identidadeOnlineViewModel.estado.collectAsState()

            fun continuarLocal() {
                identidadeLocalConfirmada = null
                navController.iniciarFluxoDaSessao(
                    if (destinoApoiador) AmparaRotas.HOME_APOIO else AmparaRotas.HOME)
            }

            fun concluir(dados: OnboardingDados, apoiador: Boolean, onErro: (String) -> Unit) {
                if (onboardingEmAndamento) return
                onboardingEmAndamento = true
                val sessaoEsperada = sessaoManager.usuarioIdAtual
                val agora = Instant.now().toString()
                val novoUsuario = UsuarioEntity(
                    id = novoUsuarioId,
                    nome = dados.nome.ifBlank { if (apoiador) "Apoiador" else "Usuário Ampara" },
                    sobrenome = "",
                    telefone = dados.telefone.ifBlank { null },
                    email = dados.email?.ifBlank { null },
                    senha = null,
                    dataNascimento = null,
                    perfilAcessibilidade = dados.perfil.perfil,
                    tamanhoFonte = dados.tamanhoFonte,
                    altoContraste = dados.altoContraste,
                    biometriaHabilitada = false,
                    papelLocal = if (apoiador) "CUIDADOR" else "ASSISTIDO",
                    modoAssistidoAtivo = !apoiador,
                    onBoardingConcluido = true,
                    criadoEm = criadoEm,
                    atualizadoEm = criadoEm,
                    excluidoEm = null
                )
                usuarioViewModel.concluirOnboarding(
                    idEsperado = sessaoEsperada,
                    novoUsuario = novoUsuario,
                    aplicarAlteracoes = { existente ->
                        existente.copy(
                            nome = dados.nome.ifBlank { existente.nome },
                            sobrenome = existente.sobrenome,
                            papelLocal = existente.papelLocal ?: if (apoiador) "CUIDADOR" else "ASSISTIDO",
                            modoAssistidoAtivo = !apoiador,
                            telefone = dados.telefone.ifBlank { existente.telefone },
                            email = existente.email,
                            perfilAcessibilidade = if(apoiador) existente.perfilAcessibilidade else dados.perfil.perfil,
                            tamanhoFonte = if(apoiador) existente.tamanhoFonte else dados.tamanhoFonte,
                            altoContraste = if(apoiador) existente.altoContraste else dados.altoContraste,
                            onBoardingConcluido = true,
                            atualizadoEm = agora
                        )
                    }
                ) { sucesso, erro ->
                    onboardingEmAndamento = false
                    if (sessaoManager.usuarioIdAtual != sessaoEsperada) {
                        onErro("A sessão mudou durante o onboarding. Volte e tente novamente.")
                    } else if (sucesso) {
                        sessaoManager.usuarioIdAtual = sessaoEsperada ?: novoUsuarioId
                        sessaoManager.modoApoiadorAtivo = apoiador
                        val idLocal = sessaoEsperada ?: novoUsuarioId
                        // Cadastro anterior pode conservar o mesmo ID: recarregar as preferências
                        // confirmadas, sem depender de uma emissão diferente de sessão.
                        contaNavegacao.carregarUsuario(idLocal)
                        onFonteSalva()
                        destinoApoiador = apoiador
                        if (dados.criarIdentidadeOnline) {
                            identidadeLocalConfirmada = idLocal
                            identidadeOnlineViewModel.conectar(idLocal, autorizado = true,
                                papel = if (apoiador) "cuidador" else "assistido")
                        } else {
                            identidadeOnlineViewModel.registrarSomenteLocal(idLocal)
                            continuarLocal()
                        }
                    } else {
                        onErro(erro ?: "Falha ao concluir onboarding no banco.")
                    }
                }
            }

            OnboardingScreen(
                salvando = onboardingEmAndamento,
                onNavigateToLogin = { if (!onboardingEmAndamento) navController.voltarAoLogin() },
                onConcluirUsuarioPrincipal = { dados, onErro -> concluir(dados, false, onErro) },
                onConcluirApoiador = { dados, onErro -> concluir(dados, true, onErro) }
            )
            identidadeLocalConfirmada?.let { id ->
                DialogoIdentidadeOnline(
                    estado = estadoOnline,
                    exigirAutorizacao = false,
                    onTentar = { identidadeOnlineViewModel.conectar(id, autorizado = true,
                        papel = if (destinoApoiador) "cuidador" else "assistido") },
                    onContinuar = { continuarLocal() }
                )
            }
        }

        destinoLocal(AmparaRotas.HOME, apenasAssistido = true) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuarioBruto by usuarioViewModel.usuarioState.collectAsState()
            val usuario = usuarioBruto?.takeIf { it.id == usuarioAtualId && it.excluidoEm == null }
            LaunchedEffect(usuarioAtualId) { if (usuarioAtualId.isNotBlank()) usuarioViewModel.carregarUsuario(usuarioAtualId) }
            val ocorrencias = Ocorrencias.listar(plannerEstado.lembretes, plannerEstado.checkins, plannerAgora.toLocalDate())
                .filter { it.prevista?.toLocalDate() == plannerAgora.toLocalDate() &&
                    plannerEstado.lembretes.any { l -> l.id == it.lembreteId && l.ativo } &&
                    it.estado(plannerAgora) in setOf("PENDENTE", "ATRASADO") }
            val ultima = Ocorrencias.listar(plannerEstado.lembretes, plannerEstado.checkins, plannerAgora.toLocalDate())
                .filter { it.registrada && it.status in setOf("CONCLUIDO", "PERDIDO", "ATRASADO") }
                .filter { Ocorrencias.dataHora(it.confirmadaEm) != null || it.prevista != null }
                .maxByOrNull { Ocorrencias.dataHora(it.confirmadaEm) ?: it.prevista ?: java.time.LocalDateTime.MIN }
            var confirmarId by remember(usuarioAtualId) { mutableStateOf<String?>(null) }
            HomeScreen(
                ultimaAtividade = ultima?.let { "${it.nome ?: "Lembrete"} · ${when (it.estado(plannerAgora)) { "CONCLUIDO" -> "Realizada"; "PERDIDO" -> "Perdida"; else -> "Atrasada" }} · ${it.prevista?.let(::textoData) ?: it.previstaOriginal}" },
                userName = usuario?.takeIf { it.id == usuarioAtualId }?.nome ?: "Usuário",
                pendingReminders = ocorrencias.map { o -> ReminderSummary(o.id, o.nome ?: "Nome não registrado",
                    o.prevista?.let(::textoData) ?: o.previstaOriginal,
                    if (o.tipo == "MEDICAMENTO") TipoLembrete.MEDICAMENTO else TipoLembrete.COMPROMISSO) },
                onOpenAgenda = { navController.navegarParaDestinoPrincipal(AmparaRotas.AGENDA) },
                onOpenHistory = { navController.navigate(AmparaRotas.HISTORICO) },
                onOpenProfile = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onConfirmReminder = { confirmarId = it.id }, onNavigate = ::navegarPrincipal)
            ocorrencias.firstOrNull { it.id == confirmarId }?.let { o ->
                AlertDialog(onDismissRequest = { if (!plannerOcupado) confirmarId = null },
                    title = { Text("Confirmar ocorrência") },
                    text = { Column {
                        Text("${o.nome}\n${o.prevista?.let(::textoData)}\n${plannerMensagem.orEmpty()}")
                        Text("Confirmar registra só esta ocorrência, sem concluir as próximas.")
                        if (PerfilLocal.deStringBanco(conta?.perfilAcessibilidade) == PerfilLocal.VISUAL)
                            TextButton(onClick = { leitura = o }) { Text("Ampliar leitura") }
                    } },
                    confirmButton = { TextButton(enabled = !plannerOcupado, onClick = { planner.confirmar(usuarioAtualId, o) }) { Text("Confirmar") } },
                    dismissButton = { TextButton(onClick = { confirmarId = null }) { Text("Fechar") } })
            }
        }

        destinoLocal(AmparaRotas.HOME_APOIO, apenasCuidador = true) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuarioBruto by usuarioViewModel.usuarioState.collectAsState()
            val usuario = usuarioBruto?.takeIf { it.id == usuarioAtualId && it.excluidoEm == null }

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                }
            }

            HomeScreenApoio(
                nomeApoiador = usuario?.nome ?: "Apoiador",
                onVerHistorico = { navController.navigate(AmparaRotas.REDE_APOIO) },
                onAdicionarApoio = { navController.navigate(AmparaRotas.REDE_APOIO) },
                onAbrirConfiguracoes = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onNavigate = ::navegarPrincipal
            )
        }

        destinoLocal(AmparaRotas.AGENDA, apenasAssistido = true) {
            androidx.compose.runtime.DisposableEffect(usuarioAtualId) { onDispose { planner.limparMensagem(); avisosFeedback.currentSnackbarData?.dismiss() } }
            val dia = LocalDate.parse(plannerDia)
            var excluirId by remember(usuarioAtualId) { mutableStateOf<String?>(null) }
            val ocorrencias = Ocorrencias.listar(plannerEstado.lembretes, plannerEstado.checkins, maxOf(dia, plannerAgora.toLocalDate()))
                .filter { it.prevista?.toLocalDate() == dia && plannerEstado.lembretes.any { l -> l.id == it.lembreteId && l.ativo } }
            val itens = ocorrencias.map { itemAgenda(it, plannerAgora) } + plannerEstado.lembretes
                .filter { it.ativo && (Ocorrencias.inicio(it) == null || (it.recorrente && it.diasSemana != null)) }
                .map { AgendaItem(it.id, it.nome, "Programação legada incompleta — editar", TipoLembrete.COMPROMISSO,
                    StatusLembrete.PENDENTE, it.dosagem, it.id, null) }
            avisoAberto?.let { pedido ->
                val o = ocorrencias.firstOrNull { it.id == pedido.id && it.usuarioId == usuarioAtualId }
                if (o != null) AlertDialog(onDismissRequest = { avisoAberto = null },
                    title = { Text(o.nome ?: "Lembrete") },
                    text = { Text("Programado: ${o.previstaOriginal}. A notificação não confirma a ocorrência.") },
                    confirmButton = { TextButton(enabled = !plannerOcupado && o.status in setOf("PENDENTE", "ATRASADO"),
                        onClick = { planner.confirmar(usuarioAtualId, o); avisoAberto = null }) { Text("Confirmar ocorrência") } },
                    dismissButton = { TextButton(onClick = { avisoAberto = null }) { Text("Fechar") } })
            }
            PlannerScreen(
                orientacao = if (PerfilLocal.deStringBanco(conta?.perfilAcessibilidade) == PerfilLocal.ELDER) "Toque no nome para editar. Confirmar registra só esta ocorrência." else null,
                onAmpliar = if (PerfilLocal.deStringBanco(conta?.perfilAcessibilidade) == PerfilLocal.VISUAL) ({ item -> leitura = ocorrencias.firstOrNull { it.id == item.id } }) else null,
                permissoes = { alarmesLocais?.let { PermissoesAlarmes(it, mostrarCanal = false) } }, items = itens, dateText = dia.format(DateTimeFormatter.ofPattern("dd/MM/uuuu")),
                onAnterior = { plannerDia = dia.minusDays(1).toString() }, onProximo = { plannerDia = dia.plusDays(1).toString() },
                onHistorico = { navController.navigate(AmparaRotas.HISTORICO) },
                mensagem = plannerEstado.erro ?: plannerMensagem, ocupado = plannerOcupado,
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onCriarLembrete = { planner.limparMensagem(); navController.navigate(AmparaRotas.CRIAR_LEMBRETE) },
                onAbrirLembrete = { item -> planner.limparMensagem(); navController.navigate("editar_lembrete/${item.lembreteId}") },
                onConfirmarLembrete = { item -> ocorrencias.firstOrNull { it.id == item.id }?.let { planner.confirmar(usuarioAtualId, it) } },
                onExcluirLembrete = { excluirId = it.lembreteId }, onNavigate = ::navegarPrincipal)
            excluirId?.let { id ->
                AlertDialog(onDismissRequest = { excluirId = null }, title = { Text("Excluir lembrete?") },
                    text = { Text("A programação será desativada. As ocorrências anteriores e confirmações serão preservadas.") },
                    confirmButton = { TextButton(enabled = !plannerOcupado, onClick = { planner.excluir(usuarioAtualId, id); excluirId = null }) { Text("Excluir") } },
                    dismissButton = { TextButton(onClick = { excluirId = null }) { Text("Cancelar") } })
            }
        }

        destinoLocal(AmparaRotas.CRIAR_LEMBRETE, apenasAssistido = true) {
            val id by rememberSaveable { mutableStateOf(UUID.randomUUID().toString()) }
            key(usuarioAtualId, id) {
                CreateReminderScreen(onBack = { if (!plannerOcupado) navController.popBackStack() },
                    salvando = plannerOcupado, erro = plannerMensagem,
                    onSaveLembrete = { dados -> planner.salvar(usuarioAtualId, id, dados, false) { ok -> if (ok) { plannerDia = dados.programacao().toLocalDate().toString(); navController.popBackStack() } } })
            }
        }

        destinoLocal("editar_lembrete/{id}", apenasAssistido = true) { entrada ->
            val id = entrada.arguments?.getString("id")
            val lembrete = plannerEstado.lembretes.firstOrNull { it.id == id && it.ativo }
            if (lembrete == null) {
                Column { Text(plannerEstado.erro ?: "Lembrete indisponível nesta conta ou carregando.")
                    TextButton(onClick = { navController.popBackStack() }) { Text("Voltar") } }
            } else key(usuarioAtualId, lembrete.id) {
                val inicio = Ocorrencias.inicio(lembrete)
                CreateReminderScreen(onBack = { if (!plannerOcupado) navController.popBackStack() },
                    inicial = DadosLembrete(lembrete.nome, lembrete.tipo, lembrete.dosagem, lembrete.observacoes,
                        inicio?.format(DateTimeFormatter.ofPattern("dd/MM/uuuu")) ?: "", lembrete.horario.orEmpty(), lembrete.recorrente),
                    salvando = plannerOcupado, erro = plannerMensagem,
                    onSaveLembrete = { dados -> planner.salvar(usuarioAtualId, lembrete.id, dados, true) { ok -> if (ok) {
                        var dia = dados.programacao().toLocalDate()
                        if (dados.diario) {
                            dia = maxOf(dia, LocalDate.now())
                            if (dia.atTime(dados.programacao().toLocalTime()).isBefore(java.time.LocalDateTime.now())) dia = dia.plusDays(1)
                        }
                        plannerDia = dia.toString(); navController.popBackStack()
                    } } })
            }
        }

        destinoLocal(AmparaRotas.HISTORICO, apenasAssistido = true) {
            val ocorrencias = Ocorrencias.listar(plannerEstado.lembretes, plannerEstado.checkins, plannerAgora.toLocalDate())
                .filter { it.registrada || it.prevista?.let { data -> data <= plannerAgora } == true }
                .sortedWith(compareByDescending<com.example.ampara.model.Ocorrencia> { it.prevista }.thenBy { it.id })
            Column {
                plannerEstado.erro?.let { Text(it) }
                HistoryScreen(items = ocorrencias.map { itemHistorico(it, plannerAgora) },
                    onBack = { navController.popBackStack() },
                    onPerfil = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) }, onNavigate = ::navegarPrincipal)
            }
        }

        destinoLocal(AmparaRotas.CHAT_ARA, apenasAssistido = true) {
            val conversaAraViewModel: ConversaAraViewModel = hiltViewModel()
            val historico by conversaAraViewModel.historicoState.collectAsState()

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    conversaAraViewModel.carregarHistoricoConversa(usuarioAtualId)
                }
            }

            ConversaAraScreen(
                onBack = { navController.popBackStack() },
                historicoLocal = historico,
                onEnviarMensagem = { mensagemTexto ->
                    val agora = Instant.now().toString()
                    val conversa = ConversaAraEntity(
                        id = UUID.randomUUID().toString(),
                        usuarioId = usuarioAtualId,
                        mensagemUsuario = mensagemTexto,
                        respostaAra = "Compreendido! Estou acompanhando sua rotina.",
                        criadoEm = agora
                    )
                    conversaAraViewModel.enviarMensagem(conversa)
                }
            )
        }

        for (rota in listOf(AmparaRotas.REDE_APOIO, AmparaRotas.CONVIDAR_REDE, AmparaRotas.PAREAMENTO_REDE)) {
            destinoLocal(rota) {
                key(usuarioAtualId) {
                    SupportNetworkScreen(
                        isApoiador = cuidador,
                        onBack = { if (!navController.popBackStack()) navegarPrincipal(MainDestination.HOME) },
                        onProfile = { navegarPrincipal(MainDestination.SETTINGS) },
                        onNavigate = ::navegarPrincipal)
                }
            }
        }

        destinoLocal(AmparaRotas.PERFIL) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuarioBruto by usuarioViewModel.usuarioState.collectAsState()
            val usuario = usuarioBruto?.takeIf { it.id == usuarioAtualId && it.excluidoEm == null }
            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                }
            }

            ProfileScreen(
                avisos = { alarmesLocais?.let { PermissoesAlarmes(it) } },
                name = usuario?.nome ?: "Usuário Ampara",
                email = usuario?.email ?: "Sem e-mail cadastrado",
                isApoiador = cuidador,
                onBack = {
                    val popped = navController.popBackStack()
                    if (!popped) {
                        if (sessaoManager.modoApoiadorAtivo) {
                            navController.navegarParaDestinoPrincipal(AmparaRotas.HOME_APOIO)
                        } else {
                            navController.navegarParaDestinoPrincipal(AmparaRotas.HOME)
                        }
                    }
                },
                onPersonalData = { navController.navigate(AmparaRotas.DADOS_PESSOAIS) },
                onAccessibility = { navController.navigate(AmparaRotas.ACESSIBILIDADE_PERFIL) },
                onVoiceSettings = { navController.navigate(AmparaRotas.CONFIGURACOES_VOZ) },
                onSupportNetwork = { navController.navigate(AmparaRotas.REDE_APOIO) },
                onTerms = { navController.navigate(AmparaRotas.TERMOS_PRIVACIDADE) },
                onSignOut = {
                    sessaoManager.encerarSessao()
                    navController.navigate(AmparaRotas.ONBOARDING) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigate = ::navegarPrincipal
            )
        }

        destinoLocal(AmparaRotas.DADOS_PESSOAIS) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuarioBruto by usuarioViewModel.usuarioState.collectAsState()
            val usuario = usuarioBruto?.takeIf { it.id == usuarioAtualId && it.excluidoEm == null }
            val operacao by usuarioViewModel.operacaoState.collectAsState()
            val gravacaoDados by usuarioViewModel.dadosPessoaisGravacao.collectAsState()

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                }
            }

            if (usuario?.id != usuarioAtualId || usuario == null || usuario?.excluidoEm != null) {
                Column {
                    Text((operacao as? OperacaoStatus.Erro)?.mensagem
                        ?: "Aguardando dados do usuário. Se não carregarem, volte e tente novamente.")
                    if (operacao is OperacaoStatus.Carregando) CircularProgressIndicator()
                    TextButton(onClick = { navController.popBackStack() }) { Text("Voltar") }
                }
            } else androidx.compose.runtime.key(usuarioAtualId) {
                DadosPessoaisScreen(
                    usuario = checkNotNull(usuario),
                    operacaoGravacao = gravacaoDados.takeIf { it.usuarioId == usuarioAtualId }?.operacao ?: OperacaoStatus.Idle,
                    onBack = { navController.popBackStack() },
                    onSalvar = { nome, sobrenome, telefone, resultado ->
                        usuarioViewModel.salvarDadosPessoais(
                            usuarioAtualId, nome, sobrenome, telefone,
                            { sessaoManager.usuarioIdAtual }, { sucesso, erro ->
                                informarResultado(usuarioAtualId, sucesso, if (sucesso) "Dados pessoais salvos e conferidos." else erro ?: "Não foi possível salvar.")
                                resultado(sucesso, erro)
                            }
                        )
                    }
                )
            }
        }

        destinoLocal(AmparaRotas.ACESSIBILIDADE_PERFIL) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuarioBruto by usuarioViewModel.usuarioState.collectAsState()
            val usuario = usuarioBruto?.takeIf { it.id == usuarioAtualId && it.excluidoEm == null }
            LaunchedEffect(usuario) {
                Log.d(
                    "AMPARA_DEBUG",
                    "usuarioAtualId=$usuarioAtualId | " +
                            "usuarioEncontrado=${usuario != null} | " +
                            "excluido=${usuario?.excluidoEm != null}"
                )
            }
            val operacaoStatus by usuarioViewModel.operacaoState.collectAsState()

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                }
            }

            val perfilEnum = PerfilAcessibilidade.deStringBanco(usuario?.perfilAcessibilidade)

            val configInicial = ConfiguracoesAcessibilidade(
                tamanhoFonte = when (usuario?.tamanhoFonte) {
                    "PEQUENO" -> TamanhoFonteOpcao.PEQUENO
                    "GRANDE" -> TamanhoFonteOpcao.GRANDE
                    "EXTRA_GRANDE" -> TamanhoFonteOpcao.EXTRA_GRANDE
                    else -> TamanhoFonteOpcao.MEDIO
                },
                altoContraste = usuario?.altoContraste ?: false,
                modoEscuro = usuario?.modoEscuro ?: false,
                perfil = perfilEnum
            )

            androidx.compose.runtime.DisposableEffect(usuarioAtualId) {
                onDispose {
                    onPreviewFonte(null)
                    onPreviewContraste(null)
                    onPreviewModoEscuro(null)
                }
            }
            androidx.compose.runtime.key(usuarioAtualId) {
            AcessibilidadeScreen(
                onPreviewFonte = onPreviewFonte,
                onPreviewContraste = onPreviewContraste,
                onPreviewModoEscuro = onPreviewModoEscuro,
                configuracoesIniciais = configInicial,
                usuarioId = usuarioAtualId,
                usuarioCarregado = usuario != null && usuario?.excluidoEm == null,
                operacaoStatus = operacaoStatus,
                onBack = {
                    onPreviewContraste(null)
                    onPreviewFonte(null)
                    onPreviewModoEscuro(null)
                    usuarioViewModel.limparStatus()
                    personalizacaoInicial = false
                    navController.popBackStack()
                },

                onSalvar = { novasConfigs, onConcluido ->
                    usuario?.let { usuarioAtual ->
                        val atualizado = usuarioAtual.copy(
                            tamanhoFonte = novasConfigs.tamanhoFonte.name,
                            altoContraste = novasConfigs.altoContraste,
                            modoEscuro = novasConfigs.modoEscuro,
                            perfilAcessibilidade = novasConfigs.perfil?.perfil
                                ?: usuarioAtual.perfilAcessibilidade
                        )

                        usuarioViewModel.atualizarUsuario(atualizado) { sucesso, _ ->
                            onConcluido(sucesso)
                            if (sucesso && sessaoManager.usuarioIdAtual == usuarioAtualId) {
                                contaNavegacao.carregarUsuario(usuarioAtualId)
                                onFonteSalva()

                                personalizacaoInicial = false
                            }

                        }
                    }
                }

            )
        }
        }

        destinoLocal(AmparaRotas.CONFIGURACOES_VOZ, apenasAssistido = true) {
            val configuracaoViewModel: ConfiguracaoViewModel = hiltViewModel()
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            var usuarioValidado by remember(usuarioAtualId) { mutableStateOf(false) }
            var validacaoConcluida by remember(usuarioAtualId) { mutableStateOf(false) }
            val carregamentoConcluido by configuracaoViewModel.carregamentoConcluido.collectAsState()
            val operacao by configuracaoViewModel.operacaoState.collectAsState()
            val configBruta by configuracaoViewModel.configuracaoState.collectAsState()
            val configSaudacao = configBruta?.takeIf { it.usuarioId == usuarioAtualId }
            val usuarioConfigCarregado by configuracaoViewModel.usuarioCarregado.collectAsState()

            LaunchedEffect(usuarioAtualId) {
                usuarioValidado = usuarioAtualId.isNotBlank() &&
                    usuarioViewModel.buscarUsuarioAtivo(usuarioAtualId) != null
                validacaoConcluida = true
                if (usuarioValidado) {
                    configuracaoViewModel.carregarConfiguracao(usuarioAtualId)
                }
            }

            val vozInicial = ConfiguracoesVoz(
                saudacaoAutomatica = configSaudacao?.saudacaoAtiva ?: true,
                respostasEmVoz = configSaudacao?.respostasEmVoz ?: true,
                volume = configSaudacao?.volumeVoz ?: 80,
                velocidadeFala = configSaudacao?.velocidadeFala?.toFloat() ?: 1f,
                lerMedicamentos = configSaudacao?.lerMedicamentos ?: true,
                lerAlertasEmergencia = configSaudacao?.lerAlertasEmergencia ?: true,
                lerCompromissos = configSaudacao?.lerCompromissos ?: false
            )

            if (!usuarioValidado || !carregamentoConcluido || usuarioConfigCarregado != usuarioAtualId) {
                Column {
                    Text(when {
                        validacaoConcluida && !usuarioValidado -> "Usuário indisponível. Volte e tente novamente."
                        operacao is OperacaoStatus.Erro -> (operacao as OperacaoStatus.Erro).mensagem
                        else -> "Carregando configurações de voz..."
                    })
                    if (!validacaoConcluida || operacao is OperacaoStatus.Carregando) CircularProgressIndicator()
                    TextButton(onClick = { navController.popBackStack() }) { Text("Voltar") }
                }
            } else androidx.compose.runtime.key(usuarioAtualId) { ConfiguracoesVozScreen(
                configuracoesIniciais = vozInicial,
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onSalvar = salvar@{ novasVozConfigs, onResultado ->
                    if (!usuarioValidado || !carregamentoConcluido || usuarioAtualId.isBlank()) {
                        onResultado(false, "Usuário ou configurações ainda não carregados.")
                        return@salvar
                    }
                    val agora = Instant.now().toString()
                    val entity = ConfiguracaoSaudacaoEntity(
                        id = configSaudacao?.id ?: UUID.randomUUID().toString(),
                        usuarioId = usuarioAtualId,
                        saudacaoAtiva = novasVozConfigs.saudacaoAutomatica,
                        respostasEmVoz = novasVozConfigs.respostasEmVoz,
                        formato = "TEXTO_E_AUDIO",
                        timbreVoz = "PADRAO",
                        volumeVoz = novasVozConfigs.volume,
                        velocidadeFala = novasVozConfigs.velocidadeFala.toDouble(),
                        lerMedicamentos = novasVozConfigs.lerMedicamentos,
                        lerCompromissos = novasVozConfigs.lerCompromissos,
                        lerAlertasEmergencia = novasVozConfigs.lerAlertasEmergencia,
                        gatilhoAcelerometroAtivo = false,
                        atualizadoEm = agora
                    )
                    configuracaoViewModel.salvarConfiguracao(entity) { sucesso, erro ->
                        onResultado(sucesso, erro)
                    }
                }
            )
        }
        }

        destinoLocal(AmparaRotas.EXCLUIR_CONTA) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuarioBruto by usuarioViewModel.usuarioState.collectAsState()
            val usuario = usuarioBruto?.takeIf { it.id == usuarioAtualId && it.excluidoEm == null }

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                }
            }

            ExcluirContaScreen(
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onConfirmarExclusao = {
                    usuario?.let { u ->
                        val agora = Instant.now().toString()
                        val excluido = u.copy(excluidoEm = agora)
                        usuarioViewModel.atualizarUsuario(excluido)
                    }
                    sessaoManager.encerarSessao()
                    navController.navigate(AmparaRotas.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onCancelar = { navController.popBackStack() }
            )
        }

        destinoLocal(AmparaRotas.TERMOS_PRIVACIDADE) { entrada ->
            val consentimentoViewModel: ConsentimentoViewModel = hiltViewModel()

            val gravacao by consentimentoViewModel.gravacao.collectAsState()
            val salvandoTermos = gravacao.operacao is OperacaoStatus.Carregando
            val erroTermos = if (gravacao.usuarioId == usuarioAtualId) (gravacao.operacao as? OperacaoStatus.Erro)?.mensagem else null
            val consentimentoId by rememberSaveable(usuarioAtualId) { mutableStateOf(UUID.randomUUID().toString()) }
            LaunchedEffect(consentimentoId, usuarioAtualId) { consentimentoViewModel.recuperarAceite(consentimentoId, usuarioAtualId) }
            LaunchedEffect(gravacao, usuarioAtualId) {
                if (gravacao.id == consentimentoId && gravacao.usuarioId == usuarioAtualId &&
                    sessaoManager.usuarioIdAtual == usuarioAtualId && gravacao.operacao is OperacaoStatus.Sucesso &&
                    navController.currentBackStackEntry?.id == entrada.id) {
                    consentimentoViewModel.consumir(consentimentoId)
                    navController.popBackStack()
                }
            }
            androidx.activity.compose.BackHandler(enabled = salvandoTermos) {}
            PrivacyPolicyScreen(
                salvando = salvandoTermos,
                erro = erroTermos,
                onBack = { if (!salvandoTermos) navController.popBackStack() },
                onProfile = { if (!salvandoTermos) navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onAcceptTerms = aceitar@{
                    if (salvandoTermos) return@aceitar
                    val agora = Instant.now().toString()
                    val consentimento = ConsentimentoEntity(
                        id = consentimentoId,
                        usuarioId = usuarioAtualId,
                        tipo = "TERMOS_E_PRIVACIDADE",
                        versaoTermo = "1.0",
                        aceito = true,
                        aceitoEm = agora,
                        revogadoEm = null,
                        criadoEm = agora
                    )
                    consentimentoViewModel.salvarConsentimento(consentimento)
                }
            )
        }
    }
    SnackbarHost(avisosFeedback, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().imePadding().padding(bottom = 88.dp)) { dado ->
        androidx.compose.material3.Snackbar {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(androidx.compose.ui.res.painterResource(
                    if (dado.visuals.message.startsWith("Atenção:")) com.example.ampara.R.drawable.cancel else com.example.ampara.R.drawable.check_circle), null)
                Text(dado.visuals.message, Modifier.padding(start = 8.dp))
            }
        }
    }
    leitura?.takeIf { it.usuarioId == usuarioAtualId && conta != null && !cuidador }?.let { o ->
        DialogoLeituraOcorrencia(o, plannerAgora) { leitura = null }
    }
    }

}
