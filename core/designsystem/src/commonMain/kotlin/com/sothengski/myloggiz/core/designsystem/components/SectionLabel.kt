package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing

/**
 * Group heading in lists ("Pinned", "Recent", "In titles", "In note text"):
 * `labelMedium` in `c-onSurfaceVariant`, `s-5` top, `s-4` sides, `s-2` bottom.
 * Sentence case, no counts. Show it only when its group has items.
 */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .semantics { heading() }
            .padding(
                start = PocketSpacing.s4,
                end = PocketSpacing.s4,
                top = PocketSpacing.s5,
                bottom = PocketSpacing.s2,
            ),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SectionLabels() {
    Column {
        SectionLabel("Pinned")
        SectionLabel("Recent")
        SectionLabel("In titles")
        SectionLabel("In note text")
    }
}

@Preview(name = "Notes list and search labels", widthDp = 360)
@Composable
private fun SectionLabelPreview() = PocketPreview { SectionLabels() }

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun SectionLabelDarkPreview() = PocketPreview(darkTheme = true) { SectionLabels() }
