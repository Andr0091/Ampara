package com.example.ampara.ui.screens.core

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ampara.R
import com.example.ampara.ui.theme.backgroundLight
import com.example.ampara.ui.theme.onPrimaryLight
import com.example.ampara.ui.theme.primaryLight
import com.example.ampara.ui.theme.textPrimaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Home")},
                modifier = Modifier.padding(horizontal = 0.dp),

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = primaryLight,
                    titleContentColor = textPrimaryLight,
                    navigationIconContentColor = primaryLight,
                    actionIconContentColor = onPrimaryLight
                ),

                actions = {
                    IconButton(onClick = {}) {
                        Icon(
                            modifier = Modifier.fillMaxSize(),
                            contentDescription = null,
                            painter = painterResource(R.drawable.account_circle_24dp_e3e3e3_fill0_wght400_grad0_opsz24)
                        )
                    }
                }
            )
        },

        bottomBar = {
            BottomAppBar(
                modifier = Modifier,
                containerColor = primaryLight,
            ) {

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
