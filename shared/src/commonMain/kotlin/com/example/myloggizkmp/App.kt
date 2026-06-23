package com.example.myloggizkmp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.example.myloggizkmp.core.AppState
import com.example.myloggizkmp.core.LocalAppState
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.i18n.toStrings
import com.example.myloggizkmp.core.navigation.AppNavigator
import com.example.myloggizkmp.core.navigation.LocalNavigator
import com.example.myloggizkmp.core.navigation.Screen
import com.example.myloggizkmp.core.theme.AppTheme
import com.example.myloggizkmp.ui.auth.LoginScreen
import com.example.myloggizkmp.ui.home.HomeScreen
import com.example.myloggizkmp.ui.splash.SplashScreen

@Composable
fun App(initialScreen: Screen = Screen.Splash) {
    val appState = remember { AppState() }
    val navigator = remember { AppNavigator(initialScreen) }

    AppTheme(themeMode = appState.themeMode) {
        CompositionLocalProvider(
            LocalAppState provides appState,
            LocalNavigator provides navigator,
            LocalStrings provides appState.language.toStrings(),
        ) {
            when (navigator.currentScreen) {
                Screen.Splash -> SplashScreen()
                Screen.Login -> LoginScreen()
                Screen.Home -> HomeScreen()
            }
        }
    }
}
