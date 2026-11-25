package com.sothengski.myloggiz.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview

/** Wraps a design-system preview in the theme on `c-background` with padding. */
@Composable
internal fun PocketPreview(
    darkTheme: Boolean = false,
    fontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
        MyLoggizTheme(darkTheme = darkTheme) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(PocketSpacing.s4),
            ) {
                content()
            }
        }
    }
}

/** The skills' large-font check: text at twice the default size. */
internal const val LargeFontScale = 2f

@Composable
private fun ThemeSwatches() {
    val scheme = MaterialTheme.colorScheme
    val extra = MyLoggizTheme.colors
    val swatches: List<Pair<String, Color>> = listOf(
        "background" to scheme.background,
        "surface" to scheme.surfaceContainerLowest,
        "surfaceContainerHigh" to scheme.surfaceContainerHigh,
        "surfaceContainerHighest" to scheme.surfaceContainerHighest,
        "onSurface" to scheme.onSurface,
        "onSurfaceVariant" to scheme.onSurfaceVariant,
        "outline" to scheme.outline,
        "outlineVariant" to scheme.outlineVariant,
        "primary" to scheme.primary,
        "primaryContainer" to scheme.primaryContainer,
        "error" to scheme.error,
        "inverseSurface" to scheme.inverseSurface,
        "inversePrimary" to scheme.inversePrimary,
        "inverseError" to extra.inverseError,
        "pinPeach" to extra.pinPeach,
        "pinSage" to extra.pinSage,
        "pinSky" to extra.pinSky,
        "pinButter" to extra.pinButter,
    )
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s1)) {
        swatches.forEach { (name, color) ->
            Row(horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
                Box(Modifier.size(24.dp).background(color, PocketShapes.xs))
                Text(name, style = MaterialTheme.typography.labelSmall, color = scheme.onSurface)
            }
        }
    }
}

@Composable
private fun TypeScale() {
    val type = MaterialTheme.typography
    val color = MaterialTheme.colorScheme.onSurface
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
        Text("Notes", style = type.displaySmall, color = color)
        Text("Weekend checklist", style = type.headlineMedium, color = color)
        Text("Your notes stay here", style = type.headlineSmall, color = color)
        Text("Saturday", style = type.titleLarge, color = color)
        Text("Welcome to MyLoggiz", style = type.titleMedium, color = color)
        Text("Q4 planning call", style = type.titleSmall, color = color)
        Text("Tick items in Preview. The text changes too.", style = type.bodyLarge, color = color)
        Text("Owners for each launch need to be named by Friday.", style = type.bodyMedium, color = color)
        Text("New note", style = type.labelLarge, color = color)
        Text("Pinned", style = type.labelMedium, color = color)
        Text("35 min ago", style = type.labelSmall, color = color)
        Text("git reset --soft HEAD~1", style = MyLoggizTheme.codeTextStyle, color = color)
    }
}

@Preview(name = "Colours, light", heightDp = 640)
@Composable
private fun ColorsLightPreview() = PocketPreview { ThemeSwatches() }

@Preview(name = "Colours, dark", heightDp = 640)
@Composable
private fun ColorsDarkPreview() = PocketPreview(darkTheme = true) { ThemeSwatches() }

@Preview(name = "Type scale, light", widthDp = 400)
@Composable
private fun TypeLightPreview() = PocketPreview { TypeScale() }

@Preview(name = "Type scale, dark", widthDp = 400)
@Composable
private fun TypeDarkPreview() = PocketPreview(darkTheme = true) { TypeScale() }
