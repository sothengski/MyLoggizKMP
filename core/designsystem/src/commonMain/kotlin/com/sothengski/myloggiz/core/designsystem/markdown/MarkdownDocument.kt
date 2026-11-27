package com.sothengski.myloggiz.core.designsystem.markdown

import androidx.compose.runtime.Immutable
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMTokenTypes

/**
 * A note's Markdown parsed into the blocks Pocket's MarkdownPreview renders.
 * Build it with [MarkdownDocument.parse] outside composition (in the
 * ViewModel), then hand it to `MarkdownPreview`.
 *
 * Parsing uses JetBrains Markdown with the GFM flavour (for checklists).
 * List items keep what is nested in them as children (lists, checklists, code
 * blocks), to any depth. Anything the design doesn't cover (tables, rules,
 * images, strikethrough, HTML, reference links) is kept as its plain Markdown
 * source, so no text is ever lost.
 */
@Immutable
class MarkdownDocument private constructor(val blocks: List<MarkdownBlock>) {

    /** True when there is nothing to render (empty or whitespace-only note). */
    val isEmpty: Boolean get() = blocks.isEmpty()

    override fun equals(other: Any?): Boolean = other is MarkdownDocument && other.blocks == blocks

    override fun hashCode(): Int = blocks.hashCode()

    override fun toString(): String = "MarkdownDocument($blocks)"

    companion object {
        /** Parses [markdown]. Never throws; unknown syntax becomes plain text. */
        fun parse(markdown: String): MarkdownDocument {
            if (markdown.isBlank()) return MarkdownDocument(emptyList())
            // Windows line endings: same line numbers, cleaner text.
            val source = markdown.replace("\r\n", "\n")
            // A parser per call: parse() may run on any thread.
            val root = gfmParser().parse(source)
            return MarkdownDocument(BlockReader(source).read(root.children))
        }
    }
}

/** One block of a [MarkdownDocument]. */
@Immutable
sealed interface MarkdownBlock {
    /** `#` (1), `##` (2), `###` and deeper (3+). */
    data class Heading(val level: Int, val content: List<InlineSpan>) : MarkdownBlock

    data class Paragraph(val content: List<InlineSpan>) : MarkdownBlock

    data class BulletList(val items: List<BulletItem>) : MarkdownBlock

    data class OrderedList(val items: List<OrderedItem>) : MarkdownBlock

    /** Consecutive `- [ ]` / `- [x]` items, rendered as tappable rows. */
    data class Checklist(val items: List<ChecklistEntry>) : MarkdownBlock

    /**
     * `>` lines: what the quote holds (paragraphs, lists, checklists, code),
     * in order. Its text keeps line breaks as `\n`; neighbouring paragraphs
     * join into one with a line break, and quotes inside it share its blocks.
     */
    data class Quote(val blocks: List<MarkdownBlock>) : MarkdownBlock

    /** Fenced (with an optional [language] label) or indented code. */
    data class CodeBlock(val language: String?, val code: String) : MarkdownBlock
}

/**
 * A bulleted item. [children] is what is nested inside it, indented under
 * the item: lists of any kind, checklists or code blocks.
 */
@Immutable
data class BulletItem(val content: List<InlineSpan>, val children: List<MarkdownBlock> = emptyList())

/** A numbered item with the [number] the user typed; [children] as for [BulletItem]. */
@Immutable
data class OrderedItem(val number: Int, val content: List<InlineSpan>, val children: List<MarkdownBlock> = emptyList())

/**
 * A checklist item. [line] is the 0-based line of the item in the source
 * Markdown, so the caller can rewrite `[ ]` ↔ `[x]` on that line when ticked.
 * [children] as for [BulletItem].
 */
@Immutable
data class ChecklistEntry(
    val checked: Boolean,
    val content: List<InlineSpan>,
    val line: Int,
    val children: List<MarkdownBlock> = emptyList(),
)

/** A run of text with one inline style. [linkUrl] is set for links. */
@Immutable
data class InlineSpan(
    val text: String,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val code: Boolean = false,
    val linkUrl: String? = null,
)

/** [keepLineBreaks]: paragraphs keep their line breaks (quote text). */
private class BlockReader(private val source: String, private val keepLineBreaks: Boolean = false) {

    private val blocks = mutableListOf<MarkdownBlock>()

    fun read(nodes: List<ASTNode>): List<MarkdownBlock> {
        nodes.forEach(::readBlock)
        return blocks
    }

