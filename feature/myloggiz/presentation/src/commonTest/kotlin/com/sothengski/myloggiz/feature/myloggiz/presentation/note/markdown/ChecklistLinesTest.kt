package com.sothengski.myloggiz.feature.myloggiz.presentation.note.markdown

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.sothengski.myloggiz.core.designsystem.markdown.ChecklistEntry
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownDocument
import kotlin.test.Test

class ChecklistLinesTest {

    @Test
    fun `ticking and unticking rewrites only the box on that line`() {
        val body = "Plan\n- [ ] Return books\n- [x] Call grandma"
        assertThat(toggleChecklistLine(body, line = 1, checked = true)).isEqualTo("Plan\n- [x] Return books\n- [x] Call grandma")
        assertThat(toggleChecklistLine(body, line = 2, checked = false)).isEqualTo("Plan\n- [ ] Return books\n- [ ] Call grandma")
    }

    @Test
    fun `every list marker and indentation the parser accepts can be toggled`() {
        listOf("- [ ] a", "* [ ] a", "+ [ ] a", "1. [ ] a", "12) [ ] a", "   - [ ] a", "\t- [ ] a", "- \t[ ] a").forEach { line ->
            assertThat(toggleChecklistLine(line, 0, checked = true), name = line).isEqualTo(line.replace("[ ]", "[x]"))
        }
    }

    @Test
    fun `a capital X counts as ticked and is written back in lower case`() {
        assertThat(toggleChecklistLine("- [X] a", 0, checked = false)).isEqualTo("- [ ] a")
        assertThat(toggleChecklistLine("- [X] a", 0, checked = true)).isEqualTo("- [x] a")
    }

    @Test
    fun `items inside a quote can be toggled`() {
        assertThat(toggleChecklistLine("> - [ ] a\n>> * [ ] b", 1, checked = true)).isEqualTo("> - [ ] a\n>> * [x] b")
    }

    @Test
    fun `crlf line endings are kept`() {
        assertThat(toggleChecklistLine("x\r\n- [ ] a\r\n- [ ] b", 2, checked = true)).isEqualTo("x\r\n- [ ] a\r\n- [x] b")
    }

    @Test
    fun `lines that are missing or hold no checklist item are ignored`() {
        val body = "- plain item\n[ ] not a list"
        assertThat(toggleChecklistLine(body, -1, true)).isNull()
        assertThat(toggleChecklistLine(body, 2, true)).isNull()
        assertThat(toggleChecklistLine(body, 0, true)).isNull()
        assertThat(toggleChecklistLine(body, 1, true)).isNull()
        assertThat(toggleChecklistLine("", 0, true)).isNull()
    }

    /** Every checklist entry in the document, nested ones included. */
    private fun entries(blocks: List<MarkdownBlock>): List<ChecklistEntry> = blocks.flatMap { block ->
        when (block) {
            is MarkdownBlock.Checklist -> block.items.flatMap { listOf(it) + entries(it.children) }
            is MarkdownBlock.BulletList -> block.items.flatMap { entries(it.children) }
            is MarkdownBlock.OrderedList -> block.items.flatMap { entries(it.children) }
            is MarkdownBlock.Quote -> entries(block.blocks)
            else -> emptyList()
        }
    }

    @Test
    fun `toggling the line the parser reports changes that parsed item at any depth`() {
        val body = "## Saturday\r\n- [x] Farmers market\r\n  - [ ] Nested under a task\r\n\r\n> - [ ] Quiet evening\r\n" +
            "1. [ ] Numbered task\r\n- Support\r\n  1. Step\r\n     - [x] Deep task"
        val entries = entries(MarkdownDocument.parse(body).blocks)
        assertThat(entries.map { it.line }).isEqualTo(listOf(1, 2, 4, 5, 8))
        entries.forEach { entry ->
            val toggled = toggleChecklistLine(body, entry.line, !entry.checked)
            assertThat(toggled, name = "line ${entry.line}").isEqualTo(
                body.split("\n").mapIndexed { i, l ->
                    if (i != entry.line) l else if (entry.checked) l.replace("[x]", "[ ]") else l.replace("[ ]", "[x]")
                }.joinToString("\n"),
            )
        }
    }

    @Test
    fun `link labels drop the scheme and one trailing slash`() {
        assertThat(linkHostLabel("https://commonmark.org")).isEqualTo("commonmark.org")
        assertThat(linkHostLabel("http://example.com/docs/")).isEqualTo("example.com/docs")
        assertThat(linkHostLabel("HTTPS://Example.com")).isEqualTo("Example.com")
        assertThat(linkHostLabel("mailto:sam@example.com")).isEqualTo("mailto:sam@example.com")
        assertThat(linkHostLabel("https://")).isEqualTo("https://")
    }
}
