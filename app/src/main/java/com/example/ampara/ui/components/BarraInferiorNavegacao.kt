package com.example.ampara.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.ampara.R
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.surfaceLight
import com.example.ampara.ui.theme.textSecondaryLight

enum class MainDestination { HOME, PLANNER, ARA, SETTINGS }

@Composable
fun BottomNavBar(
    currentDestination: MainDestination,
    onNavigate: (MainDestination) -> Unit,
) {
    NavigationBar(containerColor = surfaceLight) {

        ItemNav(
            label = "Home",
            iconId = R.drawable.home,
            destination = MainDestination.HOME,
            currentDestination = currentDestination,
            onNavigate = onNavigate
        )

        ItemNav(
            label = "Agenda",
            iconId = R.drawable.calendar_month,
            destination = MainDestination.PLANNER,
            currentDestination = currentDestination,
            onNavigate = onNavigate
        )

        ItemNav(
            label = "Ara",
            iconId = R.drawable.mic,
            destination = MainDestination.ARA,
            currentDestination = currentDestination,
            onNavigate = onNavigate
        )

        ItemNav(
            label = "Configurações",
            iconId = R.drawable.settings,
            destination = MainDestination.SETTINGS,
            currentDestination = currentDestination,
            onNavigate = onNavigate
        )
    }
}

@Composable
private fun RowScope.ItemNav(
    label: String,
    iconId: Int,
    destination: MainDestination,
    currentDestination: MainDestination,
    onNavigate: (MainDestination) -> Unit,
) {
    NavigationBarItem(
        selected = destination == currentDestination,
        onClick = { onNavigate(destination) },
        icon = {
            Icon(painter = painterResource(id = iconId), contentDescription = label)
        },
        label = { Text(label) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = onPrimaryLight,
            selectedTextColor = primaryLight,
            indicatorColor = primaryLight,
            unselectedIconColor = textSecondaryLight,
            unselectedTextColor = textSecondaryLight
        )
    )
}

@Preview
@Composable
private fun BottomNavBarPreview() {
    BottomNavBar(
        currentDestination = MainDestination.HOME,
        onNavigate = {}
    )
}
