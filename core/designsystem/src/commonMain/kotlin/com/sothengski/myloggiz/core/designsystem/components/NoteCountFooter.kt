package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.note_count
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import org.jetbrains.compose.resources.pluralStringResource

/**
 * The end of the notes list: the count of all notes ("5 notes", "1 note") in
 * `labelSmall` `c-onSurfaceVariant`, centred between two `s-8` hairlines in
 * `c-outlineVariant` (NoteCard rules).
 */
@Composable
fun NoteCountFooter(
    count: Int,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = PocketSpacing.s4, end = PocketSpacing.s4, top = PocketSpacing.s6),
        horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s3, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(Modifier.width(PocketSpacing.s8), thickness = Hairline, color = scheme.outlineVariant)
        Text(
            text = pluralStringResource(Res.plurals.note_count, count, count),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
        )
        HorizontalDivider(Modifier.width(PocketSpacing.s8), thickness = Hairline, color = scheme.outlineVariant)
    }
}

private val Hairline = 1.dp

@Composable
private fun NoteCountStates() {
    Column {
        NoteCountFooter(count = 1)
        NoteCountFooter(count = 5)
    }
}

@Preview(name = "One note, several notes", widthDp = 360)
@Composable
private fun NoteCountFooterPreview() = PocketPreview { NoteCountStates() }

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun NoteCountFooterDarkPreview() = PocketPreview(darkTheme = true) { NoteCountStates() }

@Preview(name = "Font scale 2x", widthDp = 360)
@Composable
private fun NoteCountFooterLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { NoteCountStates() }
