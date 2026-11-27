package com.sothengski.myloggiz.core.designsystem.markdown

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.BulletList
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.Checklist
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.CodeBlock
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.OrderedList
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock.Paragraph
import kotlin.test.Test

class NestedListsTest {

    private fun blocks(markdown: String) = MarkdownDocument.parse(markdown).blocks
    private fun text(value: String) = listOf(InlineSpan(value))
    private fun bullets(vararg items: BulletItem) = BulletList(items.toList())

    @Test
    fun `bullets nest three levels deep`() {
        assertThat(blocks("- Food\n  - Fado dinner\n    - Book a table\n  - Market\n- Views")).containsExactly(
            bullets(
                BulletItem(
                    text("Food"),
                    listOf(
                        bullets(
                            BulletItem(text("Fado dinner"), listOf(bullets(BulletItem(text("Book a table"))))),
                            BulletItem(text("Market")),
                        ),
                    ),
                ),
                BulletItem(text("Views")),
            ),
        )
    }

    @Test
    fun `numbered items nest under numbered items three spaces in and keep their numbers`() {
        val list = blocks("1. Book\n2. Reserve\n   1. Late check-in\n   2. Deposit\n      1. Card").single() as OrderedList
        assertThat(list.items.map { it.number }).containsExactly(1, 2)
        val second = list.items[1].children.single() as OrderedList
        assertThat(second.items.map { it.content }).containsExactly(text("Late check-in"), text("Deposit"))
        assertThat(second.items[1].children.single()).isEqualTo(OrderedList(listOf(OrderedItem(1, text("Card")))))
    }

    @Test
    fun `bullets and numbers mix in either direction`() {
        val numbered = blocks("1. Packing\n   - Jacket\n   - Shoes").single() as OrderedList
        assertThat(numbered.items.single().children.single())
            .isEqualTo(bullets(BulletItem(text("Jacket")), BulletItem(text("Shoes"))))
        val bulleted = blocks("- Views\n  1. Senhora do Monte\n  2. Santa Luzia").single() as BulletList
        assertThat(bulleted.items.single().children.single()).isInstanceOf<OrderedList>()
    }

    @Test
    fun `checklists nest under bullets and under other checklist items with their own lines`() {
        val markdown = "- Support\n  - [x] Answer questions\n  - [ ] Thank testers\n- [ ] Run checks\n  - [x] Unit tests"
        val result = blocks(markdown)
        val support = (result[0] as BulletList).items.single().children.single() as Checklist
        assertThat(support.items.map { it.checked to it.line }).containsExactly(true to 1, false to 2)
        val checks = (result[1] as Checklist).items.single()
        assertThat(checks.line).isEqualTo(3)
        assertThat(checks.children.single()).isEqualTo(Checklist(listOf(ChecklistEntry(true, text("Unit tests"), line = 4))))
    }

    @Test
    fun `numbered checklist items are checklist items`() {
        val entry = (blocks("1. [x] Ship it").single() as Checklist).items.single()
        assertThat(entry.checked).isTrue()
        assertThat(entry.content).isEqualTo(text("Ship it"))
    }

    @Test
    fun `a code fence under an item is its child without the item indentation`() {
        val markdown = "- [ ] Run the checks\n  ```bash\n  ./gradlew test\n    indented line\n  ```\n- [ ] Tag"
        val items = (blocks(markdown).single() as Checklist).items
        assertThat(items[0].children.single()).isEqualTo(CodeBlock("bash", "./gradlew test\n  indented line"))
        assertThat(items[1].line).isEqualTo(5)
    }

    @Test
    fun `a code fence nested two levels keeps only its own indentation`() {
        val markdown = "- [ ] Tag the release\n  1. Push the tag\n     ```\n     git push --tags\n     ```"
        val tag = (blocks(markdown).single() as Checklist).items.single()
        val push = (tag.children.single() as OrderedList).items.single()
        assertThat(push.children.single()).isEqualTo(CodeBlock(null, "git push --tags"))
    }

    @Test
    fun `nested content of different kinds splits into blocks in order`() {
        val parent = (blocks("- Plan\n  - idea\n  - [ ] task\n  - other idea").single() as BulletList).items.single()
        assertThat(parent.children).containsExactly(
            bullets(BulletItem(text("idea"))),
            Checklist(listOf(ChecklistEntry(false, text("task"), line = 2))),
            bullets(BulletItem(text("other idea"))),
        )
    }

    @Test
    fun `windows line endings keep nested lines and text clean`() {
        val markdown = "- [ ] Parent\r\n  - [x] Child\r\n  ```\r\n  code\r\n  ```"
        val parent = (blocks(markdown).single() as Checklist).items.single()
        val child = (parent.children[0] as Checklist).items.single()
        assertThat(child.line).isEqualTo(1)
        assertThat(child.content).isEqualTo(text("Child"))
        assertThat(parent.children[1]).isEqualTo(CodeBlock(null, "code"))
    }

    @Test
    fun `too little indentation does not nest`() {
        assertThat(blocks("1. one\n  - not nested under one")).containsExactly(
            OrderedList(listOf(OrderedItem(1, text("one")))),
            bullets(BulletItem(text("not nested under one"))),
        )
    }

    @Test
    fun `deep nesting is read to the bottom without losing text`() {
        val depth = 40
        val markdown = (0 until depth).joinToString("\n") { "  ".repeat(it) + "- level $it" }
        var block = blocks(markdown).single() as BulletList
        repeat(depth - 1) { level ->
            assertThat(block.items.single().content).isEqualTo(text("level $level"))
            block = block.items.single().children.single() as BulletList
        }
        assertThat(block.items.single().content).isEqualTo(text("level ${depth - 1}"))
    }

    @Test
    fun `a paragraph after a nested list stays a top level paragraph`() {
        val result = blocks("- a\n  - b\n\nAfter the list")
        assertThat(result[1]).isEqualTo(Paragraph(text("After the list")))
    }

    @Test
    fun `plain text previews include nested items in reading order`() {
        assertThat(markdownPlainText("- Food\n  - [x] Fado\n  ```\n  code\n  ```\n- Views"))
            .isEqualTo("Food Fado code Views")
    }
}
