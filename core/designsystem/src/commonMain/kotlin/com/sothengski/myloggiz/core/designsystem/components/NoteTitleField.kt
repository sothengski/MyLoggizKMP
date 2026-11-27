package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.note_title_label
import com.sothengski.myloggiz.core.designsystem.generated.resources.untitled
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import org.jetbrains.compose.resources.stringResource

/**
 * The note's title, editable in place at the top of the note (Pocket
 * `.pk-title`): `headlineMedium` in `c-onSurface`, `c-primary` caret, and
 * "Untitled" in `c-onSurfaceVariant` while empty. Long titles wrap; a title is
 * one line of text, so typed or pasted line breaks become spaces. No autocorrect.
 *
 * [onFocusChange] lets the screen hide the FormattingToolbar while the title
 * has focus.
 */
@Composable
fun NoteTitleField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onFocusChange: (Boolean) -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val textStyle = MaterialTheme.typography.headlineMedium.copy(color = scheme.onSurface)
    val label = stringResource(Res.string.note_title_label)
    BasicTextField(
        value = value,
        onValueChange = { onValueChange(it.withoutLineBreaks()) },
        modifier = modifier
            .fillMaxWidth()
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { onFocusChange(it.isFocused) }
            .semantics { contentDescription = label },
        textStyle = textStyle,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
        cursorBrush = SolidColor(scheme.primary),
        decorationBox = { innerTextField ->
            Box {
                if (value.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.untitled),
                        style = textStyle,
                        color = scheme.onSurfaceVariant,
                    )
                }
                innerTextField()
            }
        },
    )
}

/** `\r\n`, `\n` and `\r` each become one space, as the prototype does on paste. */
internal fun String.withoutLineBreaks(): String =
    if ('\n' !in this && '\r' !in this) this else replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')

@Composable
private fun NoteTitleStates() {
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s4)) {
        NoteTitleField(value = "", onValueChange = {})
        NoteTitleField(value = "Weekend checklist", onValueChange = {})
        NoteTitleField(value = "Notes from the very long quarterly planning call with the whole team", onValueChange = {})
    }
}

@Preview(name = "Empty, filled, long", widthDp = 393)
@Composable
private fun NoteTitleFieldPreview() = PocketPreview { NoteTitleStates() }

@Preview(name = "Dark", widthDp = 393)
@Composable
private fun NoteTitleFieldDarkPreview() = PocketPreview(darkTheme = true) { NoteTitleStates() }

@Preview(name = "Font scale 2x", widthDp = 393)
@Composable
private fun NoteTitleFieldLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { NoteTitleStates() }
