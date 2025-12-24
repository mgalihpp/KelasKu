package com.mgalihpp.kelasku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.mgalihpp.kelasku.data.repository.AuthState
import com.mgalihpp.kelasku.ui.navigation.NavGraph
import com.mgalihpp.kelasku.ui.navigation.Screen
import com.mgalihpp.kelasku.ui.theme.KelasKuTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            val isDarkMode by viewModel.isDarkMode.collectAsState()

            KelasKuTheme(darkTheme = isDarkMode ?: false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!uiState.isLoading) {
                        val navController = rememberNavController()
                        val startDestination = when {
                            !uiState.hasCompletedOnboarding -> Screen.Onboarding.route
                            uiState.authState !is AuthState.Authenticated -> Screen.Login.route
                            !uiState.hasSelectedClass -> Screen.ClassSelection.route
                            else -> Screen.Main.route
                        }

                        NavGraph(
                            navController = navController,
                            startDestination = startDestination
                        )
                    }
                }
            }
        }
    }
}