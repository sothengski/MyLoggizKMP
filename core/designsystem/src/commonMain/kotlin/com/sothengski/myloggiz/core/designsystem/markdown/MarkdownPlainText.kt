package com.sothengski.myloggiz.core.designsystem.markdown

/**
 * The note's words without Markdown, for one-line previews on note cards and
 * pinned tiles (and search snippets): `#`, `>`, list and checklist markers,
 * emphasis markers, code fences and link URLs are dropped; link text, inline
 * code and code-block lines are kept. Blocks are joined with single spaces
 * and all whitespace runs collapse to one space. Empty for an empty note.
 */
fun MarkdownDocument.plainText(): String = buildString { appendBlocks(blocks) }.collapseWhitespace()

/** Each block's words in reading order; a list item's nested content follows the item. */
private fun StringBuilder.appendBlocks(blocks: List<MarkdownBlock>) {
    blocks.forEach { block ->
        when (block) {
            is MarkdownBlock.Heading -> appendSpans(block.content)
            is MarkdownBlock.Paragraph -> appendSpans(block.content)
            is MarkdownBlock.Quote -> appendSpans(block.content)
            is MarkdownBlock.BulletList -> block.items.forEach { appendSpans(it.content); appendBlocks(it.children) }
            is MarkdownBlock.OrderedList -> block.items.forEach { appendSpans(it.content); appendBlocks(it.children) }
            is MarkdownBlock.Checklist -> block.items.forEach { appendSpans(it.content); appendBlocks(it.children) }
            is MarkdownBlock.CodeBlock -> appendPart(block.code)
        }
    }
}

/** Plain-text preview of raw [markdown]; see [MarkdownDocument.plainText]. */
fun markdownPlainText(markdown: String): String = MarkdownDocument.parse(markdown).plainText()

private fun StringBuilder.appendSpans(spans: List<InlineSpan>) {
    appendPart(spans.joinToString("") { it.text })
}

private fun StringBuilder.appendPart(text: String) {
    if (isNotEmpty()) append(' ')
    append(text)
}

private fun String.collapseWhitespace(): String {
    val out = StringBuilder(length)
    var pendingSpace = false
    forEach { c ->
        if (c.isWhitespace()) {
            pendingSpace = out.isNotEmpty()
        } else {
            if (pendingSpace) out.append(' ')
            pendingSpace = false
            out.append(c)
        }
    }
    return out.toString()
}
