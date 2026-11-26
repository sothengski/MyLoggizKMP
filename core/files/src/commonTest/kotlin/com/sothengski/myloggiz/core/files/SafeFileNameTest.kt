package com.sothengski.myloggiz.core.files

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class SafeFileNameTest {

    @Test
    fun `keeps an already safe name`() {
        assertThat(safeFileName("Weekend checklist.md")).isEqualTo("Weekend checklist.md")
    }

    @Test
    fun `replaces each reserved character with a dash`() {
        assertThat(safeFileName("a/b\\c:d*e?f\"g<h>i|j.md")).isEqualTo("a-b-c-d-e-f-g-h-i-j.md")
    }

    @Test
    fun `trims the base then replaces control characters`() {
        assertThat(safeFileName("Line one\nLine two\t.md")).isEqualTo("Line one-Line two.md")
        assertThat(safeFileName("a\u0007b.md")).isEqualTo("a-b.md")
    }

    @Test
    fun `trims spaces around the base name`() {
        assertThat(safeFileName("  Ideas  .md")).isEqualTo("Ideas.md")
    }

    @Test
    fun `keeps emoji Khmer and CJK intact`() {
        assertThat(safeFileName("🚀 ការងារ 日本.md")).isEqualTo("🚀 ការងារ 日本.md")
    }

    @Test
    fun `splits at the last dot only`() {
        assertThat(safeFileName("v1.2 notes.md")).isEqualTo("v1.2 notes.md")
    }

    @Test
    fun `a name of exactly 255 bytes is kept`() {
        val name = "a".repeat(252) + ".md"
        assertThat(safeFileName(name)).isEqualTo(name)
    }

    @Test
    fun `shortens a long Khmer base to 255 bytes and keeps the extension`() {
        // "ក" is 3 bytes in UTF-8: (255 - 3) / 3 = 84 characters fit.
        assertThat(safeFileName("ក".repeat(300) + ".md")).isEqualTo("ក".repeat(84) + ".md")
    }

    @Test
    fun `never splits a surrogate pair when shortening`() {
        // "😀" is 4 bytes in UTF-8 and 2 UTF-16 chars: (255 - 3) / 4 = 63 fit.
        assertThat(safeFileName("😀".repeat(100) + ".md")).isEqualTo("😀".repeat(63) + ".md")
    }

    @Test
    fun `a name without an extension is shortened as a whole`() {
        assertThat(safeFileName("README")).isEqualTo("README")
        assertThat(safeFileName("a".repeat(300))).isEqualTo("a".repeat(255))
    }

    @Test
    fun `blank base name gives empty`() {
        listOf("", "   ", ".md", "  .md").forEach {
            assertThat(safeFileName(it), name = "name=\"$it\"").isEqualTo("")
        }
    }

    @Test
    fun `is idempotent`() {
        listOf("a/b.md", "  x  .md", "ក".repeat(300) + ".md", "😀".repeat(100) + ".md").forEach {
            val once = safeFileName(it)
            assertThat(safeFileName(once), name = "name=\"$it\"").isEqualTo(once)
        }
    }
}
