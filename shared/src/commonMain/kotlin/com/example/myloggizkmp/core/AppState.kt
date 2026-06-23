package com.example.myloggizkmp.core

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.myloggizkmp.core.i18n.AppLanguage
import com.example.myloggizkmp.core.theme.ThemeMode

class AppState {
    // Private mutable backing fields — no public setter generated, so no JVM clash
    // with the explicit setTheme / setLanguage methods below.
    private var _themeMode by mutableStateOf(ThemeMode.System)
    private var _language by mutableStateOf(AppLanguage.ENGLISH)

    val themeMode: ThemeMode get() = _themeMode
    val language: AppLanguage get() = _language

    fun cycleTheme() {
        _themeMode = when (_themeMode) {
            ThemeMode.System -> ThemeMode.Light
            ThemeMode.Light  -> ThemeMode.Dark
            ThemeMode.Dark   -> ThemeMode.System
        }
    }

    fun setTheme(mode: ThemeMode) {
        _themeMode = mode
    }

    fun setLanguage(lang: AppLanguage) {
        _language = lang
    }
}

val LocalAppState = compositionLocalOf<AppState> { error("No AppState provided") }
