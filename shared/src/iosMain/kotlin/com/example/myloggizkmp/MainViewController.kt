package com.example.myloggizkmp

import androidx.compose.ui.window.ComposeUIViewController
import com.example.myloggizkmp.core.navigation.DeepLinks
import com.example.myloggizkmp.core.navigation.Screen

// Default entry point used by iOSApp.swift
fun MainViewController() = ComposeUIViewController { App() }

// Deep-link entry point – call from Swift's scene(_:openURLContexts:) or
// application(_:open:options:) with the incoming URL string.
// Example Swift call:
//   if let url = url, MyLoggizkmpMainViewControllerKt.handleDeepLink(urlString: url.absoluteString) { ... }
fun MainViewControllerWithDeepLink(urlString: String) = ComposeUIViewController {
    App(initialScreen = urlString.toScreen())
}

private fun String.toScreen(): Screen {
    if (!startsWith("${DeepLinks.SCHEME}://")) return Screen.Splash
    val host = removePrefix("${DeepLinks.SCHEME}://").substringBefore("/").substringBefore("?")
    return when (host) {
        DeepLinks.HOST_LOGIN -> Screen.Login
        DeepLinks.HOST_HOME -> Screen.Home
        else -> Screen.Splash
    }
}
