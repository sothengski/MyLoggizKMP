package com.sothengski.myloggiz.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Pocket colours that have no Material 3 `ColorScheme` slot.
 *
 * Provided once by [MyLoggizTheme] and read through `MyLoggizTheme.colors`.
 * This is the one agreed exception to "no custom CompositionLocals".
 */
@Immutable
class MyLoggizColors(
    /** c-pinPeach: pinned tile 1, 5, 9… */
    val pinPeach: Color,
    /** c-pinSage: pinned tile 2, 6…, and quote panels in notes. */
    val pinSage: Color,
    /** c-pinSky: pinned tile 3, 7… */
    val pinSky: Color,
    /** c-pinButter: pinned tile 4, 8… */
    val pinButter: Color,
    /** c-inverseError: snackbar icon when something failed. */
    val inverseError: Color,
    /** c-selection: selected text in the editor. */
    val selection: Color,
    /** c-disabledContent: text and icons of disabled controls. */
    val disabledContent: Color,
    /** c-disabledContainer: containers of disabled controls. */
    val disabledContainer: Color,
    /** Shadow colour of elevation e-1 (formatting toolbar). */
    val shadow1: Color,
    /** Shadow colour of elevation e-2 (New note). */
    val shadow2: Color,
    /** Shadow colour of elevation e-3 (menus, dialogs, snackbars). */
    val shadow3: Color,
) {
    /**
     * Tile colour for the pinned note at [pinPosition] (0-based, in pin order):
     * peach, sage, sky, butter, then repeat. Colour marks position only.
     */
    fun pinTile(pinPosition: Int): Color = when (pinPosition.mod(PIN_COLOR_COUNT)) {
        0 -> pinPeach
        1 -> pinSage
        2 -> pinSky
        else -> pinButter
    }

    private companion object {
        const val PIN_COLOR_COUNT = 4
    }
}

internal val LocalMyLoggizColors = staticCompositionLocalOf { PocketLightExtraColors }
