package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CscViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {
    
    private val viewModel: CscViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    val currentScreen by viewModel.currentScreen.collectAsState()
                    
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentScreen) {
                            is Screen.Splash -> SplashScreen(viewModel = viewModel)
                            is Screen.Login -> AuthScreen(viewModel = viewModel, isRegisterMode = false)
                            is Screen.Register -> AuthScreen(viewModel = viewModel, isRegisterMode = true)
                            is Screen.AdminHome -> AdminScreen(viewModel = viewModel)
                            is Screen.CustomerHome -> CustomerScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
