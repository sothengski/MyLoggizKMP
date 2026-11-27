package com.sothengski.myloggiz.feature.search.domain

import kotlin.time.Instant

/** A note as search sees it: [text] is the note's words with the Markdown already stripped. */
data class SearchableNote(
    val id: Long,
    val title: String,
    val text: String,
    val editedAt: Instant,
)

/**
 * One result: the note's [title] and a [snippet] of its text, with every
 * match as a char range (end inclusive) into each.
 */
data class SearchHit(
    val noteId: Long,
    val title: String,
    val titleMatches: List<IntRange>,
    val snippet: String,
    val snippetMatches: List<IntRange>,
)

/** Notes whose title matches ([inTitles]) and the rest whose text matches ([inText]). */
data class SearchResults(
    val inTitles: List<SearchHit>,
    val inText: List<SearchHit>,
) {
    val isEmpty: Boolean get() = inTitles.isEmpty() && inText.isEmpty()
}

/**
 * The notes that contain [query] (trimmed, as one phrase, ignoring case),
 * as in the design:
 *
 * - a note whose title matches is listed under [SearchResults.inTitles], even
 *   if its text matches too; otherwise it is under [SearchResults.inText];
 * - each group is sorted by last edited (newest first, then by id), ignoring pins;
 * - the snippet starts up to 30 chars before the first match in the text and
 *   runs 70 chars past it, with `…` where it was cut; for a title-only match
 *   it is the start of the text (96 chars);
 * - every match in the title and the snippet is returned for highlighting.
 *
 * Case is compared one char at a time, so match positions line up with the
 * text as shown. A blank query finds nothing.
 */
fun searchNotes(notes: List<SearchableNote>, query: String): SearchResults {
    val phrase = query.trim()
    if (phrase.isEmpty()) return SearchResults(emptyList(), emptyList())

    val inTitles = mutableListOf<Pair<SearchableNote, SearchHit>>()
    val inText = mutableListOf<Pair<SearchableNote, SearchHit>>()
    notes.forEach { note ->
        val titleMatches = matchRanges(note.title, phrase)
        val firstTextMatch = note.text.indexOf(phrase, ignoreCase = true)
        if (titleMatches.isEmpty() && firstTextMatch < 0) return@forEach

        val snippet = snippet(note.text, phrase, firstTextMatch)
        val hit = SearchHit(note.id, note.title, titleMatches, snippet.text, snippet.matches)
        (if (titleMatches.isNotEmpty()) inTitles else inText) += note to hit
    }
    return SearchResults(inTitles.newestFirst(), inText.newestFirst())
}

private fun List<Pair<SearchableNote, SearchHit>>.newestFirst(): List<SearchHit> =
    sortedWith(compareByDescending<Pair<SearchableNote, SearchHit>> { it.first.editedAt }.thenByDescending { it.first.id })
        .map { it.second }

/** Every non-overlapping occurrence of [query] in [text], ignoring case, as end-inclusive ranges. */
internal fun matchRanges(text: String, query: String): List<IntRange> {
    if (query.isEmpty()) return emptyList()
    val ranges = mutableListOf<IntRange>()
    var from = 0
    while (true) {
        val index = text.indexOf(query, from, ignoreCase = true)
        if (index < 0) break
        ranges += index until index + query.length
        from = index + query.length
    }
    return ranges
}

internal data class Snippet(val text: String, val matches: List<IntRange>)

/**
 * The part of [text] shown under a result. [firstMatch] is the first match
 * of [query] in [text], or `-1` when only the title matched. Cuts never fall
 * inside a character (an emoji, or a letter with its marks).
 */
internal fun snippet(text: String, query: String, firstMatch: Int): Snippet {
    if (firstMatch < 0) {
        val end = clusterEnd(text, minOf(text.length, TITLE_ONLY_LENGTH))
        val suffix = if (end < text.length) ELLIPSIS else ""
        return Snippet(text.substring(0, end) + suffix, emptyList())
    }
    val start = clusterStart(text, maxOf(0, firstMatch - CHARS_BEFORE_MATCH))
    val end = clusterEnd(text, minOf(text.length, firstMatch + query.length + CHARS_AFTER_MATCH))
    val window = text.substring(start, end)
    val prefix = if (start > 0) ELLIPSIS else ""
    val suffix = if (end < text.length) ELLIPSIS else ""
    val matches = matchRanges(window, query).map { (it.first + prefix.length)..(it.last + prefix.length) }
    return Snippet(prefix + window + suffix, matches)
}

/** Moves a start cut back until it falls between two whole characters. */
private fun clusterStart(text: String, index: Int): Int {
    var cut = index
    while (cut > 0 && continuesCluster(text, cut)) cut--
    return cut
}

/** Moves an end cut forward until it falls between two whole characters. */
private fun clusterEnd(text: String, index: Int): Int {
    var cut = index
    while (cut < text.length && continuesCluster(text, cut)) cut++
    return cut
}

/**
 * Whether the char at [index] belongs to the character before it: the second
 * half of a surrogate pair, a combining mark (accents, Khmer and Thai vowel
 * signs, variation selectors), a joiner (zero-width joiner, Khmer coeng) or
 * what follows one, or an emoji skin tone or tag.
 */
private fun continuesCluster(text: String, index: Int): Boolean {
    if (index <= 0 || index >= text.length) return false
    val char = text[index]
    val previous = text[index - 1]
    return when {
        char.isLowSurrogate() && previous.isHighSurrogate() -> true
        char == ZERO_WIDTH_JOINER || previous == ZERO_WIDTH_JOINER || previous == KHMER_COENG -> true
        char.category in MARK_CATEGORIES -> true
        char.isHighSurrogate() && index + 1 < text.length -> isEmojiModifier(char, text[index + 1])
        else -> false
    }
}

/** Skin tones (U+1F3FB–U+1F3FF) and tag characters (U+E0020–U+E007F), which attach to the emoji before them. */
private fun isEmojiModifier(high: Char, low: Char): Boolean =
    (high == '\uD83C' && low in '\uDFFB'..'\uDFFF') || (high == '\uDB40' && low in '\uDC20'..'\uDC7F')

private val MARK_CATEGORIES = setOf(
    CharCategory.NON_SPACING_MARK,
    CharCategory.COMBINING_SPACING_MARK,
    CharCategory.ENCLOSING_MARK,
)

private const val ZERO_WIDTH_JOINER = '\u200D'
private const val ELLIPSIS = "…"
private const val CHARS_BEFORE_MATCH = 30
private const val CHARS_AFTER_MATCH = 70
private const val TITLE_ONLY_LENGTH = 96

/** Joins the next consonant to the one before it as a subscript (ស + ្ + អ → ស្អ). */
private const val KHMER_COENG = '្'
