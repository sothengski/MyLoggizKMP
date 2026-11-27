package com.sothengski.myloggiz.core.designsystem.markdown

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.BulletList
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.Checklist
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.CodeBlock
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.Heading
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.OrderedList
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.Paragraph
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.Quote
import kotlin.test.Test

class MarkdownDocumentTest {

    private fun blocks(markdown: String) = MarkdownDocument.parse(markdown).blocks
    private fun text(value: String) = InlineSpan(value)

    @Test
    fun `empty and whitespace-only notes have nothing to render`() {
        listOf("", "   ", "\n\n\t\n", "\r\n").forEach { input ->
            assertThat(MarkdownDocument.parse(input).isEmpty, name = "input=${input.length} chars").isTrue()
        }
        assertThat(MarkdownDocument.parse("a").isEmpty).isFalse()
    }

    @Test
    fun `headings map hash count to level and deeper levels share level 3`() {
        assertThat(blocks("# One\n## Two\n### Three\n#### Four\n###### Six")).containsExactly(
            Heading(1, listOf(text("One"))),
            Heading(2, listOf(text("Two"))),
            Heading(3, listOf(text("Three"))),
            Heading(3, listOf(text("Four"))),
            Heading(3, listOf(text("Six"))),
        )
    }

    @Test
    fun `soft line breaks in a paragraph read as spaces and blank lines split paragraphs`() {
        assertThat(blocks("first line\nsecond line\n\nnext")).containsExactly(
            Paragraph(listOf(text("first line second line"))),
            Paragraph(listOf(text("next"))),
        )
    }

    @Test
    fun `inline bold italic code and links keep their text and style`() {
        val content = (blocks("Plain **bold** *it* `a*b` [guide](https://commonmark.org) end").single() as Paragraph).content
        assertThat(content).containsExactly(
            text("Plain "),
            InlineSpan("bold", bold = true),
            text(" "),
            InlineSpan("it", italic = true),
            text(" "),
            InlineSpan("a*b", code = true),
            text(" "),
            InlineSpan("guide", linkUrl = "https://commonmark.org"),
            text(" end"),
        )
    }

    @Test
    fun `nested emphasis inside a link keeps both the link and the style`() {
        val content = (blocks("[**bold link**](https://x.org)").single() as Paragraph).content
        assertThat(content).containsExactly(InlineSpan("bold link", bold = true, linkUrl = "https://x.org"))
    }

    @Test
    fun `bare and angle-bracket urls become links`() {
        val content = (blocks("see https://a.org and <https://b.org>").single() as Paragraph).content
        assertThat(content).containsExactly(
            text("see "),
            InlineSpan("https://a.org", linkUrl = "https://a.org"),
            text(" and "),
            InlineSpan("https://b.org", linkUrl = "https://b.org"),
        )
    }

    @Test
    fun `backslash escapes show the literal character`() {
        assertThat(blocks("""\*not italic\* and \# and a\b""").single())
            .isEqualTo(Paragraph(listOf(text("""*not italic* and # and a\b"""))))
    }

    @Test
    fun `checklist items carry their checked state and source line for rewriting`() {
        val markdown = "Intro\n\n## Saturday\n- [x] Farmers market before 10\n- [ ] Return library books\n- [X] Call grandma"
        assertThat(blocks(markdown).last()).isEqualTo(
            Checklist(
                listOf(
                    ChecklistEntry(checked = true, content = listOf(text("Farmers market before 10")), line = 3),
                    ChecklistEntry(checked = false, content = listOf(text("Return library books")), line = 4),
                    ChecklistEntry(checked = true, content = listOf(text("Call grandma")), line = 5),
                ),
            ),
        )
    }

    @Test
    fun `checklist line numbers stay right after emoji and windows line endings`() {
        val markdown = "👨‍👩‍👧 family 👍🏽\r\n\r\n- [ ] é vs é\r\n- [x] مرحبا"
        val list = blocks(markdown).last() as Checklist
        assertThat(list.items.map { it.line }).containsExactly(2, 3)
        assertThat(list.items.map { it.content }).containsExactly(listOf(text("é vs é")), listOf(text("مرحبا")))
    }

    @Test
    fun `a list mixing tasks and plain bullets splits into separate blocks in order`() {
        assertThat(blocks("- [ ] task\n- plain\n- [x] done")).containsExactly(
            Checklist(listOf(ChecklistEntry(false, listOf(text("task")), line = 0))),
            BulletList(listOf(BulletItem(listOf(text("plain"))))),
            Checklist(listOf(ChecklistEntry(true, listOf(text("done")), line = 2))),
        )
    }

