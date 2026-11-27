package com.sothengski.myloggiz.feature.myloggiz.presentation.note.markdown

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.sothengski.myloggiz.core.designsystem.components.FormattingTool
import kotlin.test.Test

class FormattingToolsTest {

    private val placeholders = ToolPlaceholders(bold = "bold", italic = "italic", code = "code", linkText = "link text")

    /** `|` marks a caret; `[` … `]` marks a selection. Returns the text with the markers removed. */
    private fun field(marked: String): TextFieldValue {
        val caret = marked.indexOf('|')
        if (caret >= 0) return TextFieldValue(marked.removeRange(caret, caret + 1), TextRange(caret))
        val open = marked.indexOf('⟦')
        val close = marked.indexOf('⟧') - 1
        return TextFieldValue(marked.replace("⟦", "").replace("⟧", ""), TextRange(open, close))
    }

    private fun apply(marked: String, tool: FormattingTool) = applyFormattingTool(field(marked), tool, placeholders)

    private fun TextFieldValue.marked(): String = if (selection.collapsed) {
        text.substring(0, selection.start) + "|" + text.substring(selection.start)
    } else {
        text.substring(0, selection.min) + "⟦" + text.substring(selection.min, selection.max) + "⟧" + text.substring(selection.max)
    }

    @Test
    fun `line tools prefix the caret line and move the caret with it`() {
        assertThat(apply("one\ntw|o\nthree", FormattingTool.Heading).marked()).isEqualTo("one\n## tw|o\nthree")
        assertThat(apply("one\ntw|o", FormattingTool.BulletedList).marked()).isEqualTo("one\n- tw|o")
        assertThat(apply("|", FormattingTool.Checklist).marked()).isEqualTo("- [ ] |")
        assertThat(apply("a\n|", FormattingTool.Quote).marked()).isEqualTo("a\n> |")
    }

    @Test
    fun `line tools insert after the indentation so nested items stay nested`() {
        assertThat(apply("- Run\n  - unit te|sts", FormattingTool.Checklist).marked()).isEqualTo("- Run\n  - [ ] - unit te|sts")
        assertThat(apply("1. Tag\n   push the t|ag", FormattingTool.BulletedList).marked()).isEqualTo("1. Tag\n   - push the t|ag")
        assertThat(apply("\t\tdeep|", FormattingTool.Quote).marked()).isEqualTo("\t\t> deep|")
    }

    @Test
    fun `a caret inside the indentation lands after the inserted syntax`() {
        assertThat(apply("a\n |  b", FormattingTool.Checklist).marked()).isEqualTo("a\n   - [ ] |b")
        assertThat(apply("    |", FormattingTool.Heading).marked()).isEqualTo("    ## |")
    }

    @Test
    fun `a selection starting in the indentation keeps its end and starts after the syntax`() {
        assertThat(apply("x\n ⟦ item\nnext⟧ line", FormattingTool.BulletedList).marked()).isEqualTo("x\n  - ⟦item\nnext⟧ line")
    }

    @Test
    fun `line tools are never toggled off`() {
        assertThat(apply("## Plan|", FormattingTool.Heading).marked()).isEqualTo("## ## Plan|")
    }

    @Test
    fun `a line tool on a multi line selection prefixes only the first line`() {
        assertThat(apply("a\n⟦b\nc⟧", FormattingTool.BulletedList).marked()).isEqualTo("a\n- ⟦b\nc⟧")
    }

    @Test
    fun `a caret right after a line break belongs to the new line`() {
        assertThat(apply("first\n|second", FormattingTool.Quote).marked()).isEqualTo("first\n> |second")
    }

    @Test
    fun `bold and italic wrap the selection and keep it selected`() {
        assertThat(apply("Feed ⟦starter⟧ at 8", FormattingTool.Bold).marked()).isEqualTo("Feed **⟦starter⟧** at 8")
        assertThat(apply("Feed ⟦starter⟧ at 8", FormattingTool.Italic).marked()).isEqualTo("Feed *⟦starter⟧* at 8")
    }

    @Test
    fun `bold and italic insert a selected placeholder when nothing is selected`() {
        assertThat(apply("Feed |", FormattingTool.Bold).marked()).isEqualTo("Feed **⟦bold⟧**")
        assertThat(apply("|", FormattingTool.Italic).marked()).isEqualTo("*⟦italic⟧*")
    }

    @Test
    fun `a reversed selection is wrapped like a forward one`() {
        val reversed = TextFieldValue("ab cd ef", selection = TextRange(5, 3))
        val result = applyFormattingTool(reversed, FormattingTool.Bold, placeholders)
        assertThat(result.marked()).isEqualTo("ab **⟦cd⟧** ef")
    }

    @Test
    fun `a code block starts a new line only when the caret is mid line`() {
        assertThat(apply("Run:|", FormattingTool.CodeBlock).marked()).isEqualTo("Run:\n```\n⟦code⟧\n```\n")
        assertThat(apply("Run:\n|", FormattingTool.CodeBlock).marked()).isEqualTo("Run:\n```\n⟦code⟧\n```\n")
        assertThat(apply("|", FormattingTool.CodeBlock).marked()).isEqualTo("```\n⟦code⟧\n```\n")
    }

    @Test
    fun `a code block fences the selection and keeps it selected`() {
        assertThat(apply("x ⟦git reset⟧ y", FormattingTool.CodeBlock).marked())
            .isEqualTo("x \n```\n⟦git reset⟧\n```\n y")
    }

    @Test
    fun `a link around selected text selects the url to type over`() {
        assertThat(apply("See ⟦the guide⟧.", FormattingTool.Link).marked()).isEqualTo("See [the guide](⟦https://⟧).")
    }

    @Test
    fun `a link with no selection selects its placeholder text`() {
        assertThat(apply("See |", FormattingTool.Link).marked()).isEqualTo("See [⟦link text⟧](https://)")
    }

    @Test
    fun `emoji and khmer before the caret keep their surrogate pairs whole`() {
        assertThat(apply("ទិញ 🥬 ⟦👩‍👩‍👧⟧", FormattingTool.Italic).marked()).isEqualTo("ទិញ 🥬 *⟦👩‍👩‍👧⟧*")
        assertThat(apply("🥬\nថ្ងៃ|", FormattingTool.Heading).marked()).isEqualTo("🥬\n## ថ្ងៃ|")
    }

    @Test
    fun `an out of range selection is clamped to the text`() {
        val value = TextFieldValue("abc", selection = TextRange(2, 99))
        assertThat(applyFormattingTool(value, FormattingTool.Bold, placeholders).marked()).isEqualTo("ab**⟦c⟧**")
    }

    @Test
    fun `the ime composition is dropped`() {
        val composing = TextFieldValue("ab", selection = TextRange(2), composition = TextRange(0, 2))
        assertThat(applyFormattingTool(composing, FormattingTool.Bold, placeholders).composition).isNull()
    }
}
