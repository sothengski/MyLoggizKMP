package com.sothengski.myloggiz.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle

/**
 * The MyLoggiz Pocket theme. Light is primary; dark follows the system setting.
 *
 * Material 3 slots: `MaterialTheme.colorScheme`, `.typography`, `.shapes`.
 * Pocket extras: [MyLoggizTheme.colors] and [MyLoggizTheme.codeTextStyle].
 */
@Composable
fun MyLoggizTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PocketDarkColorScheme else PocketLightColorScheme
    val extraColors = if (darkTheme) PocketDarkExtraColors else PocketLightExtraColors
    val selectionColors = TextSelectionColors(
        handleColor = colorScheme.primary,
        backgroundColor = extraColors.selection,
    )
    CompositionLocalProvider(LocalMyLoggizColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = pocketTypography(),
            shapes = PocketMaterialShapes,
        ) {
            // Inside MaterialTheme: it provides its own selection colours (primary 40 %),
            // which would otherwise replace Pocket's c-selection.
            CompositionLocalProvider(LocalTextSelectionColors provides selectionColors, content = content)
        }
    }
}

object MyLoggizTheme {
    /** Pocket colours without a Material 3 slot (pinned tiles, inverse error, …). */
    val colors: MyLoggizColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMyLoggizColors.current

    /** The `code` text style (JetBrains Mono 400 13/20). */
    val codeTextStyle: TextStyle
        @Composable
        get() = pocketCodeTextStyle()
}
