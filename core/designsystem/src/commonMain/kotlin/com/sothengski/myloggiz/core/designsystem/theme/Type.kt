package com.sothengski.myloggiz.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.bricolage_grotesque_bold
import com.sothengski.myloggiz.core.designsystem.generated.resources.bricolage_grotesque_semibold
import com.sothengski.myloggiz.core.designsystem.generated.resources.figtree_bold
import com.sothengski.myloggiz.core.designsystem.generated.resources.figtree_medium
import com.sothengski.myloggiz.core.designsystem.generated.resources.figtree_regular
import com.sothengski.myloggiz.core.designsystem.generated.resources.figtree_regular_italic
import com.sothengski.myloggiz.core.designsystem.generated.resources.figtree_semibold
import com.sothengski.myloggiz.core.designsystem.generated.resources.jetbrains_mono_regular
import org.jetbrains.compose.resources.Font

/* Pocket type scale (design/pocket/pocket.js → TYPE). Sizes in sp, tracking in px → sp. */

/** Display: screen and note titles, Markdown headings, dialog and empty-state titles. */
@Composable
private fun bricolageGrotesque(): FontFamily = FontFamily(
    Font(Res.font.bricolage_grotesque_semibold, FontWeight.SemiBold),
    Font(Res.font.bricolage_grotesque_bold, FontWeight.Bold),
)

/** Text: everything else. */
@Composable
private fun figtree(): FontFamily = FontFamily(
    Font(Res.font.figtree_regular, FontWeight.Normal),
    Font(Res.font.figtree_regular_italic, FontWeight.Normal, FontStyle.Italic),
    Font(Res.font.figtree_medium, FontWeight.Medium),
    Font(Res.font.figtree_semibold, FontWeight.SemiBold),
    Font(Res.font.figtree_bold, FontWeight.Bold),
)

/** Code: inline code and code blocks. */
@Composable
private fun jetBrainsMono(): FontFamily = FontFamily(
    Font(Res.font.jetbrains_mono_regular, FontWeight.Normal),
)

/** CSS-like line boxes: text centred in its line height, nothing trimmed. */
private val PocketLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun pocketStyle(
    family: FontFamily,
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    tracking: Double,
): TextStyle = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.sp,
    lineHeightStyle = PocketLineHeightStyle,
)

@Composable
internal fun pocketTypography(): Typography {
    val display = bricolageGrotesque()
    val text = figtree()
    return Typography(
        displaySmall = pocketStyle(display, FontWeight.Bold, 34, 40, -0.8),
        headlineMedium = pocketStyle(display, FontWeight.Bold, 30, 36, -0.6),
        headlineSmall = pocketStyle(display, FontWeight.Bold, 24, 30, -0.3),
        titleLarge = pocketStyle(display, FontWeight.SemiBold, 20, 26, -0.2),
        titleMedium = pocketStyle(display, FontWeight.SemiBold, 17, 22, -0.1),
        titleSmall = pocketStyle(text, FontWeight.SemiBold, 16, 22, 0.0),
        bodyLarge = pocketStyle(text, FontWeight.Normal, 17, 27, 0.0),
        bodyMedium = pocketStyle(text, FontWeight.Normal, 14, 20, 0.1),
        labelLarge = pocketStyle(text, FontWeight.SemiBold, 15, 20, 0.1),
        labelMedium = pocketStyle(text, FontWeight.SemiBold, 14, 18, 0.1),
        labelSmall = pocketStyle(text, FontWeight.Medium, 12, 16, 0.2),
    )
}

/** The `code` style: JetBrains Mono 400 13/20. Not a Material 3 slot. */
@Composable
internal fun pocketCodeTextStyle(): TextStyle =
    pocketStyle(jetBrainsMono(), FontWeight.Normal, 13, 20, 0.0)
