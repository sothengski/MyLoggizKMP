package com.example.myloggizkmp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.myloggizkmp.core.config.AppConfig
import com.example.myloggizkmp.core.navigation.DeepLinks
import com.example.myloggizkmp.core.navigation.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AppConfig.environment = BuildConfig.ENV
        AppConfig.apiBaseUrl  = BuildConfig.API_BASE_URL
        AppConfig.apiKey      = BuildConfig.API_KEY
        setContent {
            App(initialScreen = intent.toScreen())
        }
    }

    // Re-deliver a deep link while the app is already running
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        setContent {
            App(initialScreen = intent.toScreen())
        }
    }

    private fun Intent.toScreen(): Screen {
        val uri = data ?: return Screen.Splash
        if (uri.scheme != DeepLinks.SCHEME) return Screen.Splash
        return when (uri.host) {
            DeepLinks.HOST_LOGIN -> Screen.Login
            DeepLinks.HOST_HOME -> Screen.Home
            else -> Screen.Splash
        }
    }
}