    @Test
    fun `nested list items become children of their parent item`() {
        assertThat(blocks("- parent\n  - child\n- sibling")).containsExactly(
            BulletList(
                listOf(
                    BulletItem(listOf(text("parent")), children = listOf(BulletList(listOf(BulletItem(listOf(text("child"))))))),
                    BulletItem(listOf(text("sibling"))),
                ),
            ),
        )
    }

    @Test
    fun `ordered lists keep the numbers the user typed`() {
        assertThat(blocks("3. three\n4. *four*")).containsExactly(
            OrderedList(
                listOf(
                    OrderedItem(3, listOf(text("three"))),
                    OrderedItem(4, listOf(InlineSpan("four", italic = true))),
                ),
            ),
        )
    }

    @Test
    fun `quotes keep their line breaks and inline styles`() {
        assertThat(blocks("> The faintest ink is better than the best memory.\n> *Chinese proverb*").single()).isEqualTo(
            Quote(
                listOf(
                    Paragraph(
                        listOf(
                            text("The faintest ink is better than the best memory.\n"),
                            InlineSpan("Chinese proverb", italic = true),
                        ),
                    ),
                ),
            ),
        )
    }

    @Test
    fun `fenced code keeps its language label indentation and blank lines`() {
        assertThat(blocks("```bash\ngit reset --soft HEAD~1\n\n  indented\n```").single())
            .isEqualTo(CodeBlock(language = "bash", code = "git reset --soft HEAD~1\n\n  indented"))
    }

    @Test
    fun `code fences without a language or without a closing fence still render`() {
        assertThat(blocks("```\nplain\n```").single()).isEqualTo(CodeBlock(language = null, code = "plain"))
        assertThat(blocks("```kotlin\nval a = 1").single()).isEqualTo(CodeBlock(language = "kotlin", code = "val a = 1"))
        assertThat(blocks("```\n```").single()).isEqualTo(CodeBlock(language = null, code = ""))
    }

    @Test
    fun `indented code loses its four space indent`() {
        assertThat(blocks("Text\n\n    line one\n      line two").last())
            .isEqualTo(CodeBlock(language = null, code = "line one\n  line two"))
    }

    @Test
    fun `syntax the design does not cover is kept as its markdown source`() {
        assertThat(blocks("---")).containsExactly(Paragraph(listOf(text("---"))))
        assertThat(blocks("| a | b |\n|---|---|\n| 1 | 2 |")).containsExactly(
            Paragraph(listOf(text("| a | b |\n|---|---|\n| 1 | 2 |"))),
        )
        assertThat((blocks("~~gone~~ ![alt](pic.png)").single() as Paragraph).content)
            .containsExactly(text("~~gone~~ ![alt](pic.png)"))
    }

    @Test
    fun `the weekend checklist sample parses into the designed blocks`() {
        val weekend = """
            Tick items in **Preview**. The text changes too, so the note still makes sense in any editor.

            ## Saturday
            - [x] Farmers market before 10
            - [ ] Return library books

            ## Sunday
            - [ ] Bike tune-up at *Spoke & Chain*

            > Leave Sunday evening empty.
        """.trimIndent()
        val types = blocks(weekend).map { it::class.simpleName }
        assertThat(types).containsExactly("Paragraph", "Heading", "Checklist", "Heading", "Checklist", "Quote")
        val sunday = blocks(weekend)[4] as Checklist
        assertThat(sunday.items.single().content).containsExactly(
            text("Bike tune-up at "),
            InlineSpan("Spoke & Chain", italic = true),
        )
        assertThat(sunday.items.single().line).isEqualTo(7)
    }

    @Test
    fun `a heading with no text is still a heading`() {
        assertThat(blocks("#")).containsExactly(Heading(1, emptyList()))
    }

    @Test
    fun `an empty list item renders as an empty bullet rather than vanishing`() {
        assertThat(blocks("- \n- b")).containsExactly(BulletList(listOf(BulletItem(emptyList()), BulletItem(listOf(text("b"))))))
    }

    @Test
    fun `parsing is deterministic and documents compare by value`() {
        val markdown = "# A\n- [ ] b"
        assertThat(MarkdownDocument.parse(markdown)).isEqualTo(MarkdownDocument.parse(markdown))
        assertThat(MarkdownDocument.parse("").blocks).isEmpty()
    }
}
