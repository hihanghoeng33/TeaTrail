package com.example.coffeebliss

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coffeebliss.ui.auth.AuthViewModel
import com.example.coffeebliss.ui.navigation.TeaTrailNavHost
import com.example.coffeebliss.ui.theme.TeaTrailTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeaTrailTheme {
                // Activity-scoped: survives navigation, holds the session.
                val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
                TeaTrailNavHost(authViewModel)
            }
        }
    }
}
