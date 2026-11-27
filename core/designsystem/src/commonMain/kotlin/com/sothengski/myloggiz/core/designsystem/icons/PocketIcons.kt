package com.sothengski.myloggiz.core.designsystem.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Pocket's line icons (design Icon component, pocket.js → ICONS) as [ImageVector]s:
 * 24dp grid, round caps and joins, no fills (dots excepted). Tint them with
 * `Icon(tint = …)`; the vectors are drawn in a placeholder colour.
 *
 * Stroke width depends on the size an icon is shown at, so there are three sets:
 * - [PocketIcons] (stroke 1.8): 24dp default and 20dp inside buttons, fields, snackbars
 * - [PocketIcons.Small] (stroke 2): 16dp in chips and tiles
 * - [PocketIcons.Large] (stroke 1.6): 40dp in empty states
 */
object PocketIcons : PocketIconSet(strokeWidth = 1.8f) {
    /** 16dp icons: chips and tiles. */
    val Small: PocketIconSet = PocketIconSet(strokeWidth = 2f)

    /** 40dp icons: empty states. */
    val Large: PocketIconSet = PocketIconSet(strokeWidth = 1.6f)
}

/** One Pocket icon set drawn with a single stroke width. */
open class PocketIconSet internal constructor(private val strokeWidth: Float) {

    val Search: ImageVector by icon("search") {
        circle(11f, 11f, 6.5f)
        stroke("M20 20l-4.2-4.2")
    }

    val Import: ImageVector by icon("import") {
        stroke("M12 4v10.5M7.5 10l4.5 4.5 4.5-4.5M5 19.5h14")
    }

    /** New note, Edit. */
    val Pencil: ImageVector by icon("pencil") {
        stroke("M4 20h4L19 9l-4-4L4 16z")
        stroke("M13.5 6.5l4 4")
    }

    /** Preview. */
    val Eye: ImageVector by icon("eye") {
        stroke("M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12z")
        circle(12f, 12f, 3f)
    }

    /** Pin, pinned. */
    val Pin: ImageVector by icon("pin") {
        stroke("M9 3.5h6l-0.8 6.2L17.5 13h-11l3.3-3.3z")
        stroke("M12 13v7.5")
    }

    val Unpin: ImageVector by icon("unpin") {
        stroke("M9 3.5h6l-0.8 6.2L17.5 13h-11l3.3-3.3z")
        stroke("M12 13v7.5M3.5 3.5l17 17")
    }

    /** More actions. */
    val More: ImageVector by icon("more") {
        dot(12f, 5.5f, 1.3f)
        dot(12f, 12f, 1.3f)
        dot(12f, 18.5f, 1.3f)
    }

    /** Back on iOS: a chevron. Prefer [Back], which follows the platform. */
    val BackIos: ImageVector by icon("back_ios") {
        stroke("M15 5l-7 7 7 7")
    }

    /** Back on Android: an arrow. Prefer [Back], which follows the platform. */
    val BackAndroid: ImageVector by icon("back_android") {
        stroke("M20 12H5M11 6l-6 6 6 6")
    }

    /** Back for the current platform: chevron on iOS, arrow on Android. */
    val Back: ImageVector
        get() = if (platformUsesChevronBack) BackIos else BackAndroid

    /** Clear. */
    val Close: ImageVector by icon("close") {
        stroke("M6 6l12 12M18 6L6 18")
    }

    /** Export .md. */
    val Export: ImageVector by icon("export") {
        stroke("M12 15V4M7.5 8.5L12 4l4.5 4.5M5 13.5V19.5h14v-6")
    }

    /** Delete. */
    val Trash: ImageVector by icon("trash") {
        stroke("M4 7h16M9.5 7V4.5h5V7M6.5 7l1 13h9l1-13")
    }

    /** Checked. */
    val Check: ImageVector by icon("check") {
        stroke("M5 12.5l4.5 4.5L19 7.5")
    }

    /** Saved, success. */
    val CheckCircle: ImageVector by icon("check_circle") {
        circle(12f, 12f, 8.5f)
        stroke("M8.3 12.3l2.6 2.6 4.9-5")
    }

    /** Error. */
    val Alert: ImageVector by icon("alert") {
        circle(12f, 12f, 8.5f)
        stroke("M12 7.5v5.5")
        dot(12f, 16.3f, 0.6f)
    }

    /** Empty notes. */
    val Note: ImageVector by icon("note") {
        stroke("M6 3.5h8.5L19 8v12.5H6z")
        stroke("M14 3.5V8.5h5M9 12.5h7M9 16h5")
    }

