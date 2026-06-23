package com.example.myloggizkmp.ui.home.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myloggizkmp.core.LocalAppState
import com.example.myloggizkmp.core.i18n.AppLanguage
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.theme.ThemeMode
import com.example.myloggizkmp.ui.components.RadioPickerDialog
import com.example.myloggizkmp.ui.components.SettingsItem

@Composable
fun SettingScreen() {
    val appState = LocalAppState.current
    val strings = LocalStrings.current
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLangDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
    ) {
        SettingsItem(
            emoji = when (appState.themeMode) {
                ThemeMode.System -> "A"
                ThemeMode.Light  -> "☀"
                ThemeMode.Dark   -> "🌙"
            },
            title = strings.theme,
            subtitle = when (appState.themeMode) {
                ThemeMode.System -> strings.themeSystem
                ThemeMode.Light  -> strings.themeLight
                ThemeMode.Dark   -> strings.themeDark
            },
            onClick = { showThemeDialog = true },
            showDivider = true,
        )
        SettingsItem(
            emoji = "🌐",
            title = strings.language,
            subtitle = appState.language.displayName,
            onClick = { showLangDialog = true },
        )
    }

    if (showThemeDialog) {
        RadioPickerDialog(
            title = strings.theme,
            items = ThemeMode.entries,
            selected = appState.themeMode,
            label = { mode ->
                when (mode) {
                    ThemeMode.System -> strings.themeSystem
                    ThemeMode.Light  -> strings.themeLight
                    ThemeMode.Dark   -> strings.themeDark
                }
            },
            confirmLabel = strings.ok,
            onSelect = appState::setTheme,
            onDismiss = { showThemeDialog = false },
        )
    }

    if (showLangDialog) {
        RadioPickerDialog(
            title = strings.language,
            items = AppLanguage.entries,
            selected = appState.language,
            label = { it.displayName },
            confirmLabel = strings.ok,
            onSelect = appState::setLanguage,
            onDismiss = { showLangDialog = false },
        )
    }
}
