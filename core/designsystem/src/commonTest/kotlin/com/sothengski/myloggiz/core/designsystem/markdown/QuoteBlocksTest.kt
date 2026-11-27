package com.sothengski.myloggiz.core.designsystem.markdown

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.BulletList
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.Checklist
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.CodeBlock
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.Paragraph
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.Quote
import kotlin.test.Test

class QuoteBlocksTest {

    private fun quote(markdown: String) = MarkdownDocument.parse(markdown).blocks.single() as Quote
    private fun text(value: String) = listOf(InlineSpan(value))

    @Test
    fun `a checklist inside a quote is kept with the lines to rewrite`() {
        val quote = quote("> Before you tag:\n> - [ ] Read the changelog\n> - [x] Check the version")
        assertThat(quote.blocks).containsExactly(
            Paragraph(text("Before you tag:")),
            Checklist(
                listOf(
                    ChecklistEntry(false, text("Read the changelog"), line = 1),
                    ChecklistEntry(true, text("Check the version"), line = 2),
                ),
            ),
        )
    }

    @Test
    fun `a quote that is only a list keeps the list`() {
        assertThat(quote("> - [ ] Quiet evening").blocks)
            .containsExactly(Checklist(listOf(ChecklistEntry(false, text("Quiet evening"), line = 0))))
        assertThat(quote("> - one\n>   - nested").blocks.single())
            .isEqualTo(BulletList(listOf(BulletItem(text("one"), listOf(BulletList(listOf(BulletItem(text("nested")))))))))
    }

    @Test
    fun `paragraphs around a list stay in order and separate`() {
        val quote = quote("> First\n> - item\n>\n> Last")
        assertThat(quote.blocks.map { it::class.simpleName }).containsExactly("Paragraph", "BulletList", "Paragraph")
    }

    @Test
    fun `quote paragraphs and quotes inside quotes join with line breaks`() {
        assertThat(quote("> one\n>\n> two\n>> three").blocks)
            .containsExactly(Paragraph(text("one\ntwo\nthree")))
    }

    @Test
    fun `code inside a quote loses the quote markers but keeps its own indentation`() {
        assertThat(quote("> ```kotlin\n> val x = 1\n>     indented\n> ```").blocks)
            .containsExactly(CodeBlock("kotlin", "val x = 1\n    indented"))
    }

    @Test
    fun `an empty quote renders nothing`() {
        assertThat(MarkdownDocument.parse(">\n>").blocks).isEqualTo(emptyList())
    }

    @Test
    fun `plain text previews include what a quote holds`() {
        assertThat(markdownPlainText("> Before you tag:\n> - [ ] Read the changelog")).isEqualTo("Before you tag: Read the changelog")
    }
}
