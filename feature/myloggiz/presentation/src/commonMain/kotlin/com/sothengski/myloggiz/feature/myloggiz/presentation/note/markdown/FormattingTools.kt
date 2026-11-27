package com.sothengski.myloggiz.feature.myloggiz.presentation.note.markdown

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.sothengski.myloggiz.core.designsystem.components.FormattingTool

/**
 * The words a wrapping tool inserts when nothing is selected ("bold",
 * "italic", "code", "link text"). They are user-facing, so the screen resolves
 * them from string resources and passes them in.
 */
data class ToolPlaceholders(
    val bold: String,
    val italic: String,
    val code: String,
    val linkText: String,
)

/**
 * Applies [tool] to [value] exactly as the Pocket prototype's toolbar does,
 * typing the same Markdown a user could type by hand:
 *
 * - Heading, Bulleted list, Checklist, Quote put `## `, `- `, `- [ ] `, `> `
 *   at the start of the caret's line, after its indentation, so a nested item
 *   stays nested (never toggled off). The selection moves with the text; a
 *   caret inside the indentation lands just after the inserted syntax.
 * - Bold and Italic wrap the selection in `**` / `*`; with no selection they
 *   insert the placeholder and select it.
 * - Code block fences the selection (or the placeholder, selected), starting a
 *   new line first when the caret isn't at the start of one.
 * - Link turns the selection into `[selection](https://)` and selects
 *   `https://`; with no selection it inserts `[link text](https://)` and
 *   selects the placeholder.
 *
 * A reversed selection is treated as its forward range. Any IME composition
 * is dropped, because the text under it changes.
 */
fun applyFormattingTool(
    value: TextFieldValue,
    tool: FormattingTool,
    placeholders: ToolPlaceholders,
): TextFieldValue {
    val text = value.text
    val start = value.selection.min.coerceIn(0, text.length)
    val end = value.selection.max.coerceIn(0, text.length)
    val selected = text.substring(start, end)
    val before = text.substring(0, start)
    val after = text.substring(end)

    fun result(newText: String, selectionStart: Int, selectionEnd: Int) =
        TextFieldValue(text = newText, selection = TextRange(selectionStart, selectionEnd), composition = null)

    fun linePrefix(prefix: String): TextFieldValue {
        val lineStart = text.lastIndexOf('\n', start - 1) + 1
        var insertAt = lineStart
        while (insertAt < text.length && (text[insertAt] == ' ' || text[insertAt] == '\t')) insertAt++
        val newText = text.substring(0, insertAt) + prefix + text.substring(insertAt)
        return result(newText, maxOf(start, insertAt) + prefix.length, maxOf(end, insertAt) + prefix.length)
    }

    fun wrap(marker: String, placeholder: String): TextFieldValue {
        val inner = selected.ifEmpty { placeholder }
        val innerStart = start + marker.length
        return result(before + marker + inner + marker + after, innerStart, innerStart + inner.length)
    }

    return when (tool) {
        FormattingTool.Heading -> linePrefix("## ")
        FormattingTool.BulletedList -> linePrefix("- ")
        FormattingTool.Checklist -> linePrefix("- [ ] ")
        FormattingTool.Quote -> linePrefix("> ")
        FormattingTool.Bold -> wrap("**", placeholders.bold)
        FormattingTool.Italic -> wrap("*", placeholders.italic)
        FormattingTool.CodeBlock -> {
            val inner = selected.ifEmpty { placeholders.code }
            val newLine = if (start > 0 && text[start - 1] != '\n') "\n" else ""
            val innerStart = start + newLine.length + CODE_FENCE_OPEN.length
            result(
                before + newLine + CODE_FENCE_OPEN + inner + CODE_FENCE_CLOSE + after,
                innerStart,
                innerStart + inner.length,
            )
        }
        FormattingTool.Link -> {
            val label = selected.ifEmpty { placeholders.linkText }
            val newText = "$before[$label]($LINK_URL)$after"
            if (selected.isNotEmpty()) {
                val urlStart = start + label.length + 3 // "[" + label + "]("
                result(newText, urlStart, urlStart + LINK_URL.length)
            } else {
                result(newText, start + 1, start + 1 + label.length)
            }
        }
    }
}

private const val CODE_FENCE_OPEN = "```\n"
private const val CODE_FENCE_CLOSE = "\n```\n"
private const val LINK_URL = "https://"
