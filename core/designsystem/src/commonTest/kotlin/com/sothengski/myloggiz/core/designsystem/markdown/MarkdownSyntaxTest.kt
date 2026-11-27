package com.sothengski.myloggiz.core.designsystem.markdown

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import kotlin.test.Test

class MarkdownSyntaxTest {

    /** Renders ranges as the tinted substrings so failures read like the note. */
    private fun tinted(text: String, kind: SyntaxKind): List<String> =
        markdownSyntaxRanges(text).filter { it.kind == kind }.map { text.substring(it.start, it.end) }

    @Test
    fun `plain text and empty text get no tint`() {
        assertThat(markdownSyntaxRanges("")).isEmpty()
        assertThat(markdownSyntaxRanges("Just a sentence, nothing else.")).isEmpty()
    }

    @Test
    fun `heading lines are tinted whole`() {
        assertThat(tinted("# Title\nbody\n## Sub *it*", SyntaxKind.Marker)).containsExactly("# Title", "## Sub *it*")
    }

    @Test
    fun `emphasis and code tint only their symbols`() {
        assertThat(tinted("a **b** *c* `d`", SyntaxKind.Marker)).containsExactly("*", "*", "*", "*", "*", "*", "`", "`")
    }

    @Test
    fun `links are tinted whole so brackets url and text read as one`() {
        assertThat(tinted("see [guide](https://x.org) now", SyntaxKind.Marker)).containsExactly("[guide](https://x.org)")
    }

    @Test
    fun `list markers check boxes and quote markers are tinted`() {
        assertThat(tinted("- item\n1. one\n- [ ] task\n> quote", SyntaxKind.Marker))
            .containsExactly("- ", "1. ", "- ", "[ ] ", "> ")
    }

    @Test
    fun `a ticked item is muted after its box while its markers stay tinted`() {
        val text = "- [x] Farmers market\n- [ ] Library"
        assertThat(tinted(text, SyntaxKind.Muted)).containsExactly("Farmers market")
        assertThat(tinted(text, SyntaxKind.Marker)).containsExactly("- ", "[x] ", "- ", "[ ] ")
        val ranges = markdownSyntaxRanges(text)
        val lastMuted = ranges.indexOfLast { it.kind == SyntaxKind.Muted }
        val firstMarker = ranges.indexOfFirst { it.kind == SyntaxKind.Marker }
        assertThat(lastMuted < firstMarker, name = "muted ranges come before markers").isTrue()
    }

    @Test
    fun `fences are tinted and code lines muted`() {
        val text = "```bash\ngit reset\n  two\n```"
        assertThat(tinted(text, SyntaxKind.Marker)).containsExactly("```", "bash", "```")
        assertThat(tinted(text, SyntaxKind.Muted)).containsExactly("git reset", "  two")
    }

    @Test
    fun `an unclosed fence mutes everything after it`() {
        assertThat(tinted("```\nstill code", SyntaxKind.Muted)).containsExactly("still code")
    }

    @Test
    fun `ranges stay inside the text with emoji and windows line endings`() {
        val text = "# 👍🏽 title\r\n- [x] é done\r\n"
        markdownSyntaxRanges(text).forEach { range ->
            assertThat(range.start in 0..range.end && range.end <= text.length, name = "$range").isTrue()
        }
    }

    @Test
    fun `nested markers and boxes are tinted without their indentation`() {
        assertThat(tinted("- a\n  - b\n    1. c\n  - [ ] d", SyntaxKind.Marker))
            .containsExactly("- ", "- ", "1. ", "- ", "[ ] ")
    }

    @Test
    fun `a ticked nested item and a nested code fence are muted`() {
        val text = "- [ ] Run\n  - [x] Unit tests\n  ```\n  ./gradlew test\n  ```"
        val muted = tinted(text, SyntaxKind.Muted)
        assertThat(muted.any { it.contains("Unit tests") }).isTrue()
        assertThat(muted.any { it.contains("./gradlew test") }).isTrue()
        assertThat(tinted(text, SyntaxKind.Marker).count { it.trim().startsWith("```") }).isEqualTo(2)
    }
}