    private fun readBlock(node: ASTNode) {
        when (node.type) {
            // Quote markers (`>`) carry no text; inside a quote they also start lines of nested lists.
            MarkdownTokenTypes.EOL, MarkdownTokenTypes.WHITE_SPACE, MarkdownTokenTypes.BLOCK_QUOTE -> Unit
            MarkdownElementTypes.ATX_1 -> heading(node, 1)
            MarkdownElementTypes.ATX_2 -> heading(node, 2)
            MarkdownElementTypes.ATX_3, MarkdownElementTypes.ATX_4,
            MarkdownElementTypes.ATX_5, MarkdownElementTypes.ATX_6 -> heading(node, 3)
            MarkdownElementTypes.SETEXT_1 -> heading(node, 1)
            MarkdownElementTypes.SETEXT_2 -> heading(node, 2)
            MarkdownElementTypes.PARAGRAPH ->
                add(MarkdownBlock.Paragraph(InlineReader(source, keepLineBreaks).read(node.children)))
            MarkdownElementTypes.UNORDERED_LIST, MarkdownElementTypes.ORDERED_LIST -> list(node)
            MarkdownElementTypes.BLOCK_QUOTE -> quote(node)
            MarkdownElementTypes.CODE_FENCE -> codeFence(node)
            MarkdownElementTypes.CODE_BLOCK -> indentedCode(node)
            else -> add(MarkdownBlock.Paragraph(listOf(InlineSpan(node.text().trim()))))
        }
    }

    private fun add(block: MarkdownBlock) {
        val empty = when (block) {
            is MarkdownBlock.Paragraph -> block.content.isEmpty()
            is MarkdownBlock.Quote -> block.blocks.isEmpty()
            else -> false
        }
        if (!empty) blocks += block
    }

    private fun heading(node: ASTNode, level: Int) {
        val content = node.children.firstOrNull {
            it.type == MarkdownTokenTypes.ATX_CONTENT || it.type == MarkdownTokenTypes.SETEXT_CONTENT
        }
        blocks += MarkdownBlock.Heading(level, content?.let { InlineReader(source).read(it.children) }.orEmpty())
    }

    private fun quote(node: ASTNode) {
        val inner = mutableListOf<ASTNode>()
        fun collect(quoteNode: ASTNode) {
            quoteNode.children.forEach { child ->
                when (child.type) {
                    MarkdownElementTypes.BLOCK_QUOTE -> collect(child) // a quote in a quote shares its panel
                    MarkdownTokenTypes.BLOCK_QUOTE, MarkdownTokenTypes.EOL, MarkdownTokenTypes.WHITE_SPACE -> Unit
                    else -> inner += child
                }
            }
        }
        collect(node)
        add(MarkdownBlock.Quote(BlockReader(source, keepLineBreaks = true).read(inner).joinedParagraphs()))
    }

    private fun codeFence(node: ASTNode) {
        val language = node.children
            .firstOrNull { it.type == MarkdownTokenTypes.FENCE_LANG }
            ?.text()?.trim()?.takeIf { it.isNotEmpty() }
        val contentNodes = node.children.filter { it.type == MarkdownTokenTypes.CODE_FENCE_CONTENT }
        val code = if (contentNodes.isEmpty()) {
            ""
        } else {
            // A fence nested in a list item is indented with the item; that indentation isn't code.
            val fenceIndent = node.startOffset - lineStartOf(node.startOffset)
            source.substring(lineStartOf(contentNodes.first().startOffset), contentNodes.last().endOffset)
                .split('\n')
                .joinToString("\n") { it.removeContainerPrefix(fenceIndent) }
        }
        blocks += MarkdownBlock.CodeBlock(language, code)
    }

    private fun indentedCode(node: ASTNode) {
        val code = node.text().lines().joinToString("\n") { it.removeIndent() }
        blocks += MarkdownBlock.CodeBlock(language = null, code = code.trimEnd('\n'))
    }

    /**
     * Splits a list into runs of checklist / bullet / numbered items, one block
     * per run. Whatever is nested in an item (lists, checklists, code) becomes
     * that item's children, read the same way, so nesting can go to any depth.
     */
    private fun list(node: ASTNode) {
        val run = mutableListOf<ListEntry>()
        fun flush() {
            if (run.isEmpty()) return
            blocks += when (run.first()) {
                is ListEntry.Task -> MarkdownBlock.Checklist(run.map { (it as ListEntry.Task).entry })
                is ListEntry.Bullet -> MarkdownBlock.BulletList(run.map { (it as ListEntry.Bullet).item })
                is ListEntry.Numbered -> MarkdownBlock.OrderedList(run.map { (it as ListEntry.Numbered).item })
            }
            run.clear()
        }
        node.children.filter { it.type == MarkdownElementTypes.LIST_ITEM }.forEach { item ->
            val entry = listEntry(item)
            if (run.isNotEmpty() && run.first()::class != entry::class) flush()
            run += entry
        }
        flush()
    }

