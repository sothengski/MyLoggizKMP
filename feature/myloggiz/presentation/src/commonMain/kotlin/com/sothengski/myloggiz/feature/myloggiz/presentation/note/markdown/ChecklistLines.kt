package com.sothengski.myloggiz.feature.myloggiz.presentation.note.markdown

/**
 * A GFM task item's start: optional `>` quote markers and indentation, a list
 * marker (`-`, `*`, `+`, `1.`, `1)`), spaces, then the box. Group 1 is
 * everything before the box's mark.
 */
private val TaskItemStart = Regex("""^((?:[ \t]*>)*[ \t]*(?:[-*+]|\d{1,9}[.)])[ \t]+\[)[ xX]\]""")

/**
 * Rewrites the checkbox on 0-based [line] of [body] to `[x]` when [checked],
 * otherwise `[ ]`, leaving every other character (including `\r\n` line
 * endings) as it was. Returns `null` when [line] doesn't exist or holds no
 * checklist item, so the caller can ignore the tap.
 *
 * The line comes from `ChecklistEntry.line`, which counts `\n` the same way.
 */
fun toggleChecklistLine(body: String, line: Int, checked: Boolean): String? {
    if (line < 0) return null
    var lineStart = 0
    repeat(line) {
        val next = body.indexOf('\n', lineStart)
        if (next < 0) return null
        lineStart = next + 1
    }
    val lineEnd = body.indexOf('\n', lineStart).let { if (it < 0) body.length else it }
    val match = TaskItemStart.find(body.substring(lineStart, lineEnd)) ?: return null
    val markIndex = lineStart + match.groupValues[1].length
    val mark = if (checked) 'x' else ' '
    return body.substring(0, markIndex) + mark + body.substring(markIndex + 1)
}

/**
 * The short form of a link used in "Opening ‹host› in your browser": the URL
 * without `http://` or `https://` and without one trailing `/`, as in the
 * prototype. Other URLs (such as `mailto:`) are shown as they are.
 */
fun linkHostLabel(url: String): String {
    val withoutScheme = when {
        url.startsWith("https://", ignoreCase = true) -> url.substring("https://".length)
        url.startsWith("http://", ignoreCase = true) -> url.substring("http://".length)
        else -> url
    }
    return withoutScheme.removeSuffix("/").ifEmpty { url }
}
