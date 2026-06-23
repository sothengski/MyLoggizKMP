package com.example.myloggizkmp.core.navigation

sealed class Screen {
    data object Splash : Screen()
    data object Login : Screen()
    data object Home : Screen()
}

// Deep-link URI scheme: myloggiz://<host>
// Examples:
//   myloggiz://login  → LoginScreen
//   myloggiz://home   → HomeScreen
object DeepLinks {
    const val SCHEME = "myloggiz"
    const val HOST_LOGIN = "login"
    const val HOST_HOME = "home"
}