    private fun listEntry(item: ASTNode): ListEntry {
        val paragraphs = item.children.filter { it.type == MarkdownElementTypes.PARAGRAPH }
        val content = paragraphs.flatMapIndexed { index, paragraph ->
            val spans = InlineReader(source).read(paragraph.children)
            if (index > 0) listOf(InlineSpan(" ")) + spans else spans
        }.merged()
        val children = BlockReader(source).read(item.children.filter { it.type !in ItemOwnTypes })
        val checkBox = item.children.firstOrNull { it.type == GFMTokenTypes.CHECK_BOX }
        val number = item.children.firstOrNull { it.type == MarkdownTokenTypes.LIST_NUMBER }
        return when {
            checkBox != null -> ListEntry.Task(
                ChecklistEntry(
                    checked = checkBox.text().contains('x', ignoreCase = true),
                    content = content,
                    line = lineOf(item.startOffset),
                    children = children,
                ),
            )
            number != null -> ListEntry.Numbered(
                OrderedItem(number.text().takeWhile { it.isDigit() }.toIntOrNull() ?: 1, content, children),
            )
            else -> ListEntry.Bullet(BulletItem(content, children))
        }
    }

    private fun lineOf(offset: Int): Int {
        var line = 0
        for (i in 0 until offset) if (source[i] == '\n') line++
        return line
    }

    private fun lineStartOf(offset: Int): Int = source.lastIndexOf('\n', offset - 1) + 1

    private fun ASTNode.text(): String = source.substring(startOffset, endOffset)

    private sealed interface ListEntry {
        data class Task(val entry: ChecklistEntry) : ListEntry
        data class Bullet(val item: BulletItem) : ListEntry
        data class Numbered(val item: OrderedItem) : ListEntry
    }
}

/** The parts of a list item that make up the item itself; everything else is nested in it. */
private val ItemOwnTypes = setOf(
    MarkdownElementTypes.PARAGRAPH,
    MarkdownTokenTypes.LIST_BULLET,
    MarkdownTokenTypes.LIST_NUMBER,
    GFMTokenTypes.CHECK_BOX,
    MarkdownTokenTypes.EOL,
    MarkdownTokenTypes.WHITE_SPACE,
)

/**
 * Drops what the containers of a code fence put at the start of each line:
 * up to [count] spaces and quote markers (a tab counts as reaching [count]).
 */
private fun String.removeContainerPrefix(count: Int): String {
    var index = 0
    while (index < length && index < count && (this[index] == ' ' || this[index] == '>')) index++
    if (index < count && index < length && this[index] == '\t') index++
    return substring(index)
}

/** Joins neighbouring paragraphs into one, separated by a line break. */
private fun List<MarkdownBlock>.joinedParagraphs(): List<MarkdownBlock> {
    val out = mutableListOf<MarkdownBlock>()
    forEach { block ->
        val last = out.lastOrNull()
        if (block is MarkdownBlock.Paragraph && last is MarkdownBlock.Paragraph) {
            out[out.lastIndex] = MarkdownBlock.Paragraph((last.content + InlineSpan("\n") + block.content).merged())
        } else {
            out += block
        }
    }
    return out
}

private fun String.removeIndent(): String {
    var removed = 0
    var index = 0
    while (index < length && removed < 4) {
        when (this[index]) {
            ' ' -> removed++
            '\t' -> removed = 4
            else -> return substring(index)
        }
        index++
    }
    return substring(index)
}

