package com.sothengski.myloggiz.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/*
 * Pocket colour tokens (design/pocket/pocket.js → COLORS).
 *
 * Mapping to Material 3 follows the token table's "slot" column. Note that the
 * Pocket `c-surface` token is the M3 `surfaceContainerLowest` slot, so cards,
 * fields and toolbars read `colorScheme.surfaceContainerLowest`.
 *
 * Slots Pocket doesn't define (secondary, tertiary, the other surface
 * containers, error containers) are filled with the nearest Pocket token so
 * no Material baseline colour can leak into a component.
 */

// Light
private val LightBackground = Color(0xFFEEF6F7)
private val LightSurface = Color(0xFFFFFFFF)
private val LightSurfaceContainerHigh = Color(0xFFE1EDF1)
private val LightSurfaceContainerHighest = Color(0xFFFFFFFF)
private val LightOnSurface = Color(0xFF14232B)
private val LightOnSurfaceVariant = Color(0xFF50646E)
private val LightOutline = Color(0xFF7D909A)
private val LightOutlineVariant = Color(0xFFD6E3E8)
private val LightPrimary = Color(0xFF2B6A90)
private val LightOnPrimary = Color(0xFFFFFFFF)
private val LightPrimaryContainer = Color(0xFFD3E9F7)
private val LightOnPrimaryContainer = Color(0xFF0B3550)
private val LightError = Color(0xFFB3261E)
private val LightOnError = Color(0xFFFFFFFF)
private val LightInverseSurface = Color(0xFF26343C)
private val LightInverseOnSurface = Color(0xFFEBF3F6)
private val LightInversePrimary = Color(0xFF94CBEE)
private val LightInverseError = Color(0xFFF2B8B5)
private val LightPinPeach = Color(0xFFFFE2D1)
private val LightPinSage = Color(0xFFD6EFDD)
private val LightPinSky = Color(0xFFD3E9F7)
private val LightPinButter = Color(0xFFFCEFB8)
private val LightScrim = Color(0x52000000) // black 32 %
private val LightSelection = Color(0x3D2B6A90) // primary 24 %
private val LightDisabledContent = Color(0x6114232B) // onSurface 38 %
private val LightDisabledContainer = Color(0x1F14232B) // onSurface 12 %
private val LightShadow1 = Color(0x4715384F) // e-1 #15384F 28 %
private val LightShadow2 = Color(0x731E5578) // e-2 #1E5578 45 %
private val LightShadow3 = Color(0x59000000) // e-3 black 35 %

// Dark
private val DarkBackground = Color(0xFF0E171C)
private val DarkSurface = Color(0xFF17232A)
private val DarkSurfaceContainerHigh = Color(0xFF213039)
private val DarkSurfaceContainerHighest = Color(0xFF293A44)
private val DarkOnSurface = Color(0xFFE2EDF2)
private val DarkOnSurfaceVariant = Color(0xFFA3B6C0)
private val DarkOutline = Color(0xFF6F848F)
private val DarkOutlineVariant = Color(0xFF2A3A44)
private val DarkPrimary = Color(0xFF94CBEE)
private val DarkOnPrimary = Color(0xFF00344F)
private val DarkPrimaryContainer = Color(0xFF1D4B68)
private val DarkOnPrimaryContainer = Color(0xFFD3E9F7)
private val DarkError = Color(0xFFF2B8B5)
private val DarkOnError = Color(0xFF601410)
private val DarkInverseSurface = Color(0xFFE2EDF2)
private val DarkInverseOnSurface = Color(0xFF14232B)
private val DarkInversePrimary = Color(0xFF2B6A90)
private val DarkInverseError = Color(0xFFB3261E)
private val DarkPinPeach = Color(0xFF46302A)
private val DarkPinSage = Color(0xFF243D2D)
private val DarkPinSky = Color(0xFF22394A)
private val DarkPinButter = Color(0xFF433B1E)
private val DarkScrim = Color(0x80000000) // black 50 %
private val DarkSelection = Color(0x4D94CBEE) // primary 30 %
private val DarkDisabledContent = Color(0x61E2EDF2)
private val DarkDisabledContainer = Color(0x1FE2EDF2)
private val DarkShadow1 = Color(0x99000000) // black 60 %
private val DarkShadow2 = Color(0x99000000) // black 60 %
private val DarkShadow3 = Color(0xB3000000) // black 70 %

internal val PocketLightColorScheme: ColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    inversePrimary = LightInversePrimary,
    secondary = LightPrimary,
    onSecondary = LightOnPrimary,
    secondaryContainer = LightPrimaryContainer,
    onSecondaryContainer = LightOnPrimaryContainer,
    tertiary = LightPrimary,
    onTertiary = LightOnPrimary,
    tertiaryContainer = LightPrimaryContainer,
    onTertiaryContainer = LightOnPrimaryContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightBackground,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainerHigh,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceTint = LightPrimary,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightError,
    onErrorContainer = LightOnError,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    scrim = LightScrim,
    surfaceBright = LightSurface,
    surfaceDim = LightBackground,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
)

internal val PocketDarkColorScheme: ColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    inversePrimary = DarkInversePrimary,
    secondary = DarkPrimary,
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkPrimaryContainer,
    onSecondaryContainer = DarkOnPrimaryContainer,
    tertiary = DarkPrimary,
    onTertiary = DarkOnPrimary,
    tertiaryContainer = DarkPrimaryContainer,
    onTertiaryContainer = DarkOnPrimaryContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkBackground,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainerHigh,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceTint = DarkPrimary,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkError,
    onErrorContainer = DarkOnError,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    scrim = DarkScrim,
    surfaceBright = DarkSurface,
    surfaceDim = DarkBackground,
    surfaceContainerLowest = DarkSurface,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
)

internal val PocketLightExtraColors = MyLoggizColors(
    pinPeach = LightPinPeach,
    pinSage = LightPinSage,
    pinSky = LightPinSky,
    pinButter = LightPinButter,
    inverseError = LightInverseError,
    selection = LightSelection,
    disabledContent = LightDisabledContent,
    disabledContainer = LightDisabledContainer,
    shadow1 = LightShadow1,
    shadow2 = LightShadow2,
    shadow3 = LightShadow3,
)

internal val PocketDarkExtraColors = MyLoggizColors(
    pinPeach = DarkPinPeach,
    pinSage = DarkPinSage,
    pinSky = DarkPinSky,
    pinButter = DarkPinButter,
    inverseError = DarkInverseError,
    selection = DarkSelection,
    disabledContent = DarkDisabledContent,
    disabledContainer = DarkDisabledContainer,
    shadow1 = DarkShadow1,
    shadow2 = DarkShadow2,
    shadow3 = DarkShadow3,
)
