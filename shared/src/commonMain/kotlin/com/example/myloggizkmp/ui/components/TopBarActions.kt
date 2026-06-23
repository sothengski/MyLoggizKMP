package com.example.myloggizkmp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.myloggizkmp.core.LocalAppState
import com.example.myloggizkmp.core.i18n.AppLanguage
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.theme.ThemeMode

// Placed inside TopAppBar's `actions` lambda (RowScope context).
// Uses no Icons import — avoids the material-icons-core transitive dependency issue in KMP.
@Composable
fun TopBarActions() {
    val appState = LocalAppState.current
    val strings = LocalStrings.current
    var showLangMenu by remember { mutableStateOf(false) }

    // Theme cycle: System(A) → Light(☀) → Dark(🌙) → System
    IconButton(onClick = appState::cycleTheme) {
        Text(
            text = when (appState.themeMode) {
                ThemeMode.System -> "A"
                ThemeMode.Light  -> "☀"
                ThemeMode.Dark   -> "🌙"
            },
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }

    // Language switcher
    Box {
        TextButton(onClick = { showLangMenu = true }) {
            Text("🌐 ${appState.language.displayName}")
        }
        DropdownMenu(
            expanded = showLangMenu,
            onDismissRequest = { showLangMenu = false },
        ) {
            AppLanguage.entries.forEach { lang ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (appState.language == lang)
                                "✓  ${lang.displayName}"
                            else
                                "    ${lang.displayName}",
                        )
                    },
                    onClick = {
                        appState.setLanguage(lang)
                        showLangMenu = false
                    },
                )
            }
        }
    }
}
