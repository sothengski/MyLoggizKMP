package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.editor_label
import com.sothengski.myloggiz.core.designsystem.generated.resources.editor_placeholder
import com.sothengski.myloggiz.core.designsystem.markdown.SyntaxKind
import com.sothengski.myloggiz.core.designsystem.markdown.markdownSyntaxRanges
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import org.jetbrains.compose.resources.stringResource

/**
 * The edit-mode text area: raw Markdown in `bodyLarge` (same metrics as
 * Preview, so switching modes doesn't jump), with Markdown symbols, heading
 * lines and link text in `c-primary`, and ticked checklist lines and code lines
 * in `c-onSurfaceVariant`. Caret `c-primary`, selection `c-selection`.
 * Empty: "Start writing. Markdown works here." No autocorrect.
 *
 * [value] carries the selection so the FormattingToolbar can wrap it; the
 * caller applies tools and saves as the user types.
 */
@Composable
fun MarkdownEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface)
    val label = stringResource(Res.string.editor_label)
    val highlighting = remember(scheme.primary, scheme.onSurfaceVariant) {
        MarkdownSyntaxTransformation(marker = scheme.primary, muted = scheme.onSurfaceVariant)
    }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .semantics { contentDescription = label },
        textStyle = textStyle,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
        visualTransformation = highlighting,
        cursorBrush = SolidColor(scheme.primary),
        decorationBox = { innerTextField ->
            Box {
                if (value.text.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.editor_placeholder),
                        style = textStyle,
                        color = scheme.onSurfaceVariant,
                    )
                }
                innerTextField()
            }
        },
    )
}

/** Tints Markdown syntax without changing the text, so offsets map 1:1. */
private class MarkdownSyntaxTransformation(
    private val marker: Color,
    private val muted: Color,
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val styled = buildAnnotatedString {
            append(text)
            markdownSyntaxRanges(text.text).forEach { range ->
                val color = when (range.kind) {
                    SyntaxKind.Marker -> marker
                    SyntaxKind.Muted -> muted
                }
                addStyle(SpanStyle(color = color), range.start, range.end)
            }
        }
        return TransformedText(styled, OffsetMapping.Identity)
    }

    override fun equals(other: Any?): Boolean =
        other is MarkdownSyntaxTransformation && other.marker == marker && other.muted == muted

    override fun hashCode(): Int = 31 * marker.hashCode() + muted.hashCode()
}

private val WeekendSample = """
    Tick items in **Preview**. The text changes too, so the note still makes sense in any editor.

    ## Saturday
    - [x] Farmers market before 10
    - [ ] Return library books
    - [ ] Call grandma

    ## Sunday
    - [ ] Bike tune-up at *Spoke & Chain*
    - [ ] Prep lunches for the week
    - [x] Water the plants

    > Leave Sunday evening empty.
""".trimIndent()

private val SnippetsSample = """
    ## Undo the last commit
    Keeps your changes and removes only the commit:

    ```bash
    git reset --soft HEAD~1
    ```

    Reading list:
    1. *A Pattern Language* by Christopher Alexander
    2. [The Markdown guide](https://www.markdownguide.org)
""".trimIndent()

@Preview(name = "Weekend checklist", widthDp = 393)
@Composable
private fun MarkdownEditorPreview() = PocketPreview {
    MarkdownEditor(value = TextFieldValue(WeekendSample), onValueChange = {})
}

@Preview(name = "Code and links", widthDp = 393)
@Composable
private fun MarkdownEditorCodePreview() = PocketPreview {
    MarkdownEditor(value = TextFieldValue(SnippetsSample), onValueChange = {})
}

@Preview(name = "Empty note", widthDp = 393)
@Composable
private fun MarkdownEditorEmptyPreview() = PocketPreview {
    MarkdownEditor(value = TextFieldValue(""), onValueChange = {})
}

@Preview(name = "Dark", widthDp = 393)
@Composable
private fun MarkdownEditorDarkPreview() = PocketPreview(darkTheme = true) {
    MarkdownEditor(value = TextFieldValue(WeekendSample), onValueChange = {})
}

@Preview(name = "Empty, dark", widthDp = 393)
@Composable
private fun MarkdownEditorEmptyDarkPreview() = PocketPreview(darkTheme = true) {
    MarkdownEditor(value = TextFieldValue(""), onValueChange = {})
}
