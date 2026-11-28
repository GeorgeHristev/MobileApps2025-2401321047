package com.example.mobileapps2025_2401321047

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mobileapps2025_2401321047.ui.navigation.FinanceAdvisorApp
import com.example.mobileapps2025_2401321047.ui.theme.FinanceAdvisorTheme

/** Entry point of the app. Hosts the whole Compose UI (bottom navigation + NavHost). */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinanceAdvisorTheme {
                FinanceAdvisorApp()
            }
        }
    }
}
