package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.empty_no_results_text
import com.sothengski.myloggiz.core.designsystem.generated.resources.empty_no_results_title
import com.sothengski.myloggiz.core.designsystem.generated.resources.empty_notes_text
import com.sothengski.myloggiz.core.designsystem.generated.resources.empty_notes_title
import com.sothengski.myloggiz.core.designsystem.generated.resources.empty_search_text
import com.sothengski.myloggiz.core.designsystem.generated.resources.empty_search_title
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSizes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import org.jetbrains.compose.resources.stringResource

/** The three designed empty states. */
sealed interface EmptyStateKind {
    /** Notes list with no notes. */
    data object NoNotes : EmptyStateKind

    /** Search screen before anything is typed. */
    data object SearchStart : EmptyStateKind

    /** Search with no hits for [query]. */
    data class NoResults(val query: String) : EmptyStateKind
}

/**
 * Centred message for a screen with nothing to show: an 88dp
 * `c-primaryContainer` square (`r-xxl`) with a 40dp icon, a `titleLarge`
 * heading and a `bodyMedium` line at most 30 characters wide.
 */
@Composable
fun EmptyState(
    kind: EmptyStateKind,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val bodyStyle = MaterialTheme.typography.bodyMedium
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val bodyMaxWidth = remember(bodyStyle, density) {
        with(density) { measurer.measure(ThirtyCharacters, bodyStyle).size.width.toDp() }
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PocketSpacing.s8, vertical = PocketSpacing.s12),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PocketSpacing.s2),
    ) {
        Surface(
            modifier = Modifier
                .padding(bottom = PocketSpacing.s3)
                .size(ArtSize),
            shape = PocketShapes.xxl,
            color = scheme.primaryContainer,
            contentColor = scheme.onPrimaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) {
                PocketIcon(kind.icon, contentDescription = null, size = PocketSizes.iconLarge)
            }
        }
        Text(
            text = kind.title(),
            style = MaterialTheme.typography.titleLarge,
            color = scheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = kind.text(),
            modifier = Modifier.widthIn(max = bodyMaxWidth),
            style = bodyStyle,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private val ArtSize = 88.dp

/** CSS `30ch`: thirty "0" glyphs in the body style. */
private val ThirtyCharacters = "0".repeat(30)

private val EmptyStateKind.icon: ImageVector
    get() = when (this) {
        EmptyStateKind.NoNotes -> PocketIcons.Large.Note
        EmptyStateKind.SearchStart -> PocketIcons.Large.Search
        is EmptyStateKind.NoResults -> PocketIcons.Large.SearchOff
    }

@Composable
private fun EmptyStateKind.title(): String = when (this) {
    EmptyStateKind.NoNotes -> stringResource(Res.string.empty_notes_title)
    EmptyStateKind.SearchStart -> stringResource(Res.string.empty_search_title)
    is EmptyStateKind.NoResults -> stringResource(Res.string.empty_no_results_title, query)
}

@Composable
private fun EmptyStateKind.text(): String = when (this) {
    EmptyStateKind.NoNotes -> stringResource(Res.string.empty_notes_text)
    EmptyStateKind.SearchStart -> stringResource(Res.string.empty_search_text)
    is EmptyStateKind.NoResults -> stringResource(Res.string.empty_no_results_text)
}

@Preview(name = "No notes", widthDp = 393)
@Composable
private fun EmptyNoNotesPreview() = PocketPreview { EmptyState(EmptyStateKind.NoNotes) }

@Preview(name = "Search: start", widthDp = 393)
@Composable
private fun EmptySearchStartPreview() = PocketPreview { EmptyState(EmptyStateKind.SearchStart) }

@Preview(name = "Search: no results", widthDp = 393)
@Composable
private fun EmptyNoResultsPreview() = PocketPreview { EmptyState(EmptyStateKind.NoResults("sourdouhg")) }

@Preview(name = "No results, long query", widthDp = 393)
@Composable
private fun EmptyNoResultsLongPreview() = PocketPreview {
    EmptyState(EmptyStateKind.NoResults("an unusually long query someone pasted in"))
}

@Preview(name = "No notes, dark", widthDp = 393)
@Composable
private fun EmptyNoNotesDarkPreview() = PocketPreview(darkTheme = true) { EmptyState(EmptyStateKind.NoNotes) }

@Preview(name = "No results, dark", widthDp = 393)
@Composable
private fun EmptyNoResultsDarkPreview() = PocketPreview(darkTheme = true) { EmptyState(EmptyStateKind.NoResults("sourdouhg")) }

@Preview(name = "Font scale 2x", widthDp = 393)
@Composable
private fun EmptyStateLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { EmptyState(EmptyStateKind.NoNotes) }
