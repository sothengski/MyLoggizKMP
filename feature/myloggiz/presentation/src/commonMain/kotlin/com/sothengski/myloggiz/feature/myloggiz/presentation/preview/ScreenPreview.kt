package com.sothengski.myloggiz.feature.myloggiz.presentation.preview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.sothengski.myloggiz.core.designsystem.theme.MyLoggizTheme

/** The skills' large-font check: text at twice the default size. */
internal const val LargeFontScale = 2f

/** Wraps a screen preview in the Pocket theme, optionally dark or with a larger font. */
@Composable
internal fun ScreenPreview(
    darkTheme: Boolean = false,
    fontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
        MyLoggizTheme(darkTheme = darkTheme, content = content)
    }
}
