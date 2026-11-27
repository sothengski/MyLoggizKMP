package com.sothengski.myloggiz.core.designsystem.markdown

/** The bullet drawn before a bulleted item (MarkdownPreview README, nested lists). */
internal enum class BulletShape {
    /** Depth 1: filled disc. */
    Disc,

    /** Depth 2: ring. */
    Ring,

    /** Depth 3 and deeper: filled square. */
    Square,
}

/**
 * The bullet for a list at [depth] (1 = top level). Depth counts every list
 * the item sits in, whatever its kind, so a bullet under a numbered item is depth 2.
 */
internal fun bulletShape(depth: Int): BulletShape = when {
    depth <= 1 -> BulletShape.Disc
    depth == 2 -> BulletShape.Ring
    else -> BulletShape.Square
}

/**
 * The marker for item [number] of a numbered list at [depth]: `3.` at depth 1,
 * `c.` at depth 2, `iii.` at depth 3 and deeper. A number the style can't show
 * (below 1, or above 3999 in Roman numerals) falls back to digits, as browsers do.
 */
internal fun orderedMarker(number: Int, depth: Int): String {
    val label = when {
        depth <= 1 || number < 1 -> number.toString()
        depth == 2 -> alphabetic(number)
        number > MAX_ROMAN -> number.toString()
        else -> roman(number)
    }
    return "$label."
}

/** 1 → a, 26 → z, 27 → aa, 28 → ab (spreadsheet-column style, like CSS `lower-alpha`). */
private fun alphabetic(number: Int): String {
    val out = StringBuilder()
    var n = number
    while (n > 0) {
        val digit = (n - 1) % 26
        out.append('a' + digit)
        n = (n - 1) / 26
    }
    return out.reverse().toString()
}

private fun roman(number: Int): String {
    val out = StringBuilder()
    var n = number
    RomanNumerals.forEach { (value, symbol) ->
        while (n >= value) {
            out.append(symbol)
            n -= value
        }
    }
    return out.toString()
}

private const val MAX_ROMAN = 3999

private val RomanNumerals = listOf(
    1000 to "m", 900 to "cm", 500 to "d", 400 to "cd",
    100 to "c", 90 to "xc", 50 to "l", 40 to "xl",
    10 to "x", 9 to "ix", 5 to "v", 4 to "iv", 1 to "i",
)
