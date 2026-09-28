package com.example.ampara.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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
import com.example.ampara.ui.screens.network.InviteMemberScreen
import com.example.ampara.ui.screens.network.MembroRedeItem
import com.example.ampara.ui.screens.network.SupportNetworkScreen
import com.example.ampara.ui.screens.perfil.AcessibilidadeScreen
import com.example.ampara.ui.screens.perfil.ConfiguracoesAcessibilidade
import com.example.ampara.ui.screens.perfil.ExcluirContaScreen
import com.example.ampara.ui.screens.perfil.TamanhoFonteOpcao
import com.example.ampara.ui.screens.profile.ConfiguracoesVoz
import com.example.ampara.ui.screens.profile.ConfiguracoesVozScreen
import com.example.ampara.ui.screens.profile.ProfileScreen
import com.example.ampara.viewmodel.CheckinLembreteViewModel
import com.example.ampara.viewmodel.ConfiguracaoViewModel
import com.example.ampara.viewmodel.ConsentimentoViewModel
import com.example.ampara.viewmodel.ConversaAraViewModel
import com.example.ampara.viewmodel.LembreteViewModel
import com.example.ampara.viewmodel.RedeApoioViewModel
import com.example.ampara.viewmodel.TokenPareamentoViewModel
import com.example.ampara.viewmodel.UsuarioViewModel
import java.util.UUID

object AmparaRotas {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val CADASTRO = "cadastro"
    const val RECUPERAR_SENHA = "recuperar_senha"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val AGENDA = "agenda"
    const val CRIAR_LEMBRETE = "criar_lembrete"
    const val HISTORICO = "historico"
    const val CHAT_ARA = "chat_ara"
    const val REDE_APOIO = "rede_apoio"
    const val CONVIDAR_REDE = "convidar_rede"
    const val PAREAMENTO_REDE = "pareamento_rede"
    const val PERFIL = "perfil"
    const val ACESSIBILIDADE_PERFIL = "acessibilidade_perfil"
    const val CONFIGURACOES_VOZ = "configuracoes_voz"
    const val EXCLUIR_CONTA = "excluir_conta"
    const val TERMOS_PRIVACIDADE = "termos_privacidade"
}

