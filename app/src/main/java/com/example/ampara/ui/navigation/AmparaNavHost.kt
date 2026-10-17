package com.example.ampara.ui.navigation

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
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
import com.example.ampara.data.local.entity.RedeApoioEntity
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
import com.example.ampara.ui.screens.auth.onboarding.OnboardingScreen
import com.example.ampara.ui.screens.core.home.HomeScreen
import com.example.ampara.ui.screens.core.home.ReminderSummary
import com.example.ampara.ui.screens.core.planner.AgendaItem
import com.example.ampara.ui.screens.core.planner.HistoryItem
import com.example.ampara.ui.screens.core.planner.HistoryScreen
import com.example.ampara.ui.screens.core.planner.PlannerScreen
import com.example.ampara.ui.screens.lembretes.ConfirmReminderScreen
import com.example.ampara.ui.screens.lembretes.CreateReminderScreen
import com.example.ampara.ui.screens.network.CodigoPareamentoScreen
import com.example.ampara.ui.screens.network.HomeScreenApoio
import com.example.ampara.ui.screens.network.InviteMemberScreen
import com.example.ampara.ui.screens.network.MembroRedeItem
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
import com.example.ampara.viewmodel.RedeApoioViewModel
import com.example.ampara.viewmodel.TokenPareamentoViewModel
import com.example.ampara.viewmodel.UsuarioViewModel
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import java.util.UUID
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.ampara.ui.theme.FontScale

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

