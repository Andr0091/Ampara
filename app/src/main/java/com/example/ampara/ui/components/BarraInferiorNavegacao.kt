package com.example.ampara.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.ui.theme.FontScale
import com.example.ampara.ui.theme.amparaTypography

enum class MainDestination { HOME, PLANNER, ARA, SETTINGS }

@Composable
fun BottomNavBar(
    currentDestination: MainDestination,
    onNavigate: (MainDestination) -> Unit,
    isApoiador: Boolean = false,
) {
    // A grade só é usada quando a fonte interna do Ampara está em EXTRA_GRANDE.
    val tamanhoExtraGrande = amparaTypography(FontScale.EXTRA_GRANDE).labelMedium.fontSize
    val usarGrade = MaterialTheme.typography.labelMedium.fontSize >= tamanhoExtraGrande
    // No tamanho MEDIO ou GRANDE, "Configurações" precisa de duas linhas no celular.
    val fonteMediaOuGrande = MaterialTheme.typography.labelMedium.fontSize >=
            amparaTypography(FontScale.MEDIO).labelMedium.fontSize

    if (isApoiador) {
        NavigationBar(modifier = Modifier.navigationBarsPadding(), containerColor = MaterialTheme.colorScheme.surface) {
            ItemNav("Início", R.drawable.home, MainDestination.HOME, currentDestination, onNavigate)
            ItemNav("Rede de Apoio", R.drawable.group, MainDestination.ARA, currentDestination, onNavigate, quebrarLabel = true)
            ItemNav("Configurações", R.drawable.settings, MainDestination.SETTINGS, currentDestination, onNavigate, quebrarLabel = true)
        }
        return
    }
    Box(modifier = Modifier.fillMaxWidth()) {
        if (usarGrade) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding()
            ) {
                Row(modifier = Modifier.fillMaxWidth().height(72.dp)) {
                    ItemNav("Início", R.drawable.home, MainDestination.HOME, currentDestination, onNavigate)
                    ItemNav("Agenda", R.drawable.calendar_month, MainDestination.PLANNER, currentDestination, onNavigate)
                }
                Row(modifier = Modifier.fillMaxWidth().height(72.dp)) {
                    ItemNav("Ara", R.drawable.mic, MainDestination.ARA, currentDestination, onNavigate)
                    ItemNav("Configurações", R.drawable.settings, MainDestination.SETTINGS, currentDestination, onNavigate)
                }
            }
        } else {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                ItemNav("Início", R.drawable.home, MainDestination.HOME, currentDestination, onNavigate)
                ItemNav("Agenda", R.drawable.calendar_month, MainDestination.PLANNER, currentDestination, onNavigate)
                ItemNav("Ara", R.drawable.mic, MainDestination.ARA, currentDestination, onNavigate)
                ItemNav(
                    "Configurações", R.drawable.settings, MainDestination.SETTINGS,
                    currentDestination, onNavigate, quebrarLabel = fonteMediaOuGrande
                )
            }
        }
    }
}

@Composable
private fun RowScope.ItemNav(
    label: String,
    iconId: Int,
    destination: MainDestination,
    currentDestination: MainDestination,
    onNavigate: (MainDestination) -> Unit,
    quebrarLabel: Boolean = false,
) {
    NavigationBarItem(
        selected = destination == currentDestination,
        onClick = { onNavigate(destination) },
        icon = {
            Icon(
                painter = painterResource(id = iconId),
                contentDescription = null
            )
        },
        label = {
            Text(
                // Permite quebrar o rótulo em até duas linhas, mantendo o texto original.
                text = label,
                style = if (quebrarLabel) {
                    MaterialTheme.typography.labelSmall.copy(
                        lineHeight = MaterialTheme.typography.labelSmall.fontSize * 1.1f
                    )
                } else {
                    MaterialTheme.typography.labelMedium
                },
                textAlign = TextAlign.Center,
                maxLines = if (quebrarLabel) 2 else 1,
                softWrap = quebrarLabel,
                overflow = TextOverflow.Ellipsis
            )
        },
        alwaysShowLabel = true,
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@Preview
@Composable
private fun BottomNavBarPreview() {
    BottomNavBar(currentDestination = MainDestination.HOME, onNavigate = {})
}