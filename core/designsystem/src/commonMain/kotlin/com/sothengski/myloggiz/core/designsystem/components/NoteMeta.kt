package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.pinned
import com.sothengski.myloggiz.core.designsystem.generated.resources.saved
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSizes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import org.jetbrains.compose.resources.stringResource

/**
 * The line under a note's title: a "Pinned" chip when [isPinned], then either
 * [editedLabel] ("Edited 35 min ago") or, while [isSaved] (about four seconds
 * after the last keystroke), a `c-primary` check and "Saved".
 */
@Composable
fun NoteMeta(
    isPinned: Boolean,
    editedLabel: String,
    isSaved: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.heightIn(min = ChipHeight),
        horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isPinned) {
            PinnedChip()
        }
        if (isSaved) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s1),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PocketIcon(
                    PocketIcons.Small.CheckCircle,
                    contentDescription = null,
                    size = PocketSizes.iconSmall,
                    tint = scheme.primary,
                )
                Text(
                    text = stringResource(Res.string.saved),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        } else {
            Text(
                text = editedLabel,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

/** 24dp pill, `c-primaryContainer`, 16dp pin + "Pinned" in `labelSmall` at 600. */
@Composable
private fun PinnedChip() {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = PocketShapes.full,
        color = scheme.primaryContainer,
        contentColor = scheme.onPrimaryContainer,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .height(ChipHeight)
                .padding(start = PocketSpacing.s2, end = ChipEndPadding),
            horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s1),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PocketIcon(PocketIcons.Small.Pin, contentDescription = null, size = PocketSizes.iconSmall)
            Text(
                text = stringResource(Res.string.pinned),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

private val ChipHeight = 24.dp
private val ChipEndPadding = 10.dp

@Composable
private fun NoteMetaStates() {
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s3)) {
        NoteMeta(isPinned = false, editedLabel = "Edited yesterday", isSaved = false)
        NoteMeta(isPinned = true, editedLabel = "Edited 35 min ago", isSaved = false)
        NoteMeta(isPinned = true, editedLabel = "Edited 35 min ago", isSaved = true)
        NoteMeta(isPinned = false, editedLabel = "Edited on Tuesday", isSaved = true)
    }
}

@Preview(name = "Not pinned, pinned, saving")
@Composable
private fun NoteMetaPreview() = PocketPreview { NoteMetaStates() }

@Preview(name = "Dark")
@Composable
private fun NoteMetaDarkPreview() = PocketPreview(darkTheme = true) { NoteMetaStates() }

@Preview(name = "Font scale 2x", widthDp = 360)
@Composable
private fun NoteMetaLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { NoteMetaStates() }
