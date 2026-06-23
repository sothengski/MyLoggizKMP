package com.example.myloggizkmp.core.responsive

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

enum class WindowSizeClass { Compact, Medium, Expanded }

// Breakpoints: Material Design 3 adaptive layout guidelines
//   Compact  < 600 dp  → phone portrait
//   Medium   < 840 dp  → phone landscape, small tablet
//   Expanded >= 840 dp → tablet, desktop

@Composable
fun AdaptiveLayout(
    compact: @Composable () -> Unit,
    medium: @Composable () -> Unit = compact,
    expanded: @Composable () -> Unit = medium,
) {
    BoxWithConstraints {
        when {
            maxWidth < 600.dp -> compact()
            maxWidth < 840.dp -> medium()
            else -> expanded()
        }
    }
}