private fun NavHostController.navegarParaDestinoPrincipal(rota: String) {
    navigate(rota) {
        popUpTo(graph.startDestinationId) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AmparaNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = AmparaRotas.SPLASH,
    onPreviewFonte: (FontScale?) -> Unit = {},
    onFonteSalva: () -> Unit = {},
    onPreviewContraste: (Boolean?) -> Unit = {},
    onPreviewModoEscuro: (Boolean?) -> Unit = {}
) {
    val context = LocalContext.current
    val sessaoManager = remember { SessaoManager(context) }
    var usuarioAtualId by remember { mutableStateOf(sessaoManager.usuarioIdAtual ?: "") }
    var personalizacaoInicial by remember { mutableStateOf(false) }
    LaunchedEffect(usuarioAtualId) {
        Log.d(
            "AMPARA_SESSAO",
            "estadoId=$usuarioAtualId | idPersistido=${sessaoManager.usuarioIdAtual}"
        )
    }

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
                            if (usuarioValido != null) {
                                usuarioAtualId = idSalvo
                                if (sessaoManager.modoApoiadorAtivo) {
                                    navController.navigate(AmparaRotas.HOME_APOIO) {
                                        popUpTo(AmparaRotas.SPLASH) { inclusive = true }
                                    }
                                } else {
                                    navController.navigate(AmparaRotas.HOME) {
                                        popUpTo(AmparaRotas.SPLASH) { inclusive = true }
                                    }
                                }
                            } else {
                                sessaoManager.encerarSessao()
                                usuarioAtualId = ""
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
                    if (sessaoManager.modoApoiadorAtivo) {
                        navController.navegarParaDestinoPrincipal(AmparaRotas.HOME_APOIO)
                    } else {
                        navController.navegarParaDestinoPrincipal(AmparaRotas.HOME)
                    }
                },
                onLoginGoogle = {
                    navController.navegarParaDestinoPrincipal(AmparaRotas.HOME)
                },
                onAutenticar = { email, senha, callback ->
                    usuarioViewModel.autenticarLocal(email, senha) { sucesso, erro, usuario ->
                        if (sucesso && usuario != null) {
                            usuarioAtualId = usuario.id
                            sessaoManager.usuarioIdAtual = usuario.id
                            sessaoManager.modoApoiadorAtivo = usuario.sobrenome.contains("Apoiador")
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
            var cadastroUsuarioId by remember { mutableStateOf<String?>(null) }
            var mostrarPersonalizacao by remember { mutableStateOf(false) }

            RegisterScreen(
                onBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.navigate(AmparaRotas.LOGIN) },
                onCriarConta = { nome, sobrenome, email, senha, onErro ->
                    val novoId = cadastroUsuarioId
                        ?: UUID.randomUUID().toString().also { cadastroUsuarioId = it }
                    val agora = Instant.now().toString()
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
                                if (sucessoConsentimento) {
                                    usuarioAtualId = usuario.id
                                    sessaoManager.usuarioIdAtual = usuario.id
                                    sessaoManager.modoApoiadorAtivo = false
                                    mostrarPersonalizacao = true
                                } else {
                                    onErro(erroConsentimento ?: "Falha ao gravar consentimento no banco.")
                                }
                            }
                        } else {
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
                            navController.navigate(AmparaRotas.HOME) {
                                popUpTo(AmparaRotas.CADASTRO) { inclusive = true }
                                launchSingleTop = true
                            }
                            navController.navigate(AmparaRotas.ACESSIBILIDADE_PERFIL)
                        }) {
                            Text("Personalizar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            mostrarPersonalizacao = false
                            personalizacaoInicial = false
                            navController.navigate(AmparaRotas.HOME) {
                                popUpTo(AmparaRotas.CADASTRO) { inclusive = true }
                                launchSingleTop = true
                            }
                        }) {
                            Text("Agora não")
                        }
                    }
                )
            }
        }

        composable(AmparaRotas.RECUPERAR_SENHA) {
            RecoverPasswordScreen(
                onNavigateToLogin = { navController.navigate(AmparaRotas.LOGIN) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(AmparaRotas.ONBOARDING) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                }
            }

            OnboardingScreen(
                onNavigateToLogin = { navController.navigate(AmparaRotas.LOGIN) },
                onConcluirUsuarioPrincipal = { dados, onErro ->
                    val agora = Instant.now().toString()
                    val idExistente = if (usuarioAtualId.isNotBlank()) usuarioAtualId else UUID.randomUUID().toString()
                    val usuarioExistente = usuarioViewModel.usuarioState.value

                    val usuarioFinal = usuarioExistente?.copy(
                        nome = if (dados.nome.isNotBlank()) dados.nome else usuarioExistente.nome,
                        telefone = if (!dados.telefone.isNullOrBlank()) dados.telefone else usuarioExistente.telefone,
                        email = if (!dados.email.isNullOrBlank()) dados.email else usuarioExistente.email,
                        perfilAcessibilidade = dados.perfil.perfil,
                        tamanhoFonte = dados.tamanhoFonte,
                        altoContraste = dados.altoContraste,
                        onBoardingConcluido = true,
                        atualizadoEm = agora
                    ) ?: UsuarioEntity(
                        id = idExistente,
                        nome = dados.nome.ifBlank { "Usuário Ampara" },
                        sobrenome = "",
                        telefone = dados.telefone.ifBlank { null },
                        email = dados.email?.ifBlank { null },
                        senha = null,
                        dataNascimento = null,
                        perfilAcessibilidade = dados.perfil.perfil,
                        tamanhoFonte = dados.tamanhoFonte,
                        altoContraste = dados.altoContraste,
                        biometriaHabilitada = false,
                        modoAssistidoAtivo = true,
                        onBoardingConcluido = true,
                        criadoEm = agora,
                        atualizadoEm = agora,
                        excluidoEm = null
                    )

                    usuarioViewModel.salvarUsuario(usuarioFinal) { sucesso, erro ->
                        if (sucesso) {
                            usuarioAtualId = usuarioFinal.id
                            sessaoManager.usuarioIdAtual = usuarioFinal.id
                            sessaoManager.modoApoiadorAtivo = false
                            navController.navegarParaDestinoPrincipal(AmparaRotas.HOME)
                        } else {
                            onErro(erro ?: "Falha ao concluir onboarding no banco.")
                        }
                    }
                },
                onConcluirApoiador = { dados, onErro ->
                    val agora = Instant.now().toString()
                    val idExistente = if (usuarioAtualId.isNotBlank()) usuarioAtualId else UUID.randomUUID().toString()
                    val usuarioExistente = usuarioViewModel.usuarioState.value

                    val usuarioApoiador = usuarioExistente?.copy(
                        nome = if (dados.nome.isNotBlank()) dados.nome else usuarioExistente.nome,
                        sobrenome = "(Apoiador)",
                        telefone = if (!dados.telefone.isNullOrBlank()) dados.telefone else usuarioExistente.telefone,
                        email = if (!dados.email.isNullOrBlank()) dados.email else usuarioExistente.email,
                        perfilAcessibilidade = dados.perfil.perfil,
                        tamanhoFonte = dados.tamanhoFonte,
                        altoContraste = dados.altoContraste,
                        onBoardingConcluido = true,
                        atualizadoEm = agora
                    ) ?: UsuarioEntity(
                        id = idExistente,
                        nome = dados.nome.ifBlank { "Apoiador" },
                        sobrenome = "(Apoiador)",
                        telefone = dados.telefone.ifBlank { null },
                        email = dados.email?.ifBlank { null },
                        senha = null,
                        dataNascimento = null,
                        perfilAcessibilidade = dados.perfil.perfil,
                        tamanhoFonte = dados.tamanhoFonte,
                        altoContraste = dados.altoContraste,
                        biometriaHabilitada = false,
                        modoAssistidoAtivo = false,
                        onBoardingConcluido = true,
                        criadoEm = agora,
                        atualizadoEm = agora,
                        excluidoEm = null
                    )

                    usuarioViewModel.salvarUsuario(usuarioApoiador) { sucesso, erro ->
                        if (sucesso) {
                            usuarioAtualId = usuarioApoiador.id
                            sessaoManager.usuarioIdAtual = usuarioApoiador.id
                            sessaoManager.modoApoiadorAtivo = true
                            navController.navegarParaDestinoPrincipal(AmparaRotas.HOME_APOIO)
                        } else {
                            onErro(erro ?: "Falha ao concluir onboarding de apoiador no banco.")
                        }
                    }
                }
            )
        }

        composable(AmparaRotas.HOME) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val lembreteViewModel: LembreteViewModel = hiltViewModel()
            val checkinViewModel: CheckinLembreteViewModel = hiltViewModel()

            val usuario by usuarioViewModel.usuarioState.collectAsState()
            val lembretesAtivos by lembreteViewModel.lembretesAtivosState.collectAsState()
            val checkins by checkinViewModel.checkinsState.collectAsState()

            var lembreteParaConfirmar by remember { mutableStateOf<Lembrete?>(null) }

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                    lembreteViewModel.carregarLembretesAtivosPorUsuario(usuarioAtualId)
                    checkinViewModel.carregarCheckinsPorUsuario(usuarioAtualId)
                }
            }

            val checkinIdsConcluidos = checkins.filter { it.status == "CONCLUIDO" }.map { it.lembreteId }.toSet()

            val pendingSummaries = lembretesAtivos
                .filterNot { it.id in checkinIdsConcluidos }
                .map {
                    ReminderSummary(
                        id = it.id,
                        name = it.nome,
                        time = it.horario ?: "--:--",
                        type = if (it.tipo == "MEDICAMENTO") TipoLembrete.MEDICAMENTO else TipoLembrete.COMPROMISSO
                    )
                }

            HomeScreen(
                userName = usuario?.nome ?: "Usuário",
                pendingReminders = pendingSummaries,
                onOpenAgenda = { navController.navegarParaDestinoPrincipal(AmparaRotas.AGENDA) },
                onOpenHistory = { navController.navigate(AmparaRotas.HISTORICO) },
                onOpenAra = { navController.navegarParaDestinoPrincipal(AmparaRotas.CHAT_ARA) },
                onOpenProfile = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onConfirmReminder = { summary ->
                    val lembreteEntity = lembretesAtivos.find { it.id == summary.id }
                    if (lembreteEntity != null) {
                        lembreteParaConfirmar = Lembrete(
                            id = lembreteEntity.id,
                            usuarioId = lembreteEntity.usuarioId,
                            nome = lembreteEntity.nome,
                            tipo = summary.type,
                            horario = lembreteEntity.horario,
                            dosagem = lembreteEntity.dosagem,
                            observacoes = lembreteEntity.observacoes,
                            recorrente = lembreteEntity.recorrente,
                            diasSemana = lembreteEntity.diasSemana,
                            dataHora = lembreteEntity.dataHora,
                            criadoVia = CriadoVia.MANUAL,
                            ativo = lembreteEntity.ativo,
                            criadoEm = lembreteEntity.criadoEm,
                            atualizadoEm = lembreteEntity.atualizadoEm
                        )
                    }
                },
                onNavigate = { destino ->
                    when (destino) {
                        MainDestination.HOME ->
                            navController.navegarParaDestinoPrincipal(AmparaRotas.HOME)

                        MainDestination.PLANNER ->
                            navController.navegarParaDestinoPrincipal(AmparaRotas.AGENDA)

                        MainDestination.ARA ->
                            navController.navegarParaDestinoPrincipal(AmparaRotas.CHAT_ARA)

                        MainDestination.SETTINGS ->
                            navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL)
                    }
                }
            )

            lembreteParaConfirmar?.let { lembrete ->
                ConfirmReminderScreen(
                    reminder = lembrete,
                    onDismiss = { lembreteParaConfirmar = null },
                    onConfirm = {
                        val agora = Instant.now().toString()
                        val checkin = CheckinLembreteEntity(
                            id = UUID.randomUUID().toString(),
                            lembreteId = lembrete.id,
                            usuarioId = usuarioAtualId,
                            dataHoraPrevista = lembrete.horario ?: agora,
                            dataHoraConfirmacao = agora,
                            status = StatusLembrete.CONCLUIDO.name,
                            confirmadoVia = "MANUAL",
                            criadoEm = agora
                        )
                        checkinViewModel.registrarCheckin(checkin)
                        checkinViewModel.carregarCheckinsPorUsuario(usuarioAtualId)
                        lembreteViewModel.carregarLembretesAtivosPorUsuario(usuarioAtualId)
                        lembreteParaConfirmar = null
                    },
                    onRemindLater = {
                        lembreteParaConfirmar = null
                    }
                )
            }
        }

        composable(AmparaRotas.HOME_APOIO) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuario by usuarioViewModel.usuarioState.collectAsState()

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                }
            }

            HomeScreenApoio(
                nomeApoiador = usuario?.nome ?: "Apoiador",
                nomePessoaApoiada = null,
                onVerHistorico = { navController.navigate(AmparaRotas.HISTORICO) },
                onAdicionarApoio = { navController.navigate(AmparaRotas.PAREAMENTO_REDE) },
                onAbrirConfiguracoes = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onNavigate = { destino ->
                    when (destino) {
                        MainDestination.HOME -> navController.navegarParaDestinoPrincipal(AmparaRotas.HOME_APOIO)
                        MainDestination.PLANNER -> navController.navigate(AmparaRotas.HISTORICO)
                        MainDestination.ARA -> navController.navigate(AmparaRotas.PAREAMENTO_REDE)
                        MainDestination.SETTINGS -> navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL)
                    }
                }
            )
        }

        composable(AmparaRotas.AGENDA) {
            val lembreteViewModel: LembreteViewModel = hiltViewModel()
            val checkinViewModel: CheckinLembreteViewModel = hiltViewModel()

            val lembretes by lembreteViewModel.lembretesState.collectAsState()
            val checkins by checkinViewModel.checkinsState.collectAsState()

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    lembreteViewModel.carregarLembretesPorUsuario(usuarioAtualId)
                    checkinViewModel.carregarCheckinsPorUsuario(usuarioAtualId)
                }
            }

            val checkinMap = checkins.associateBy { it.lembreteId }

            val agendaItems = lembretes.map { lembrete ->
                val checkin = checkinMap[lembrete.id]
                val status = if (checkin != null && checkin.status == "CONCLUIDO") {
                    StatusLembrete.CONCLUIDO
                } else {
                    StatusLembrete.PENDENTE
                }
                AgendaItem(
                    id = lembrete.id,
                    name = lembrete.nome,
                    time = lembrete.horario ?: "08:00",
                    type = if (lembrete.tipo == "MEDICAMENTO") TipoLembrete.MEDICAMENTO else TipoLembrete.COMPROMISSO,
                    status = status,
                    dosagem = lembrete.dosagem
                )
            }

            PlannerScreen(
                items = agendaItems,
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onCriarLembrete = { navController.navigate(AmparaRotas.CRIAR_LEMBRETE) },
                onAbrirLembrete = { },
                onConfirmarLembrete = { item ->
                    val agora = Instant.now().toString()
                    val checkin = CheckinLembreteEntity(
                        id = UUID.randomUUID().toString(),
                        lembreteId = item.id,
                        usuarioId = usuarioAtualId,
                        dataHoraPrevista = item.time,
                        dataHoraConfirmacao = agora,
                        status = StatusLembrete.CONCLUIDO.name,
                        confirmadoVia = "MANUAL",
                        criadoEm = agora
                    )
                    checkinViewModel.registrarCheckin(checkin)
                    checkinViewModel.carregarCheckinsPorUsuario(usuarioAtualId)
                    lembreteViewModel.carregarLembretesPorUsuario(usuarioAtualId)
                },
                onExcluirLembrete = { item ->
                    val entity = lembretes.find { it.id == item.id }
                    if (entity != null) {
                        lembreteViewModel.excluirLembrete(entity)
                    }
                },
                onNavigate = { destino ->
                    when (destino) {
                        MainDestination.HOME -> navController.navegarParaDestinoPrincipal(AmparaRotas.HOME)
                        MainDestination.PLANNER -> navController.navegarParaDestinoPrincipal(AmparaRotas.AGENDA)
                        MainDestination.ARA -> navController.navegarParaDestinoPrincipal(AmparaRotas.CHAT_ARA)
                        MainDestination.SETTINGS -> navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL)
                    }
                }
            )
        }

        composable(AmparaRotas.CRIAR_LEMBRETE) {
            val lembreteViewModel: LembreteViewModel = hiltViewModel()

            CreateReminderScreen(
                onBack = { navController.popBackStack() },
                onSaveLembrete = { nome, tipo, dosagem, horario ->
                    val agora = Instant.now().toString()
                    val novoLembrete = LembreteEntity(
                        id = UUID.randomUUID().toString(),
                        usuarioId = usuarioAtualId,
                        tipo = tipo.name,
                        nome = nome,
                        dosagem = dosagem,
                        observacoes = null,
                        recorrente = false,
                        horario = horario,
                        diasSemana = null,
                        dataHora = agora,
                        criadoVia = CriadoVia.MANUAL.name,
                        ativo = true,
                        criadoEm = agora,
                        atualizadoEm = agora
                    )
                    lembreteViewModel.criarLembrete(novoLembrete)
                    navController.popBackStack()
                }
            )
        }

        composable(AmparaRotas.HISTORICO) {
            val checkinViewModel: CheckinLembreteViewModel = hiltViewModel()
            val lembreteViewModel: LembreteViewModel = hiltViewModel()

            val checkins by checkinViewModel.checkinsState.collectAsState()
            val lembretes by lembreteViewModel.lembretesState.collectAsState()

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    checkinViewModel.carregarCheckinsPorUsuario(usuarioAtualId)
                    lembreteViewModel.carregarLembretesPorUsuario(usuarioAtualId)
                }
            }

            val historyItems = checkins.map { checkin ->
                val lembrete = lembretes.find { it.id == checkin.lembreteId }
                HistoryItem(
                    id = checkin.id,
                    name = lembrete?.nome ?: "Atividade",
                    dateText = "${checkin.dataHoraConfirmacao ?: checkin.criadoEm} - ${checkin.dataHoraPrevista}",
                    type = if (lembrete?.tipo == "MEDICAMENTO") TipoLembrete.MEDICAMENTO else TipoLembrete.COMPROMISSO,
                    status = if (checkin.status == "CONCLUIDO") StatusLembrete.CONCLUIDO else StatusLembrete.ATRASADO
                )
            }

            HistoryScreen(
                items = historyItems,
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onNavigate = { destino ->
                    when (destino) {
                        MainDestination.HOME -> {
                            if (sessaoManager.modoApoiadorAtivo) {
                                navController.navegarParaDestinoPrincipal(AmparaRotas.HOME_APOIO)
                            } else {
                                navController.navegarParaDestinoPrincipal(AmparaRotas.HOME)
                            }
                        }
                        MainDestination.PLANNER -> navController.navegarParaDestinoPrincipal(AmparaRotas.AGENDA)
                        MainDestination.ARA -> navController.navegarParaDestinoPrincipal(AmparaRotas.CHAT_ARA)
                        MainDestination.SETTINGS -> navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL)
                    }
                }
            )
        }

        composable(AmparaRotas.CHAT_ARA) {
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

        composable(AmparaRotas.REDE_APOIO) {
            val redeApoioViewModel: RedeApoioViewModel = hiltViewModel()
            val membrosEntities by redeApoioViewModel.membrosRedeState.collectAsState()

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    redeApoioViewModel.carregarMembrosRede(usuarioAtualId)
                }
            }

            val membrosUi = membrosEntities.map {
                MembroRedeItem(
                    id = it.id,
                    nome = "Cuidador/Contato (${it.nivelPermissao})",
                    nivel = when (it.nivelPermissao) {
                        "cuidador_principal" -> NivelPermissao.CUIDADOR_PRINCIPAL
                        "nivel_1_alertas_emergencia" -> NivelPermissao.NIVEL_1
                        else -> NivelPermissao.NIVEL_2
                    }
                )
            }

            SupportNetworkScreen(
                members = membrosUi,
                onBack = { navController.popBackStack() },
                onProfile = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onOpenMember = { },
                onInviteMember = { navController.navigate(AmparaRotas.CONVIDAR_REDE) },
                onNavigate = { destino ->
                    when (destino) {
                        MainDestination.HOME -> navController.navegarParaDestinoPrincipal(AmparaRotas.HOME)
                        MainDestination.PLANNER -> navController.navegarParaDestinoPrincipal(AmparaRotas.AGENDA)
                        MainDestination.ARA -> navController.navegarParaDestinoPrincipal(AmparaRotas.CHAT_ARA)
                        MainDestination.SETTINGS -> navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL)
                    }
                }
            )
        }

        composable(AmparaRotas.CONVIDAR_REDE) {
            val redeApoioViewModel: RedeApoioViewModel = hiltViewModel()

            InviteMemberScreen(
                onBack = { navController.popBackStack() },
                onProfile = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onSendInvite = { contato, nivel ->
                    val agora = Instant.now().toString()
                    val novoMembro = RedeApoioEntity(
                        id = UUID.randomUUID().toString(),
                        usuarioId = usuarioAtualId,
                        cuidadorId = contato,
                        nivelPermissao = nivel.nivel,
                        metodoVinculo = "CONVITE_DIRETO",
                        status = Status.ATIVO.name,
                        criadoEm = agora
                    )
                    redeApoioViewModel.adicionarMembro(novoMembro)
                    navController.popBackStack()
                }
            )
        }

        composable(AmparaRotas.PAREAMENTO_REDE) {
            val tokenPareamentoViewModel: TokenPareamentoViewModel = hiltViewModel()
            val redeApoioViewModel: RedeApoioViewModel = hiltViewModel()

            CodigoPareamentoScreen(
                onBack = { navController.popBackStack() },
                onConfirmar = { codigo ->
                    tokenPareamentoViewModel.gerarToken(usuarioAtualId)
                    val agora = Instant.now().toString()
                    val novoMembro = RedeApoioEntity(
                        id = UUID.randomUUID().toString(),
                        usuarioId = usuarioAtualId,
                        cuidadorId = "cuidador_$codigo",
                        nivelPermissao = NivelPermissao.CUIDADOR_PRINCIPAL.nivel,
                        metodoVinculo = "CODIGO_PAREAMENTO",
                        status = Status.ATIVO.name,
                        criadoEm = agora
                    )
                    redeApoioViewModel.adicionarMembro(novoMembro)
                    navController.popBackStack()
                }
            )
        }

        composable(AmparaRotas.PERFIL) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuario by usuarioViewModel.usuarioState.collectAsState()

            LaunchedEffect(usuarioAtualId) {
                if (usuarioAtualId.isNotBlank()) {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                }
            }

            ProfileScreen(
                name = usuario?.nome ?: "Usuário Ampara",
                email = usuario?.email ?: usuario?.telefone ?: "usuario@ampara.com",
                isApoiador = sessaoManager.modoApoiadorAtivo,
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
                    usuarioAtualId = ""
                    navController.navigate(AmparaRotas.ONBOARDING) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigate = { destino ->
                    when (destino) {
                        MainDestination.HOME -> {
                            if (sessaoManager.modoApoiadorAtivo) {
                                navController.navegarParaDestinoPrincipal(AmparaRotas.HOME_APOIO)
                            } else {
                                navController.navegarParaDestinoPrincipal(AmparaRotas.HOME)
                            }
                        }
                        MainDestination.PLANNER -> navController.navegarParaDestinoPrincipal(AmparaRotas.AGENDA)
                        MainDestination.ARA -> navController.navegarParaDestinoPrincipal(AmparaRotas.CHAT_ARA)
                        MainDestination.SETTINGS -> navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL)
                    }
                }
            )
        }

        composable(AmparaRotas.DADOS_PESSOAIS) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuario by usuarioViewModel.usuarioState.collectAsState()
            val operacao by usuarioViewModel.operacaoState.collectAsState()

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
            } else DadosPessoaisScreen(
                nomeInicial = usuario?.nome ?: "",
                sobrenomeInicial = usuario?.sobrenome ?: "",
                emailInicial = usuario?.email ?: usuario?.telefone ?: "",
                onBack = { navController.popBackStack() },
                onSalvar = { nome, sobrenome, email, onResultado ->
                    val u = usuario
                    if (u == null || u.id != usuarioAtualId || u.excluidoEm != null) {
                        onResultado(false, "Usuário não carregado ou indisponível para atualização.")
                    } else {
                        val atualizado = u.copy(
                            nome = nome,
                            sobrenome = sobrenome,
                            email = email
                        )
                        usuarioViewModel.atualizarUsuario(atualizado) { sucesso, erro ->
                            onResultado(sucesso, erro)
                        }
                    }
                }
            )
        }

        composable(AmparaRotas.ACESSIBILIDADE_PERFIL) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuario by usuarioViewModel.usuarioState.collectAsState()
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
                perfil = when (perfilEnum) {
                    PerfilAcessibilidade.VISUAL ->
                        com.example.ampara.ui.screens.perfil.PerfilAcessibilidade.FOCO_VISUAL

                    PerfilAcessibilidade.AUDITION ->
                        com.example.ampara.ui.screens.perfil.PerfilAcessibilidade.FOCO_AUDITIVO

                    PerfilAcessibilidade.MOTORA ->
                        com.example.ampara.ui.screens.perfil.PerfilAcessibilidade.FOCO_MOTOR

                    PerfilAcessibilidade.PADRAO,
                    PerfilAcessibilidade.ELDER -> null
                }
            )

            AcessibilidadeScreen(
                onPreviewFonte = onPreviewFonte,
                onPreviewContraste = onPreviewContraste,
                onPreviewModoEscuro = onPreviewModoEscuro,
                configuracoesIniciais = configInicial,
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

                onSalvar = { novasConfigs ->
                    usuario?.let { usuarioAtual ->
                        val atualizado = usuarioAtual.copy(
                            tamanhoFonte = novasConfigs.tamanhoFonte.name,
                            altoContraste = novasConfigs.altoContraste,
                            modoEscuro = novasConfigs.modoEscuro,
                            perfilAcessibilidade = novasConfigs.perfil?.valorBanco
                                ?: usuarioAtual.perfilAcessibilidade
                        )

                        usuarioViewModel.atualizarUsuario(atualizado) { sucesso, _ ->
                            if (sucesso) {
                                onFonteSalva()

                                if (personalizacaoInicial) {
                                    personalizacaoInicial = false
                                    usuarioViewModel.limparStatus()
                                    navController.popBackStack()
                                }
                            }

                        }
                    }
                }

            )
        }

        composable(AmparaRotas.CONFIGURACOES_VOZ) {
            val configuracaoViewModel: ConfiguracaoViewModel = hiltViewModel()
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            var usuarioValidado by remember(usuarioAtualId) { mutableStateOf(false) }
            var validacaoConcluida by remember(usuarioAtualId) { mutableStateOf(false) }
            val carregamentoConcluido by configuracaoViewModel.carregamentoConcluido.collectAsState()
            val operacao by configuracaoViewModel.operacaoState.collectAsState()
            val configSaudacao by configuracaoViewModel.configuracaoState.collectAsState()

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

            if (!usuarioValidado || !carregamentoConcluido) {
                Column {
                    Text(when {
                        validacaoConcluida && !usuarioValidado -> "Usuário indisponível. Volte e tente novamente."
                        operacao is OperacaoStatus.Erro -> (operacao as OperacaoStatus.Erro).mensagem
                        else -> "Carregando configurações de voz..."
                    })
                    if (!validacaoConcluida || operacao is OperacaoStatus.Carregando) CircularProgressIndicator()
                    TextButton(onClick = { navController.popBackStack() }) { Text("Voltar") }
                }
            } else ConfiguracoesVozScreen(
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

        composable(AmparaRotas.EXCLUIR_CONTA) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuario by usuarioViewModel.usuarioState.collectAsState()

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
                    usuarioAtualId = ""
                    navController.navigate(AmparaRotas.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onCancelar = { navController.popBackStack() }
            )
        }

        composable(AmparaRotas.TERMOS_PRIVACIDADE) {
            val consentimentoViewModel: ConsentimentoViewModel = hiltViewModel()

            PrivacyPolicyScreen(
                onBack = { navController.popBackStack() },
                onProfile = { navController.navegarParaDestinoPrincipal(AmparaRotas.PERFIL) },
                onAcceptTerms = {
                    val agora = Instant.now().toString()
                    val consentimento = ConsentimentoEntity(
                        id = UUID.randomUUID().toString(),
                        usuarioId = usuarioAtualId,
                        tipo = "TERMOS_E_PRIVACIDADE",
                        versaoTermo = "1.0",
                        aceito = true,
                        aceitoEm = agora,
                        revogadoEm = null,
                        criadoEm = agora
                    )
                    consentimentoViewModel.salvarConsentimento(consentimento)
                    navController.popBackStack()
                }
            )
        }
    }
}