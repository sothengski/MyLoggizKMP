package com.sothengski.myloggiz.core.designsystem.markdown

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import kotlin.test.Test

class MarkdownPlainTextTest {

    @Test
    fun `empty and blank notes have no preview`() {
        listOf("", "  \n\t", "\r\n\r\n").forEach { assertThat(markdownPlainText(it)).isEmpty() }
    }

    @Test
    fun `block markers are dropped and blocks join with single spaces`() {
        val markdown = """
            # Saturday
            ## Plans
            > Leave Sunday evening empty.

            - Budget review
            1. First
            - [x] Farmers market
            - [ ] Call grandma
        """.trimIndent()
        assertThat(markdownPlainText(markdown))
            .isEqualTo("Saturday Plans Leave Sunday evening empty. Budget review First Farmers market Call grandma")
    }

    @Test
    fun `emphasis markers go and nested emphasis keeps its words`() {
        assertThat(markdownPlainText("Bulk ferment **about *5 hours*** at 24°C"))
            .isEqualTo("Bulk ferment about 5 hours at 24°C")
    }

    @Test
    fun `links keep their text but not their url`() {
        assertThat(markdownPlainText("More at [commonmark.org](https://commonmark.org) and <https://example.com>"))
            .isEqualTo("More at commonmark.org and https://example.com")
    }

    @Test
    fun `code keeps its content without backticks or fences`() {
        val markdown = "Undo with `git reset`:\n\n```bash\ngit reset --soft HEAD~1\n```"
        assertThat(markdownPlainText(markdown)).isEqualTo("Undo with git reset: git reset --soft HEAD~1")
    }

    @Test
    fun `line breaks and runs of whitespace collapse to one space`() {
        assertThat(markdownPlainText("Owners  named\r\nby\tFriday.\r\n\r\n\r\nNext   part"))
            .isEqualTo("Owners named by Friday. Next part")
    }

    @Test
    fun `khmer and emoji survive untouched`() {
        assertThat(markdownPlainText("## ថ្ងៃសៅរ៍\n- [ ] ទិញបន្លែ 🥬👩‍👩‍👧"))
            .isEqualTo("ថ្ងៃសៅរ៍ ទិញបន្លែ 🥬👩‍👩‍👧")
    }

    @Test
    fun `escaped markdown characters read as plain characters`() {
        assertThat(markdownPlainText("""5 \* 3 is not \_italic\_""")).isEqualTo("5 * 3 is not _italic_")
    }
}
