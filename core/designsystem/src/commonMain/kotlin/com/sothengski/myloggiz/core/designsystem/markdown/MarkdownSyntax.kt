package com.sothengski.myloggiz.core.designsystem.markdown

import org.intellij.markdown.IElementType
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.flavours.gfm.GFMTokenTypes
import org.intellij.markdown.parser.MarkdownParser

/** How the editor tints a stretch of raw Markdown (MarkdownEditor README). */
internal enum class SyntaxKind {
    /** `c-primary`: Markdown symbols, heading lines and link text. */
    Marker,

    /** `c-onSurfaceVariant`: ticked checklist lines and code lines. */
    Muted,
}

/** [start] inclusive, [end] exclusive, as for `AnnotatedString.addStyle`. */
internal data class SyntaxRange(val start: Int, val end: Int, val kind: SyntaxKind)

private val syntaxParser = MarkdownParser(GFMFlavourDescriptor())

private val HeadingTypes: Set<IElementType> = setOf(
    MarkdownElementTypes.ATX_1, MarkdownElementTypes.ATX_2, MarkdownElementTypes.ATX_3,
    MarkdownElementTypes.ATX_4, MarkdownElementTypes.ATX_5, MarkdownElementTypes.ATX_6,
    MarkdownElementTypes.SETEXT_1, MarkdownElementTypes.SETEXT_2,
)

private val MarkerTokens: Set<IElementType> = setOf(
    MarkdownTokenTypes.LIST_BULLET,
    MarkdownTokenTypes.LIST_NUMBER,
    GFMTokenTypes.CHECK_BOX,
    MarkdownTokenTypes.BLOCK_QUOTE,
)

/**
 * The ranges of [text] the editor tints. [SyntaxKind.Muted] ranges come first
 * so that markers inside them (the `- [x] ` of a ticked item) stay `c-primary`
 * when the styles are applied in order.
 */
internal fun markdownSyntaxRanges(text: String): List<SyntaxRange> {
    if (text.isEmpty()) return emptyList()
    val muted = mutableListOf<SyntaxRange>()
    val markers = mutableListOf<SyntaxRange>()

    fun marker(node: ASTNode) {
        if (node.endOffset > node.startOffset) markers += SyntaxRange(node.startOffset, node.endOffset, SyntaxKind.Marker)
    }

    fun mute(start: Int, end: Int) {
        if (end > start) muted += SyntaxRange(start, end, SyntaxKind.Muted)
    }

    fun visit(node: ASTNode) {
        when (node.type) {
            in HeadingTypes, MarkdownElementTypes.INLINE_LINK -> {
                marker(node)
                return
            }
            MarkdownElementTypes.CODE_FENCE -> {
                node.children.forEach { child ->
                    when (child.type) {
                        MarkdownTokenTypes.CODE_FENCE_CONTENT -> mute(child.startOffset, child.endOffset)
                        MarkdownTokenTypes.EOL -> Unit
                        else -> marker(child)
                    }
                }
                return
            }
            MarkdownElementTypes.CODE_BLOCK -> {
                mute(node.startOffset, node.endOffset)
                return
            }
            MarkdownElementTypes.EMPH, MarkdownElementTypes.STRONG -> node.children
                .filter { it.type == MarkdownTokenTypes.EMPH }
                .forEach(::marker)
            MarkdownElementTypes.CODE_SPAN -> node.children
                .filter { it.type == MarkdownTokenTypes.BACKTICK }
                .forEach(::marker)
            MarkdownElementTypes.LIST_ITEM -> {
                val checkBox = node.children.firstOrNull { it.type == GFMTokenTypes.CHECK_BOX }
                if (checkBox != null && checkBox.textIn(text).contains('x', ignoreCase = true)) {
                    val lineEnd = text.indexOf('\n', checkBox.endOffset).let { if (it < 0) text.length else it }
                    mute(checkBox.endOffset, minOf(lineEnd, node.endOffset))
                }
            }
            in MarkerTokens -> marker(node)
        }
        node.children.forEach(::visit)
    }

    visit(syntaxParser.buildMarkdownTreeFromString(text))
    return muted + markers
}

private fun ASTNode.textIn(text: String): String = text.substring(startOffset, endOffset)
