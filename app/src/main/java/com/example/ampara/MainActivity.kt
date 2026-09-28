package com.example.ampara

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.ampara.ui.navigation.AmparaNavHost
import com.example.ampara.ui.theme.AmparaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AmparaTheme {
                AmparaNavHost()
            }
        }
    }
}
