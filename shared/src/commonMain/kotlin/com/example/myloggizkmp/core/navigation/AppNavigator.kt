package com.example.myloggizkmp.core.navigation

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AppNavigator(initialScreen: Screen = Screen.Splash) {
    private val backStack = mutableStateListOf<Screen>()

    var currentScreen by mutableStateOf(initialScreen)
        private set

    fun navigateTo(screen: Screen) {
        backStack.add(currentScreen)
        currentScreen = screen
    }

    fun navigateAndClear(screen: Screen) {
        backStack.clear()
        currentScreen = screen
    }

    fun goBack(): Boolean {
        if (backStack.isEmpty()) return false
        currentScreen = backStack.removeLast()
        return true
    }

    fun canGoBack(): Boolean = backStack.isNotEmpty()
}

val LocalNavigator = compositionLocalOf<AppNavigator> { error("No AppNavigator provided") }
