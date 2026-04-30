package com.deepseek.firstproject

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.deepseek.firstproject.navigation.AppNavHost
import com.deepseek.firstproject.navigation.ROUTE_LOGIN
import com.deepseek.firstproject.navigation.ROUTE_ONBOARDING
import com.deepseek.firstproject.ui.theme.FirstprojectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Check if onboarding has been completed
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val onboardingCompleted = sharedPref.getBoolean("onboarding_completed", false)
        
        // Determine start destination
        val startDestination = if (onboardingCompleted) ROUTE_LOGIN else ROUTE_ONBOARDING
        
        setContent {
            FirstprojectTheme {
                AppNavHost(startDestination = startDestination)
            }
        }
    }
}
