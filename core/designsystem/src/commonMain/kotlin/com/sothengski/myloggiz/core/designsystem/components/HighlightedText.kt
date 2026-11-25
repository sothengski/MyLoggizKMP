package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Text with rounded highlight marks behind [highlights] (char index ranges,
 * end inclusive), as the design's `<mark>`: [markColor] background with
 * `r-xs` corners and 2dp side padding, text in [markTextColor].
 * Ranges outside the text, or past the ellipsis, are ignored.
 */
@Composable
internal fun HighlightedText(
    text: String,
    highlights: List<IntRange>,
    style: TextStyle,
    color: Color,
    markColor: Color,
    markTextColor: Color,
    maxLines: Int,
    modifier: Modifier = Modifier,
) {
    val ranges = highlights.clampedTo(text.length)
    val annotated = buildAnnotatedString {
        append(text)
        ranges.forEach { range -> addStyle(SpanStyle(color = markTextColor), range.first, range.last + 1) }
    }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    BasicText(
        text = annotated,
        modifier = modifier.drawBehind {
            layout?.let { drawMarks(it, ranges, markColor) }
        },
        style = style.copy(color = color),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { layout = it },
    )
}

/** Keeps the part of each range that falls inside a text of [length]; drops the rest. */
internal fun List<IntRange>.clampedTo(length: Int): List<IntRange> = mapNotNull { range ->
    val start = range.first.coerceAtLeast(0)
    val end = range.last.coerceAtMost(length - 1)
    if (start <= end) start..end else null
}

private val MarkPadding = 2.dp
private val MarkRadius = 6.dp

private fun DrawScope.drawMarks(layout: TextLayoutResult, ranges: List<IntRange>, markColor: Color) {
    if (layout.lineCount == 0) return
    val visibleEnd = layout.getLineEnd(layout.lineCount - 1, visibleEnd = true)
    val padding = MarkPadding.toPx()
    val radius = CornerRadius(MarkRadius.toPx())
    ranges.forEach { range ->
        val end = minOf(range.last + 1, visibleEnd)
        if (range.first >= end) return@forEach
        // One rounded rect per line the mark spans.
        val byLine = (range.first until end).groupBy { layout.getLineForOffset(it) }
        byLine.values.forEach { offsets ->
            val box = offsets
                .map { layout.getBoundingBox(it) }
                .reduce { acc, rect -> acc.union(rect) }
            drawRoundRect(
                color = markColor,
                topLeft = Offset(box.left - padding, box.top),
                size = Size(box.width + padding * 2, box.height),
                cornerRadius = radius,
            )
        }
    }
}

private fun Rect.union(other: Rect): Rect = Rect(
    left = minOf(left, other.left),
    top = minOf(top, other.top),
    right = maxOf(right, other.right),
    bottom = maxOf(bottom, other.bottom),
)