private class InlineReader(
    private val source: String,
    private val keepLineBreaks: Boolean = false,
) {
    private val spans = mutableListOf<InlineSpan>()

    fun read(nodes: List<ASTNode>): List<InlineSpan> {
        read(nodes, Style())
        return spans.merged().trimmed()
    }

    private data class Style(
        val bold: Boolean = false,
        val italic: Boolean = false,
        val linkUrl: String? = null,
    )

    private fun read(nodes: List<ASTNode>, style: Style) {
        var skipSpace = false
        nodes.forEach { node ->
            if (skipSpace && node.type == MarkdownTokenTypes.WHITE_SPACE) {
                skipSpace = false
                return@forEach
            }
            skipSpace = false
            when (node.type) {
                MarkdownElementTypes.EMPH -> read(node.children.drop(1).dropLast(1), style.copy(italic = true))
                MarkdownElementTypes.STRONG -> read(node.children.drop(2).dropLast(2), style.copy(bold = true))
                MarkdownElementTypes.CODE_SPAN -> codeSpan(node, style)
                MarkdownElementTypes.INLINE_LINK -> inlineLink(node, style)
                MarkdownElementTypes.AUTOLINK -> {
                    val url = node.children.firstOrNull { it.type == MarkdownTokenTypes.AUTOLINK }?.text().orEmpty()
                    emit(url, style.copy(linkUrl = url))
                }
                GFMTokenTypes.GFM_AUTOLINK -> emit(node.text(), style.copy(linkUrl = node.text()))
                MarkdownTokenTypes.EOL -> emit(if (keepLineBreaks) "\n" else " ", style)
                MarkdownTokenTypes.HARD_LINE_BREAK -> emit("\n", style)
                MarkdownTokenTypes.BLOCK_QUOTE -> skipSpace = true
                MarkdownTokenTypes.TEXT -> emit(node.text().unescaped(), style)
                else -> emit(node.text(), style)
            }
        }
    }

    private fun codeSpan(node: ASTNode, style: Style) {
        val ticks = node.children
        val open = ticks.takeWhile { it.type == MarkdownTokenTypes.BACKTICK }
        val close = ticks.takeLastWhile { it.type == MarkdownTokenTypes.BACKTICK }
        val start = open.lastOrNull()?.endOffset ?: node.startOffset
        val end = close.firstOrNull()?.startOffset ?: node.endOffset
        var code = if (start <= end) source.substring(start, end).replace('\n', ' ') else ""
        if (code.length >= 2 && code.startsWith(' ') && code.endsWith(' ') && code.isNotBlank()) {
            code = code.substring(1, code.length - 1)
        }
        spans += InlineSpan(code, bold = style.bold, italic = style.italic, code = true, linkUrl = style.linkUrl)
    }

    private fun inlineLink(node: ASTNode, style: Style) {
        val url = node.children
            .firstOrNull { it.type == MarkdownElementTypes.LINK_DESTINATION }
            ?.text()?.trim()?.removeSurrounding("<", ">")?.unescaped()
            .orEmpty()
        val label = node.children.firstOrNull { it.type == MarkdownElementTypes.LINK_TEXT }
        val labelNodes = label?.children?.drop(1)?.dropLast(1).orEmpty()
        if (labelNodes.isEmpty()) {
            emit(url, style.copy(linkUrl = url))
        } else {
            read(labelNodes, style.copy(linkUrl = url))
        }
    }

    private fun emit(text: String, style: Style) {
        if (text.isEmpty()) return
        spans += InlineSpan(text, bold = style.bold, italic = style.italic, linkUrl = style.linkUrl)
    }

    private fun ASTNode.text(): String = source.substring(startOffset, endOffset)
}

/** CommonMark backslash escapes: `\*` → `*` for ASCII punctuation. */
private fun String.unescaped(): String {
    if ('\\' !in this) return this
    val out = StringBuilder(length)
    var i = 0
    while (i < length) {
        val c = this[i]
        if (c == '\\' && i + 1 < length && this[i + 1].isAsciiPunctuation()) {
            out.append(this[i + 1])
            i += 2
        } else {
            out.append(c)
            i++
        }
    }
    return out.toString()
}

private fun Char.isAsciiPunctuation(): Boolean =
    this in '!'..'/' || this in ':'..'@' || this in '['..'`' || this in '{'..'~'

/** Joins neighbouring spans that share a style. */
private fun List<InlineSpan>.merged(): List<InlineSpan> {
    val out = mutableListOf<InlineSpan>()
    forEach { span ->
        val last = out.lastOrNull()
        if (last != null && last.copy(text = "") == span.copy(text = "")) {
            out[out.lastIndex] = last.copy(text = last.text + span.text)
        } else {
            out += span
        }
    }
    return out
}

/** Drops leading and trailing whitespace of the whole run (not inside code). */
private fun List<InlineSpan>.trimmed(): List<InlineSpan> {
    val out = toMutableList()
    while (out.isNotEmpty() && !out.first().code && out.first().text.isBlank()) out.removeAt(0)
    while (out.isNotEmpty() && !out.last().code && out.last().text.isBlank()) out.removeAt(out.lastIndex)
    if (out.isNotEmpty() && !out.first().code) out[0] = out[0].copy(text = out[0].text.trimStart())
    if (out.isNotEmpty() && !out.last().code) out[out.lastIndex] = out.last().copy(text = out.last().text.trimEnd())
    return out
}

