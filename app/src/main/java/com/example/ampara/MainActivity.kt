package com.example.ampara

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.example.ampara.ui.screens.PrivacyPolicyScreen
import com.example.ampara.ui.screens.SplashScreen
import com.example.ampara.ui.screens.auth.LoginScreen
import com.example.ampara.ui.screens.auth.RecoverPasswordScreen
import com.example.ampara.ui.screens.auth.RegisterScreen
import com.example.ampara.ui.screens.auth.onboarding.OnboardingScreen
import com.example.ampara.ui.screens.core.home.HomeScreen
import com.example.ampara.ui.screens.core.home.ReminderSummary
import com.example.ampara.ui.screens.ara.ConversaAraScreen
import com.example.ampara.ui.screens.lembretes.CreateReminderScreen
import com.example.ampara.ui.screens.lembretes.ConfirmReminderScreen
import com.example.ampara.ui.screens.core.planner.HistoryScreen
import com.example.ampara.ui.screens.core.planner.PlannerScreen
import com.example.ampara.ui.screens.core.planner.AgendaItem
import com.example.ampara.ui.screens.core.planner.HistoryItem
import com.example.ampara.ui.screens.network.InviteMemberScreen
import com.example.ampara.ui.screens.network.CodigoPareamentoScreen
import com.example.ampara.ui.screens.network.SupportNetworkScreen
import com.example.ampara.model.enums.MembroRede
import com.example.ampara.model.enums.PermissionLevel
import com.example.ampara.ui.screens.perfil.ExcluirContaScreen
import com.example.ampara.ui.screens.perfil.AcessibilidadeScreen
import com.example.ampara.ui.screens.profile.ProfileScreen
import com.example.ampara.ui.screens.profile.ConfiguracoesVozScreen
import com.example.ampara.model.Reminder
import com.example.ampara.model.ReminderStatus
import com.example.ampara.model.ReminderType
import com.example.ampara.ui.components.MainDestination
import com.example.ampara.ui.theme.AmparaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AmparaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        // 1. Splash
        composable("splash") {
            SplashScreen(navController = navController)
        }

        // 2-5. Fluxo de Autenticação
        navigation(startDestination = "login", route = "auth_graph") {
            composable("login") {
                LoginScreen(
                    onRegisterAccount = { navController.navigate("register") },
                    onForgotPassword = { navController.navigate("recover_password") },
                    onLoginSuccess = {
                        navController.navigate("home") {
                            popUpTo("auth_graph") { inclusive = true }
                        }
                    },
                    onLoginGoogle = {
                        navController.navigate("home") {
                            popUpTo("auth_graph") { inclusive = true }
                        }
                    }
                )
            }
            composable("register") {
                RegisterScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToLogin = { navController.navigate("login") }
                )
            }
            composable("recover_password") {
                RecoverPasswordScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToLogin = { navController.navigate("login") }
                )
            }
        }

        // 6. Onboarding
        composable("onboarding") {
            OnboardingScreen(
                onFinish = {
                    navController.navigate("home") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }

        // 7. Home
        composable("home") {
            HomeScreen(
                userName = "André",
                pendingReminders = listOf(
                    ReminderSummary("1", "Losartana 50mg", "14:00", ReminderType.MEDICAMENTO),
                    ReminderSummary("2", "Caminhada", "17:00", ReminderType.COMPROMISSO)
                ),
                onOpenAgenda = { navController.navigate("planner") },
                onOpenHistory = { navController.navigate("planner_history") },
                onOpenAra = { navController.navigate("ara") },
                onOpenProfile = { navController.navigate("profile") },
                onConfirmReminder = { _ -> navController.navigate("confirm_task") }
            )
        }

        // 8. Ara Conversation
        composable("ara") {
            ConversaAraScreen(onBack = { navController.popBackStack() })
        }

        // 9. Confirm Task
        composable("confirm_task") {
            ConfirmReminderScreen(
                reminder = Reminder(
                    "1", "Losartana", ReminderType.MEDICAMENTO, "14:00", "50mg", ReminderStatus.PENDENTE
                ),
                onDismiss = { navController.popBackStack() },
                onConfirm = { navController.popBackStack() },
                onRemindLater = { navController.popBackStack() }
            )
        }

        // 10. Create Task
        composable("create_task") {
            CreateReminderScreen(
                onBack = { navController.popBackStack() },
                onSave = { navController.popBackStack() }
            )
        }

        // 11. Planner History
        composable("planner_history") {
            HistoryScreen(
                items = listOf(
                    HistoryItem("1", "Vitamina C", "Ontem 08:00", ReminderType.MEDICAMENTO, ReminderStatus.CONCLUIDO),
                    HistoryItem("2", "Médico", "Segunda 10:00", ReminderType.COMPROMISSO, ReminderStatus.PERDIDO)
                ),
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navigate("profile") },
                onNavigate = { destination ->
                    when (destination) {
                        MainDestination.HOME -> navController.navigate("home")
                        MainDestination.PLANNER -> navController.navigate("planner")
                        MainDestination.ARA -> navController.navigate("ara")
                        MainDestination.SETTINGS -> navController.navigate("profile")
                    }
                }
            )
        }

        // 12. Planner (Agenda)
        composable("planner") {
            PlannerScreen(
                items = listOf(
                    AgendaItem("1", "Losartana 50mg", "08:00", ReminderType.MEDICAMENTO, ReminderStatus.CONCLUIDO),
                    AgendaItem("2", "Metformina", "12:30", ReminderType.MEDICAMENTO, ReminderStatus.ATRASADO),
                    AgendaItem("3", "Consulta cardiologista", "16:30", ReminderType.COMPROMISSO, ReminderStatus.PENDENTE)
                ),
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navigate("profile") },
                onCriarLembrete = { navController.navigate("create_task") },
                onAbrirLembrete = { /* TODO */ },
                onConfirmarLembrete = { _ -> navController.navigate("confirm_task") },
                onNavigate = { destination ->
                    when (destination) {
                        MainDestination.HOME -> navController.navigate("home")
                        MainDestination.PLANNER -> navController.navigate("planner")
                        MainDestination.ARA -> navController.navigate("ara")
                        MainDestination.SETTINGS -> navController.navigate("profile")
                    }
                }
            )
        }

        // 13. Profile
        composable("profile") {
            ProfileScreen(
                name = "André Silva",
                email = "andre@exemplo.com",
                onBack = { navController.popBackStack() },
                onPersonalData = { /* Mock */ },
                onAccessibility = { navController.navigate("accessibility") },
                onVoiceSettings = { navController.navigate("voice_settings") },
                onSupportNetwork = { navController.navigate("network") },
                onTerms = { navController.navigate("privacy_policy") },
                onSignOut = {
                    navController.navigate("auth_graph") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigate = { destination ->
                    when (destination) {
                        MainDestination.HOME -> navController.navigate("home")
                        MainDestination.PLANNER -> navController.navigate("planner")
                        MainDestination.ARA -> navController.navigate("ara")
                        MainDestination.SETTINGS -> navController.navigate("profile")
                    }
                }
            )
        }

        // 14. Accessibility
        composable("accessibility") {
            AcessibilidadeScreen(
                onBack = { navController.popBackStack() },
                onSalvar = { navController.popBackStack() }
            )
        }

        // 15. Voice Settings
        composable("voice_settings") {
            ConfiguracoesVozScreen(
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navigate("profile") },
                onSalvar = { navController.popBackStack() }
            )
        }

        // 16. Delete Account
        composable("delete_account") {
            ExcluirContaScreen(
                onBack = { navController.popBackStack() },
                onPerfil = { navController.navigate("profile") },
                onConfirmarExclusao = {
                    navController.navigate("auth_graph") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onCancelar = { navController.popBackStack() }
            )
        }

        // 17. Network (Rede de Apoio)
        composable("network") {
            SupportNetworkScreen(
                members = listOf(
                    MembroRede("1", "Maria Silva", PermissionLevel.CUIDADOR_PRINCIPAL),
                    MembroRede("2", "José Souza", PermissionLevel.NIVEL_1)
                ),
                onBack = { navController.popBackStack() },
                onProfile = { navController.navigate("profile") },
                onOpenMember = { /* Mock */ },
                onInviteMember = { navController.navigate("invite_network") },
                onNavigate = { destination ->
                    when (destination) {
                        MainDestination.HOME -> navController.navigate("home")
                        MainDestination.PLANNER -> navController.navigate("planner")
                        MainDestination.ARA -> navController.navigate("ara")
                        MainDestination.SETTINGS -> navController.navigate("profile")
                    }
                }
            )
        }

        // 18. Invite Network
        composable("invite_network") {
            InviteMemberScreen(
                onBack = { navController.popBackStack() },
                onProfile = { navController.navigate("profile") },
                onSendInvite = { _, _ -> navController.popBackStack() }
            )
        }

        // 19. Network Pairing
        composable("network_pairing") {
            CodigoPareamentoScreen(
                onBack = { navController.popBackStack() },
                onConfirmar = { _ -> navController.popBackStack() }
            )
        }

        // Privacy Policy (Extra)
        composable("privacy_policy") {
            PrivacyPolicyScreen(
                onBack = { navController.popBackStack() },
                onProfile = { navController.navigate("profile") },
                onAcceptTerms = { navController.popBackStack() }
            )
        }
    }
}
