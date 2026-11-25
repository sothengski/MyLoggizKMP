package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
 * A search hit: the note [title] and a two-line [snippet] around the first
 * match, with every match highlighted (`c-primaryContainer`, `r-xs`). Layout
 * as [NoteCard]. Matches are char ranges (end inclusive) into [title] and
 * [snippet]; building the snippet and finding matches is the caller's job.
 * A blank title reads "Untitled", a blank snippet "No text yet".
 */
@Composable
fun SearchResult(
    title: String,
    titleMatches: List<IntRange>,
    snippet: String,
    snippetMatches: List<IntRange>,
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
                top = ResultTopPadding,
                bottom = PocketSpacing.s4,
            ),
            verticalArrangement = Arrangement.spacedBy(PocketSpacing.s1),
        ) {
            HighlightedText(
                text = title.ifBlank { stringResource(Res.string.untitled) },
                highlights = if (title.isBlank()) emptyList() else titleMatches,
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface,
                markColor = scheme.primaryContainer,
                markTextColor = scheme.onPrimaryContainer,
                maxLines = Int.MAX_VALUE,
            )
            HighlightedText(
                text = snippet.ifBlank { stringResource(Res.string.no_text_yet) },
                highlights = if (snippet.isBlank()) emptyList() else snippetMatches,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                markColor = scheme.primaryContainer,
                markTextColor = scheme.onPrimaryContainer,
                maxLines = 2,
            )
        }
    }
}

private val ResultTopPadding = 14.dp

@Composable
private fun SearchResultStates() {
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
        SearchResult(
            title = "Q4 planning call",
            titleMatches = listOf(3..6),
            snippet = "Owners for each launch need to be named by Friday. Budget review moves to the 12th",
            snippetMatches = emptyList(),
            onClick = {},
        )
        SearchResult(
            title = "Sourdough",
            titleMatches = emptyList(),
            snippet = "…the starter overnight, then proof for 4 hours. Shape and proof again in the fridge before baking at 250°C",
            snippetMatches = listOf(29..33, 58..62),
            onClick = {},
        )
        SearchResult(
            title = "",
            titleMatches = emptyList(),
            snippet = "",
            snippetMatches = emptyList(),
            onClick = {},
        )
    }
}

@Preview(name = "Title match, text match, untitled + empty", widthDp = 360)
@Composable
private fun SearchResultPreview() = PocketPreview { SearchResultStates() }

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun SearchResultDarkPreview() = PocketPreview(darkTheme = true) { SearchResultStates() }

@Preview(name = "Font scale 2x", widthDp = 360)
@Composable
private fun SearchResultLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { SearchResultStates() }
