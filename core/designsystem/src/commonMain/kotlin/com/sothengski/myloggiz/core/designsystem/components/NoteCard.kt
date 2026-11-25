package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.no_text_yet
import com.sothengski.myloggiz.core.designsystem.generated.resources.untitled
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.designsystem.theme.pocketFocusRing
import org.jetbrains.compose.resources.stringResource

/**
 * Card for an unpinned note in Recent: `c-surface`, `r-lg`, 14/16dp padding.
 * One-line `titleSmall` title with [editedLabel] ("35 min ago") on the same
 * baseline, then a two-line `bodyMedium` [preview] with Markdown already stripped.
 *
 * A blank [title] shows "Untitled" in `c-onSurfaceVariant`; a blank [preview]
 * shows "No text yet" in italic. Cards stack with an `s-2` gap, no dividers.
 */
@Composable
fun NoteCard(
    title: String,
    preview: String,
    editedLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .pocketFocusRing(PocketShapes.lg, scheme.primary),
        shape = PocketShapes.lg,
        colors = CardDefaults.cardColors(
            containerColor = scheme.surfaceContainerLowest,
            contentColor = scheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(
                start = PocketSpacing.s4,
                end = PocketSpacing.s4,
                top = CardTopPadding,
                bottom = PocketSpacing.s4,
            ),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
                Text(
                    text = title.ifBlank { stringResource(Res.string.untitled) },
                    modifier = Modifier
                        .weight(1f)
                        .alignByBaseline(),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (title.isBlank()) scheme.onSurfaceVariant else scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = editedLabel,
                    modifier = Modifier.alignByBaseline(),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Text(
                text = preview.ifBlank { stringResource(Res.string.no_text_yet) },
                modifier = Modifier.padding(top = PocketSpacing.s1),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                fontStyle = if (preview.isBlank()) FontStyle.Italic else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val CardTopPadding = 14.dp

@Composable
private fun NoteCardStates() {
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
        NoteCard(
            title = "Q4 planning call",
            preview = "Owners for each launch need to be named by Friday. Budget review moves to the 12th Ask Dana for the hiring plan",
            editedLabel = "Yesterday",
            onClick = {},
        )
        NoteCard(title = "", preview = "Owners for each launch need to be named by Friday.", editedLabel = "Yesterday", onClick = {})
        NoteCard(title = "Ideas", preview = "", editedLabel = "Just now", onClick = {})
        NoteCard(
            title = "A very long note title that cannot fit on a single line of the card",
            preview = "Short preview",
            editedLabel = "Nov 2",
            onClick = {},
        )
    }
}

@Preview(name = "Default, untitled, no text, long title", widthDp = 360)
@Composable
private fun NoteCardPreview() = PocketPreview { NoteCardStates() }

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun NoteCardDarkPreview() = PocketPreview(darkTheme = true) { NoteCardStates() }

@Preview(name = "Font scale 2x", widthDp = 360)
@Composable
private fun NoteCardLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { NoteCardStates() }
