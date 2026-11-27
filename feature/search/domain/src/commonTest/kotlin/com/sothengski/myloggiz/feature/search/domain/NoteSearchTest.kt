package com.sothengski.myloggiz.feature.search.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import kotlin.test.Test
import kotlin.time.Instant

class NoteSearchTest {

    private fun note(id: Long, title: String = "", text: String = "", edited: Long = id) =
        SearchableNote(id = id, title = title, text = text, editedAt = Instant.fromEpochMilliseconds(edited))

    private fun SearchResults.titleIds() = inTitles.map { it.noteId }
    private fun SearchResults.textIds() = inText.map { it.noteId }

    /** Each range must cover exactly the query's chars (ignoring case) in [text]. */
    private fun assertRangesMatch(text: String, ranges: List<IntRange>, query: String) {
        ranges.forEach { range ->
            assertThat(text.substring(range.first, range.last + 1).equals(query, ignoreCase = true), name = "range $range in \"$text\"")
                .isTrue()
        }
    }

    @Test
    fun `blank queries find nothing`() {
        val notes = listOf(note(1, title = "Plan", text = "  spaces and\ttabs "))
        listOf("", "   ", "\t", "\n").forEach { query ->
            assertThat(searchNotes(notes, query).isEmpty, name = "query=\"$query\"").isTrue()
        }
    }

    @Test
    fun `the query is trimmed before matching`() {
        val results = searchNotes(listOf(note(1, title = "Q4 plan")), "  plan \n")

        assertThat(results.inTitles.single().titleMatches).containsExactly(3..6)
    }

    @Test
    fun `a title match is listed only under titles even when the text matches too`() {
        val notes = listOf(
            note(1, title = "Plan", text = "the plan"),
            note(2, title = "Shopping", text = "plan meals"),
            note(3, title = "Other", text = "nothing here"),
        )

        val results = searchNotes(notes, "plan")

        assertThat(results.titleIds()).containsExactly(1L)
        assertThat(results.textIds()).containsExactly(2L)
    }

    @Test
    fun `each group is newest first with the higher id first on a tie`() {
        val notes = listOf(
            note(1, title = "ideas", edited = 100),
            note(2, title = "ideas", edited = 300),
            note(3, title = "ideas", edited = 300),
            note(4, text = "ideas", edited = 50),
            note(5, text = "ideas", edited = 200),
        )

        val results = searchNotes(notes, "ideas")

        assertThat(results.titleIds()).containsExactly(3L, 2L, 1L)
        assertThat(results.textIds()).containsExactly(5L, 4L)
    }

    @Test
    fun `case is ignored beyond ascii`() {
        val cases = listOf(
            "ÉTÉ" to "Un été chaud",
            "σοφια" to "ΣΟΦΙΑ",
            "ПЛАН" to "мой план",
            "straße" to "STRAßE",
        )
        cases.forEach { (query, text) ->
            val hit = searchNotes(listOf(note(1, text = text)), query).inText.singleOrNull()
            assertThat(hit != null, name = "\"$query\" in \"$text\"").isTrue()
            assertRangesMatch(hit!!.snippet, hit.snippetMatches, query)
        }
    }

    @Test
    fun `words in scripts written without spaces match inside the run`() {
        val khmer = "ខ្ញុំចង់ទៅផ្សារថ្ងៃស្អែក" // "I want to go to the market tomorrow"
        val thai = "พรุ่งนี้ไปตลาด"

        assertThat(searchNotes(listOf(note(1, text = khmer)), "ផ្សារ").textIds()).containsExactly(1L)
        assertThat(searchNotes(listOf(note(1, text = thai)), "ตลาด").textIds()).containsExactly(1L)
    }

    @Test
    fun `a query longer than the text does not match`() {
        assertThat(searchNotes(listOf(note(1, title = "plan", text = "plan")), "planning").isEmpty).isTrue()
    }

    @Test
    fun `special characters match literally`() {
        val notes = listOf(note(1, text = "abc a%c a_c [x] 50% off"), note(2, text = "abc axc"))

        listOf("a.c", "%", "_", "[x]", ".*").forEach { query ->
            val ids = searchNotes(notes, query).textIds()
            val expected = if (query == "a.c" || query == ".*") emptyList() else listOf(1L)
            assertThat(ids, name = "query=\"$query\"").isEqualTo(expected)
        }
    }