    /** No results. */
    val SearchOff: ImageVector by icon("search_off") {
        circle(11f, 11f, 6.5f)
        stroke("M20 20l-4.2-4.2M8.5 8.5l5 5M13.5 8.5l-5 5")
    }

    /** Toolbar: Heading. */
    val Heading: ImageVector by icon("h") {
        stroke("M6 5v14M17 5v14M6 12h11")
    }

    /** Toolbar: Bold. Drawn with its own 2.1 stroke at every size, as in the design. */
    val Bold: ImageVector by icon("b") {
        stroke("M7 5h5.5a3.5 3.5 0 0 1 0 7H7zM7 12h6.5a3.5 3.5 0 0 1 0 7H7z", width = BOLD_STROKE)
    }

    /** Toolbar: Italic. */
    val Italic: ImageVector by icon("i") {
        stroke("M10.5 5h7M6.5 19h7M14 5l-4 14")
    }

    /** Toolbar: Bulleted list. */
    val BulletedList: ImageVector by icon("ul") {
        stroke("M10 6.5h10M10 12h10M10 17.5h10")
        dot(5f, 6.5f, 1.1f)
        dot(5f, 12f, 1.1f)
        dot(5f, 17.5f, 1.1f)
    }

    /** Toolbar: Checklist. */
    val Checklist: ImageVector by icon("task") {
        circle(6.5f, 7.5f, 3f)
        stroke("M4 16.5l1.8 1.8 3.2-3.3M13 7.5h7.5M13 16.5h7.5")
    }

    /** Toolbar: Quote. */
    val Quote: ImageVector by icon("quote") {
        stroke("M5 5v14M9.5 8h10M9.5 12h10M9.5 16h6.5")
    }

    /** Toolbar: Code block. */
    val Code: ImageVector by icon("code") {
        stroke("M9 7.5L4.5 12 9 16.5M15 7.5l4.5 4.5-4.5 4.5")
    }

    /** Toolbar: Link. */
    val Link: ImageVector by icon("link") {
        stroke("M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1")
        stroke("M14 10a4 4 0 0 0-5.7 0l-3 3a4 4 0 0 0 5.7 5.7l1-1")
    }

    /** Theme toggle while the app is dark: tap to switch to light. */
    val Sun: ImageVector by icon("sun") {
        circle(12f, 12f, 4f)
        stroke("M12 3v2M12 19v2M3 12h2M19 12h2M5.6 5.6L7 7M17 17l1.4 1.4M5.6 18.4L7 17M17 7l1.4-1.4")
    }

    /** Theme toggle while the app is light: tap to switch to dark. */
    val Moon: ImageVector by icon("moon") {
        stroke("M20 13.2A8 8 0 1 1 10.8 4a7 7 0 0 0 9.2 9.2z")
    }

    private fun icon(name: String, draw: IconDrawScope.() -> Unit): Lazy<ImageVector> = lazy {
        val builder = ImageVector.Builder(
            name = "Pocket.$name.$strokeWidth",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        )
        IconDrawScope(builder, strokeWidth).draw()
        builder.build()
    }

    private companion object {
        const val BOLD_STROKE = 2.1f
    }
}

/** Placeholder paint; `Icon` replaces it with its tint (the design's currentColor). */
private val IconPaint = SolidColor(Color.Black)

private class IconDrawScope(
    private val builder: ImageVector.Builder,
    private val strokeWidth: Float,
) {
    /** A stroked SVG path. */
    fun stroke(pathData: String, width: Float = strokeWidth) {
        strokeNodes(addPathNodes(pathData), width)
    }

    /** A stroked SVG `<circle>`. */
    fun circle(cx: Float, cy: Float, r: Float) {
        strokeNodes(circleNodes(cx, cy, r), strokeWidth)
    }

    /** A filled dot: SVG `<circle fill="currentColor">`, which keeps the inherited stroke too. */
    fun dot(cx: Float, cy: Float, r: Float) {
        builder.addPath(
            pathData = circleNodes(cx, cy, r),
            fill = IconPaint,
            stroke = IconPaint,
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }

    private fun strokeNodes(nodes: List<PathNode>, width: Float) {
        builder.addPath(
            pathData = nodes,
            fill = null,
            stroke = IconPaint,
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }

    private fun circleNodes(cx: Float, cy: Float, r: Float): List<PathNode> = PathBuilder()
        .moveTo(cx - r, cy)
        .arcToRelative(r, r, 0f, isMoreThanHalf = true, isPositiveArc = false, dx1 = r * 2, dy1 = 0f)
        .arcToRelative(r, r, 0f, isMoreThanHalf = true, isPositiveArc = false, dx1 = -r * 2, dy1 = 0f)
        .close()
        .nodes
}
