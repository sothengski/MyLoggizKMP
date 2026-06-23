package com.example.myloggizkmp.ui.home.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myloggizkmp.core.LocalAppState
import com.example.myloggizkmp.core.i18n.AppLanguage
import com.example.myloggizkmp.core.i18n.LocalStrings
import com.example.myloggizkmp.core.theme.ThemeMode
import com.example.myloggizkmp.ui.components.AppTextField
import com.example.myloggizkmp.ui.components.HorizontalDividerItem
import com.example.myloggizkmp.ui.components.RadioPickerDialog
import com.example.myloggizkmp.ui.components.SettingsItem

@Composable
fun SettingScreen(vm: SettingsViewModel) {
    val appState = LocalAppState.current
    val strings = LocalStrings.current
    val state by vm.state.collectAsState()
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLangDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // ── Profile card ─────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Avatar circle
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    val initials = state.user.name
                        .split(" ")
                        .mapNotNull { it.firstOrNull()?.toString() }
                        .take(2)
                        .joinToString("")
                        .ifBlank { "?" }
                    Text(initials, fontSize = 28.sp, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary)
                }
                Spacer(Modifier.height(10.dp))
                Text(state.user.name.ifBlank { "—" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(state.user.email.ifBlank { "—" }, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = { vm.dispatch(SettingsIntent.OpenEditProfile) }) {
                    Text(strings.editProfile)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── Appearance ────────────────────────────────────────
        Text(
            strings.appearance,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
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

    // ── Theme picker ─────────────────────────────────────────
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

    // ── Language picker ───────────────────────────────────────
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

    // ── Edit Profile dialog ───────────────────────────────────
    if (state.showEditProfile) {
        AlertDialog(
            onDismissRequest = { vm.dispatch(SettingsIntent.DismissEditProfile) },
            title = { Text(strings.editProfile) },
            text = {
                Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
                    AppTextField(
                        value = state.editName,
                        onValueChange = { vm.dispatch(SettingsIntent.UpdateEditName(it)) },
                        label = strings.name,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    AppTextField(
                        value = state.editEmail,
                        onValueChange = { vm.dispatch(SettingsIntent.UpdateEditEmail(it)) },
                        label = strings.email,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.dispatch(SettingsIntent.SaveProfile) }) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { vm.dispatch(SettingsIntent.DismissEditProfile) }) {
                    Text(strings.cancel)
                }
            },
        )
    }
}