@Composable
fun AmparaNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = AmparaRotas.SPLASH
) {
    var usuarioAtualId by remember { mutableStateOf("usr_padrao_local") }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AmparaRotas.SPLASH) {
            SplashScreen(navController = navController)
        }

        composable(AmparaRotas.LOGIN) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()

            LoginScreen(
                onRegisterAccount = { navController.navigate(AmparaRotas.CADASTRO) },
                onForgotPassword = { navController.navigate(AmparaRotas.RECUPERAR_SENHA) },
                onLoginSuccess = {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                    navController.navigate(AmparaRotas.HOME) {
                        popUpTo(AmparaRotas.LOGIN) { inclusive = true }
                    }
                },
                onLoginGoogle = {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                    navController.navigate(AmparaRotas.HOME) {
                        popUpTo(AmparaRotas.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(AmparaRotas.CADASTRO) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val consentimentoViewModel: ConsentimentoViewModel = hiltViewModel()

            RegisterScreen(
                onBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.navigate(AmparaRotas.LOGIN) },
                onCriarConta = { nome, sobrenome, email ->
                    val novoId = UUID.randomUUID().toString()
                    usuarioAtualId = novoId
                    val agora = "2026-03-30T10:00:00Z"
                    val usuario = UsuarioEntity(
                        id = novoId,
                        nome = nome,
                        sobrenome = sobrenome,
                        telefone = email,
                        dataNascimento = null,
                        perfilAcessibilidade = PerfilAcessibilidade.ELDER.perfil,
                        tamanhoFonte = "MEDIO",
                        altoContraste = false,
                        biometriaHabilitada = false,
                        modoAssistidoAtivo = true,
                        onBoardingConcluido = false,
                        criadoEm = agora,
                        atualizadoEm = agora,
                        excluidoEm = null
                    )
                    usuarioViewModel.salvarUsuario(usuario)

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
                    consentimentoViewModel.salvarConsentimento(consentimento)

                    navController.navigate(AmparaRotas.ONBOARDING) {
                        popUpTo(AmparaRotas.CADASTRO) { inclusive = true }
                    }
                }
            )
        }

        composable(AmparaRotas.RECUPERAR_SENHA) {
            RecoverPasswordScreen(
                onNavigateToLogin = { navController.navigate(AmparaRotas.LOGIN) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(AmparaRotas.ONBOARDING) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()

            OnboardingScreen(
                onFinish = {
                    usuarioViewModel.carregarUsuario(usuarioAtualId)
                    val usuarioAtual = usuarioViewModel.usuarioState.value
                    if (usuarioAtual != null) {
                        val atualizado = usuarioAtual.copy(onBoardingConcluido = true)
                        usuarioViewModel.atualizarUsuario(atualizado)
                    }
                    navController.navigate(AmparaRotas.HOME) {
                        popUpTo(AmparaRotas.ONBOARDING) { inclusive = true }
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

            var lembreteParaConfirmar by remember { mutableStateOf<Lembrete?>(null) }

            usuarioViewModel.carregarUsuario(usuarioAtualId)
            lembreteViewModel.carregarLembretesAtivosPorUsuario(usuarioAtualId)

            val pendingSummaries = lembretesAtivos.map {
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
                onOpenAgenda = { navController.navigate(AmparaRotas.AGENDA) },
                onOpenHistory = { navController.navigate(AmparaRotas.HISTORICO) },
                onOpenAra = { navController.navigate(AmparaRotas.CHAT_ARA) },
                onOpenProfile = { navController.navigate(AmparaRotas.PERFIL) },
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
                }
            )

            lembreteParaConfirmar?.let { lembrete ->
                ConfirmReminderScreen(
                    reminder = lembrete,
                    onDismiss = { lembreteParaConfirmar = null },
                    onConfirm = {
                        val agora = "2026-03-30T10:00:00Z"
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
                        lembreteViewModel.carregarLembretesAtivosPorUsuario(usuarioAtualId)
                        lembreteParaConfirmar = null
                    },
                    onRemindLater = {
                        lembreteParaConfirmar = null
                    }
                )
            }
        }

        composable(AmparaRotas.AGENDA) {
            val lembreteViewModel: LembreteViewModel = hiltViewModel()
            val checkinViewModel: CheckinLembreteViewModel = hiltViewModel()

            val lembretes by lembreteViewModel.lembretesState.collectAsState()

            lembreteViewModel.carregarLembretesPorUsuario(usuarioAtualId)

            val agendaItems = lembretes.map {
                AgendaItem(
                    id = it.id,
                    name = it.nome,
                    time = it.horario ?: "08:00",
                    type = if (it.tipo == "MEDICAMENTO") TipoLembrete.MEDICAMENTO else TipoLembrete.COMPROMISSO,
                    status = StatusLembrete.PENDENTE
                )
            }

            PlannerScreen(
                items = agendaItems,
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navigate(AmparaRotas.PERFIL) },
                onCriarLembrete = { navController.navigate(AmparaRotas.CRIAR_LEMBRETE) },
                onAbrirLembrete = { },
                onConfirmarLembrete = { item ->
                    val agora = "2026-03-30T10:00:00Z"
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
                },
                onNavigate = { destino ->
                    when (destino) {
                        MainDestination.HOME -> navController.navigate(AmparaRotas.HOME)
                        MainDestination.PLANNER -> navController.navigate(AmparaRotas.AGENDA)
                        MainDestination.ARA -> navController.navigate(AmparaRotas.CHAT_ARA)
                        MainDestination.SETTINGS -> navController.navigate(AmparaRotas.REDE_APOIO)
                    }
                }
            )
        }

        composable(AmparaRotas.CRIAR_LEMBRETE) {
            val lembreteViewModel: LembreteViewModel = hiltViewModel()

            CreateReminderScreen(
                onBack = { navController.popBackStack() },
                onSaveLembrete = { nome, tipo, dosagem, horario ->
                    val agora = "2026-03-30T10:00:00Z"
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

            checkinViewModel.carregarCheckinsPorUsuario(usuarioAtualId)
            lembreteViewModel.carregarLembretesPorUsuario(usuarioAtualId)

            val historyItems = checkins.map { checkin ->
                val lembrete = lembretes.find { it.id == checkin.lembreteId }
                HistoryItem(
                    id = checkin.id,
                    name = lembrete?.nome ?: "Lembrete",
                    dateText = checkin.dataHoraConfirmacao ?: checkin.criadoEm,
                    type = if (lembrete?.tipo == "MEDICAMENTO") TipoLembrete.MEDICAMENTO else TipoLembrete.COMPROMISSO,
                    status = if (checkin.status == "CONCLUIDO") StatusLembrete.CONCLUIDO else StatusLembrete.ATRASADO
                )
            }

            HistoryScreen(
                items = historyItems,
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navigate(AmparaRotas.PERFIL) },
                onNavigate = { destino ->
                    when (destino) {
                        MainDestination.HOME -> navController.navigate(AmparaRotas.HOME)
                        MainDestination.PLANNER -> navController.navigate(AmparaRotas.AGENDA)
                        MainDestination.ARA -> navController.navigate(AmparaRotas.CHAT_ARA)
                        MainDestination.SETTINGS -> navController.navigate(AmparaRotas.REDE_APOIO)
                    }
                }
            )
        }

        composable(AmparaRotas.CHAT_ARA) {
            val conversaAraViewModel: ConversaAraViewModel = hiltViewModel()
            val historico by conversaAraViewModel.historicoState.collectAsState()

            conversaAraViewModel.carregarHistoricoConversa(usuarioAtualId)

            ConversaAraScreen(
                onBack = { navController.popBackStack() },
                historicoLocal = historico,
                onEnviarMensagem = { mensagemTexto ->
                    val agora = "2026-03-30T10:00:00Z"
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

            redeApoioViewModel.carregarMembrosRede(usuarioAtualId)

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
                onProfile = { navController.navigate(AmparaRotas.PERFIL) },
                onOpenMember = { },
                onInviteMember = { navController.navigate(AmparaRotas.CONVIDAR_REDE) },
                onNavigate = { destino ->
                    when (destino) {
                        MainDestination.HOME -> navController.navigate(AmparaRotas.HOME)
                        MainDestination.PLANNER -> navController.navigate(AmparaRotas.AGENDA)
                        MainDestination.ARA -> navController.navigate(AmparaRotas.CHAT_ARA)
                        MainDestination.SETTINGS -> navController.navigate(AmparaRotas.PERFIL)
                    }
                }
            )
        }

        composable(AmparaRotas.CONVIDAR_REDE) {
            val redeApoioViewModel: RedeApoioViewModel = hiltViewModel()

            InviteMemberScreen(
                onBack = { navController.popBackStack() },
                onProfile = { navController.navigate(AmparaRotas.PERFIL) },
                onSendInvite = { contato, nivel ->
                    val agora = "2026-03-30T10:00:00Z"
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
                    val agora = "2026-03-30T10:00:00Z"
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

            usuarioViewModel.carregarUsuario(usuarioAtualId)

            ProfileScreen(
                name = usuario?.nome ?: "Usuário Ampara",
                email = usuario?.telefone ?: "usuario@ampara.com",
                onBack = { navController.popBackStack() },
                onPersonalData = { },
                onAccessibility = { navController.navigate(AmparaRotas.ACESSIBILIDADE_PERFIL) },
                onVoiceSettings = { navController.navigate(AmparaRotas.CONFIGURACOES_VOZ) },
                onSupportNetwork = { navController.navigate(AmparaRotas.REDE_APOIO) },
                onTerms = { navController.navigate(AmparaRotas.TERMOS_PRIVACIDADE) },
                onSignOut = {
                    navController.navigate(AmparaRotas.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigate = { destino ->
                    when (destino) {
                        MainDestination.HOME -> navController.navigate(AmparaRotas.HOME)
                        MainDestination.PLANNER -> navController.navigate(AmparaRotas.AGENDA)
                        MainDestination.ARA -> navController.navigate(AmparaRotas.CHAT_ARA)
                        MainDestination.SETTINGS -> navController.navigate(AmparaRotas.PERFIL)
                    }
                }
            )
        }

        composable(AmparaRotas.ACESSIBILIDADE_PERFIL) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuario by usuarioViewModel.usuarioState.collectAsState()

            usuarioViewModel.carregarUsuario(usuarioAtualId)

            val configInicial = ConfiguracoesAcessibilidade(
                tamanhoFonte = when (usuario?.tamanhoFonte) {
                    "PEQUENO" -> TamanhoFonteOpcao.PEQUENO
                    "GRANDE" -> TamanhoFonteOpcao.GRANDE
                    "EXTRA_GRANDE" -> TamanhoFonteOpcao.EXTRA_GRANDE
                    else -> TamanhoFonteOpcao.MEDIO
                },
                altoContraste = usuario?.altoContraste ?: false,
                perfil = when (usuario?.perfilAcessibilidade) {
                    "deficiencia_auditiva" -> com.example.ampara.ui.screens.perfil.PerfilAcessibilidade.FOCO_AUDITIVO
                    "deficiencia_visual" -> com.example.ampara.ui.screens.perfil.PerfilAcessibilidade.FOCO_VISUAL
                    else -> com.example.ampara.ui.screens.perfil.PerfilAcessibilidade.FOCO_MOTOR
                }
            )

            AcessibilidadeScreen(
                configuracoesIniciais = configInicial,
                onBack = { navController.popBackStack() },
                onSalvar = { novasConfigs ->
                    usuario?.let { u ->
                        val atualizado = u.copy(
                            tamanhoFonte = novasConfigs.tamanhoFonte.name,
                            altoContraste = novasConfigs.altoContraste,
                            perfilAcessibilidade = novasConfigs.perfil?.valorBanco ?: u.perfilAcessibilidade
                        )
                        usuarioViewModel.atualizarUsuario(atualizado)
                    }
                    navController.popBackStack()
                }
            )
        }

        composable(AmparaRotas.CONFIGURACOES_VOZ) {
            val configuracaoViewModel: ConfiguracaoViewModel = hiltViewModel()
            val configSaudacao by configuracaoViewModel.configuracaoState.collectAsState()

            configuracaoViewModel.carregarConfiguracao(usuarioAtualId)

            val vozInicial = ConfiguracoesVoz(
                saudacaoAutomatica = configSaudacao?.saudacaoAtiva ?: true,
                respostasEmVoz = true,
                volume = configSaudacao?.volumeVoz ?: 80,
                velocidadeFala = configSaudacao?.velocidadeFala?.toFloat() ?: 1f,
                lerMedicamentos = configSaudacao?.lerMedicamentos ?: true,
                lerAlertasEmergencia = configSaudacao?.lerAlertasEmergencia ?: true,
                lerCompromissos = configSaudacao?.lerCompromissos ?: false
            )

            ConfiguracoesVozScreen(
                configuracoesIniciais = vozInicial,
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navigate(AmparaRotas.PERFIL) },
                onSalvar = { novasVozConfigs ->
                    val agora = "2026-03-30T10:00:00Z"
                    val entity = ConfiguracaoSaudacaoEntity(
                        id = configSaudacao?.id ?: UUID.randomUUID().toString(),
                        usuarioId = usuarioAtualId,
                        saudacaoAtiva = novasVozConfigs.saudacaoAutomatica,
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
                    configuracaoViewModel.salvarConfiguracao(entity)
                    navController.popBackStack()
                }
            )
        }

        composable(AmparaRotas.EXCLUIR_CONTA) {
            val usuarioViewModel: UsuarioViewModel = hiltViewModel()
            val usuario by usuarioViewModel.usuarioState.collectAsState()

            usuarioViewModel.carregarUsuario(usuarioAtualId)

            ExcluirContaScreen(
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navigate(AmparaRotas.PERFIL) },
                onConfirmarExclusao = {
                    usuario?.let { u ->
                        val agora = "2026-03-30T10:00:00Z"
                        val excluido = u.copy(excluidoEm = agora)
                        usuarioViewModel.atualizarUsuario(excluido)
                    }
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
                onProfile = { navController.navigate(AmparaRotas.PERFIL) },
                onAcceptTerms = {
                    val agora = "2026-03-30T10:00:00Z"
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
