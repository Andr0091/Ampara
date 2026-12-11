package com.example.ampara

import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ActivityScenario
import com.example.ampara.ui.navigation.AmparaRotas as Rota
import com.example.ampara.ui.navigation.iniciarFluxoDaSessao
import com.example.ampara.ui.navigation.navegarParaDestinoPrincipal
import com.example.ampara.ui.navigation.voltarAoLogin
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** NavController/Compose reais; não cria sessões, usuários ou chamadas remotas. */
class NavegacaoPilhaTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun abasAutenticacaoESubtelasSemDestinosDuplicados() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var nav: NavHostController
            scenario.onActivity { activity ->
                activity.setContent {
                    nav = rememberNavController()
                    NavHost(nav, startDestination = Rota.SPLASH) {
                        listOf(Rota.SPLASH, Rota.ONBOARDING, Rota.LOGIN, Rota.CADASTRO,
                            Rota.RECUPERAR_SENHA, Rota.HOME, Rota.HOME_APOIO, Rota.AGENDA,
                            Rota.PERFIL, Rota.DADOS_PESSOAIS, Rota.REDE_APOIO).forEach { rota ->
                            composable(rota) { Text(rota) }
                        }
                    }
                }
            }
            compose.waitForIdle()
            compose.runOnIdle {
                // Mesmo estado real após Splash removida: nenhum popUpTo deve depender dela.
                nav.navigate(Rota.ONBOARDING) { popUpTo(Rota.SPLASH) { inclusive = true } }
                nav.navigate(Rota.LOGIN)
                repeat(3) {
                    nav.navigate(Rota.RECUPERAR_SENHA)
                    nav.voltarAoLogin()
                    assertEquals(Rota.ONBOARDING, nav.previousBackStackEntry?.destination?.route)
                    nav.navigate(Rota.CADASTRO)
                    nav.voltarAoLogin()
                    assertEquals(Rota.LOGIN, nav.currentDestination?.route)
                    assertEquals(Rota.ONBOARDING, nav.previousBackStackEntry?.destination?.route)
                }
                nav.iniciarFluxoDaSessao(Rota.HOME)
                assertNull("Login/cadastro não podem permanecer atrás da Home", nav.previousBackStackEntry)
                repeat(4) {
                    nav.navegarParaDestinoPrincipal(Rota.AGENDA)
                    nav.navegarParaDestinoPrincipal(Rota.PERFIL)
                    assertEquals(Rota.HOME, nav.previousBackStackEntry?.destination?.route)
                    nav.navigate(Rota.DADOS_PESSOAIS)
                    assertTrue(nav.popBackStack())
                    assertEquals(Rota.PERFIL, nav.currentDestination?.route)
                }
                assertTrue(nav.popBackStack())
                assertEquals(Rota.HOME, nav.currentDestination?.route)
                assertNull(nav.previousBackStackEntry)
                nav.iniciarFluxoDaSessao(Rota.HOME_APOIO)
                repeat(3) {
                    nav.navegarParaDestinoPrincipal(Rota.REDE_APOIO)
                    nav.navegarParaDestinoPrincipal(Rota.PERFIL)
                    assertEquals(Rota.HOME_APOIO, nav.previousBackStackEntry?.destination?.route)
                }
                nav.navegarParaDestinoPrincipal(Rota.HOME_APOIO)
                assertNull(nav.previousBackStackEntry)
                nav.iniciarFluxoDaSessao(Rota.ONBOARDING)
                assertNull("Logout deve remover destinos privados", nav.previousBackStackEntry)
            }
        }
    }
}
