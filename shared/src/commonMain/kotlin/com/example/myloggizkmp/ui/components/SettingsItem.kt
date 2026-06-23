package com.example.myloggizkmp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Thin divider re-exported so SettingScreen imports one package only.
@Composable
fun HorizontalDividerItem() = HorizontalDivider()

// A single tappable row in a settings-style list.
// Set showDivider = true on every item except the last one.
@Composable
fun SettingsItem(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    showDivider: Boolean = false,
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        leadingContent = { Text(emoji, fontSize = 20.sp) },
        modifier = Modifier.clickable(onClick = onClick),
    )
    if (showDivider) {
        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
    }
}