    @Test
    fun `every non-overlapping match is highlighted`() {
        val hit = searchNotes(listOf(note(1, title = "aaaa", text = "xAAAAAx")), "aa").inTitles.single()

        assertThat(hit.titleMatches).containsExactly(0..1, 2..3)
        assertThat(hit.snippetMatches).containsExactly(1..2, 3..4)
    }

    @Test
    fun `a match near the start shows the text from its beginning`() {
        val text = "Owners for the plan need names."

        val hit = searchNotes(listOf(note(1, text = text)), "plan").inText.single()

        assertThat(hit.snippet).isEqualTo(text)
        assertThat(hit.snippetMatches).containsExactly(15..18)
    }

    @Test
    fun `a later match starts 30 chars before it and runs 70 past it with ellipses`() {
        val before = "b".repeat(40)
        val after = "a".repeat(80)
        val text = before + "plan" + after

        val hit = searchNotes(listOf(note(1, text = text)), "plan").inText.single()

        assertThat(hit.snippet).isEqualTo("…" + "b".repeat(30) + "plan" + "a".repeat(70) + "…")
        assertThat(hit.snippetMatches).containsExactly(31..34)
        assertRangesMatch(hit.snippet, hit.snippetMatches, "plan")
    }

    @Test
    fun `text ending exactly 70 chars past the match gets no trailing ellipsis`() {
        val text = "plan" + "a".repeat(70)

        val hit = searchNotes(listOf(note(1, text = text)), "plan").inText.single()

        assertThat(hit.snippet).isEqualTo(text)
    }

    @Test
    fun `a match exactly 30 chars in gets no leading ellipsis`() {
        val text = "b".repeat(30) + "plan"

        assertThat(searchNotes(listOf(note(1, text = text)), "plan").inText.single().snippet).isEqualTo(text)
    }

    @Test
    fun `a title-only match shows the first 96 chars of the text without highlights`() {
        val exact = "x".repeat(96)
        val longer = "x".repeat(97)

        val exactHit = searchNotes(listOf(note(1, title = "Plan", text = exact)), "plan").inTitles.single()
        val longerHit = searchNotes(listOf(note(1, title = "Plan", text = longer)), "plan").inTitles.single()

        assertThat(exactHit.snippet).isEqualTo(exact)
        assertThat(longerHit.snippet).isEqualTo("x".repeat(96) + "…")
        assertThat(longerHit.snippetMatches).isEmpty()
    }

    @Test
    fun `a title-only match with no text has an empty snippet`() {
        val hit = searchNotes(listOf(note(1, title = "Plan")), "plan").inTitles.single()

        assertThat(hit.snippet).isEqualTo("")
    }

    @Test
    fun `cuts never split an emoji`() {
        val thumb = "👍🏽" // 4 chars: thumbs up + skin tone
        val family = "👨‍👩‍👧‍👦" // 11 chars joined by zero-width joiners
        // The start cut (match − 30) lands inside the thumb; the end cut (match + 4 + 70) inside the family.
        val text = "a".repeat(9) + thumb + "b".repeat(28) + "plan" + "c".repeat(68) + family + "d"

        val hit = searchNotes(listOf(note(1, text = text)), "plan").inText.single()

        assertThat(hit.snippet).isEqualTo("…" + thumb + "b".repeat(28) + "plan" + "c".repeat(68) + family + "…")
        assertRangesMatch(hit.snippet, hit.snippetMatches, "plan")
    }

    @Test
    fun `cuts keep a letter together with its marks`() {
        val text = "plan" + "a".repeat(69) + "ស្អែក" + "rest"

        val snippet = searchNotes(listOf(note(1, text = text)), "plan").inText.single().snippet

        assertThat(snippet).isEqualTo("plan" + "a".repeat(69) + "ស្អែ" + "…")
    }

    @Test
    fun `the title-only cut never splits an emoji`() {
        val text = "x".repeat(95) + "😀" + "y"

        val snippet = searchNotes(listOf(note(1, title = "Plan", text = text)), "plan").inTitles.single().snippet

        assertThat(snippet).isEqualTo("x".repeat(95) + "😀" + "…")
    }
}
