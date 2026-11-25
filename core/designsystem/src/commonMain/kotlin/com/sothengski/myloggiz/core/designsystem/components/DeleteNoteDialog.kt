package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.cancel
import com.sothengski.myloggiz.core.designsystem.generated.resources.delete
import com.sothengski.myloggiz.core.designsystem.generated.resources.delete_dialog_text
import com.sothengski.myloggiz.core.designsystem.generated.resources.delete_dialog_title
import com.sothengski.myloggiz.core.designsystem.generated.resources.menu_delete
import com.sothengski.myloggiz.core.designsystem.generated.resources.untitled
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import org.jetbrains.compose.resources.stringResource

/**
 * The delete confirmation, the app's only dialog. It names the note:
 * Delete "‹note title›"? (Delete "Untitled"? for a blank [noteTitle]).
 * Cancel and a tap outside call [onDismissRequest]; Delete calls [onConfirm].
 * Max 312dp wide, `c-surfaceContainerHighest`, `r-xxl`, `s-6` padding.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteNoteDialog(
    noteTitle: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        DeleteNoteDialogContent(
            noteTitle = noteTitle,
            onConfirm = onConfirm,
            onCancel = onDismissRequest,
        )
    }
}

@Composable
private fun DeleteNoteDialogContent(
    noteTitle: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val paneLabel = stringResource(Res.string.menu_delete)
    val title = noteTitle.ifBlank { stringResource(Res.string.untitled) }
    Surface(
        modifier = Modifier
            .widthIn(max = DialogMaxWidth)
            .semantics { paneTitle = paneLabel },
        shape = PocketShapes.xxl,
        color = scheme.surfaceContainerHighest,
        contentColor = scheme.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(
                start = PocketSpacing.s6,
                end = PocketSpacing.s6,
                top = PocketSpacing.s6,
                bottom = DialogBottomPadding,
            ),
        ) {
            Text(
                text = stringResource(Res.string.delete_dialog_title, title),
                style = MaterialTheme.typography.titleLarge,
                color = scheme.onSurface,
            )
            Text(
                text = stringResource(Res.string.delete_dialog_text),
                modifier = Modifier.padding(top = PocketSpacing.s3, bottom = PocketSpacing.s5),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s2, Alignment.End),
            ) {
                PocketButton(
                    text = stringResource(Res.string.cancel),
                    onClick = onCancel,
                    kind = PocketButtonKind.Text,
                )
                PocketButton(
                    text = stringResource(Res.string.delete),
                    onClick = onConfirm,
                    kind = PocketButtonKind.Danger,
                )
            }
        }
    }
}

private val DialogMaxWidth = 312.dp
private val DialogBottomPadding = 18.dp

@Preview(name = "Default")
@Composable
private fun DeleteNoteDialogPreview() = PocketPreview {
    DeleteNoteDialogContent(noteTitle = "Weekend checklist", onConfirm = {}, onCancel = {})
}

@Preview(name = "Untitled note")
@Composable
private fun DeleteNoteDialogUntitledPreview() = PocketPreview {
    DeleteNoteDialogContent(noteTitle = "", onConfirm = {}, onCancel = {})
}

@Preview(name = "Long title")
@Composable
private fun DeleteNoteDialogLongTitlePreview() = PocketPreview {
    DeleteNoteDialogContent(noteTitle = "Quarterly planning sync with the whole product and design org", onConfirm = {}, onCancel = {})
}

@Preview(name = "Dark")
@Composable
private fun DeleteNoteDialogDarkPreview() = PocketPreview(darkTheme = true) {
    DeleteNoteDialogContent(noteTitle = "Weekend checklist", onConfirm = {}, onCancel = {})
}

@Preview(name = "Font scale 2x")
@Composable
private fun DeleteNoteDialogLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) {
    DeleteNoteDialogContent(noteTitle = "Weekend checklist", onConfirm = {}, onCancel = {})
}
