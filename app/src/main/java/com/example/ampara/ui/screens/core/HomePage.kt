package com.example.ampara.ui.screens.core

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Home")},
                modifier = Modifier.padding(horizontal = 0.dp)
            )
        },

        bottomBar = {
            BottomAppBar(
                modifier = Modifier
            ) {
                Text(text = "Bottom")
            }
        }


    ) { innerPadding ->

        Column(modifier = Modifier.padding(innerPadding)) {

        }
    }
}

@Composable
@Preview
private fun HomePreview() {
    Home()
}
