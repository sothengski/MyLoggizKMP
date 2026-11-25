package com.sothengski.myloggiz.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/** Pocket spacing, 4dp grid (pocket.js → SPACE). */
object PocketSpacing {
    val s1: Dp = 4.dp
    val s2: Dp = 8.dp
    val s3: Dp = 12.dp
    val s4: Dp = 16.dp
    val s5: Dp = 20.dp
    val s6: Dp = 24.dp
    val s8: Dp = 32.dp
    val s12: Dp = 48.dp
}

/** Pocket corner radii (pocket.js → RADIUS). */
object PocketShapes {
    /** r-xs 6: inline code, search highlight, link pressed. */
    val xs = RoundedCornerShape(6.dp)
    /** r-sm 12: toolbar buttons. */
    val sm = RoundedCornerShape(12.dp)
    /** r-md 16: checklist rows, code blocks, menus, snackbars. */
    val md = RoundedCornerShape(16.dp)
    /** r-lg 20: note cards, results, New note, toolbar, quotes. */
    val lg = RoundedCornerShape(20.dp)
    /** r-xl 24: pinned tiles. */
    val xl = RoundedCornerShape(24.dp)
    /** r-xxl 28: dialogs, empty-state art. */
    val xxl = RoundedCornerShape(28.dp)
    /** r-full: pills (buttons, icon buttons, toggle, search field, chips). */
    val full = CircleShape
}

internal val PocketMaterialShapes = Shapes(
    extraSmall = PocketShapes.xs,
    small = PocketShapes.sm,
    medium = PocketShapes.md,
    large = PocketShapes.lg,
    extraLarge = PocketShapes.xl,
)

/** Pocket sizes from the design README ("Spacing, radius, elevation, sizes"). */
object PocketSizes {
    val touchTarget: Dp = 48.dp
    val control: Dp = 44.dp
    val smallControl: Dp = 40.dp
    val fabHeight: Dp = 56.dp
    val searchFieldHeight: Dp = 52.dp
    val pinnedTileMinHeight: Dp = 156.dp
    val iconSmall: Dp = 16.dp
    val iconControl: Dp = 20.dp
    val icon: Dp = 24.dp
    val iconLarge: Dp = 40.dp
}

/**
 * Pocket elevation (pocket.js → ELEVATION), as CSS-style drop shadows:
 * offset y, blur, negative spread. The colour comes from `MyLoggizTheme.colors`
 * because light shadows are tinted blue and dark shadows are black.
 */
enum class PocketElevation(
    private val offsetY: Dp,
    private val blur: Dp,
    private val spread: Dp,
) {
    /** e-1: formatting toolbar. */
    Level1(offsetY = 2.dp, blur = 10.dp, spread = (-4).dp),
    /** e-2: New note button. */
    Level2(offsetY = 8.dp, blur = 18.dp, spread = (-6).dp),
    /** e-3: menus, dialogs, snackbars. */
    Level3(offsetY = 16.dp, blur = 36.dp, spread = (-10).dp),
    ;

    fun shadow(colors: MyLoggizColors): Shadow = Shadow(
        radius = blur,
        color = color(colors),
        spread = spread,
        offset = DpOffset(0.dp, offsetY),
    )

    private fun color(colors: MyLoggizColors): Color = when (this) {
        Level1 -> colors.shadow1
        Level2 -> colors.shadow2
        Level3 -> colors.shadow3
    }
}
