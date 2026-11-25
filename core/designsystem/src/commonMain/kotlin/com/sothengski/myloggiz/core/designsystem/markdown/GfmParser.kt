package com.sothengski.myloggiz.core.designsystem.markdown

import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.parser.CancellationToken
import org.intellij.markdown.parser.MarkdownParser

/** JetBrains Markdown with the GFM flavour (needed for `- [ ]` checklists). */
internal fun gfmParser(): MarkdownParser = MarkdownParser(
    GFMFlavourDescriptor(),
    true,
    CancellationToken.NonCancellable,
)

internal fun MarkdownParser.parse(text: CharSequence): ASTNode = buildMarkdownTreeFromString(text)
