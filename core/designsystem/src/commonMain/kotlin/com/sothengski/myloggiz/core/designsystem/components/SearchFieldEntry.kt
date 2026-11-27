package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.designsystem.theme.pocketFocusRing

/**
 * The search field's look as a button, on the notes list: the empty
 * [SearchField] (icon and "Search notes", no Clear, no caret) that opens the
 * search screen. Pressed and focused use the shared state layer and the 2dp
 * inset `c-primary` ring. Give the entry and the search screen's field the
 * same [rememberSharedSearchField] modifier so one morphs into the other.
 */
@Composable
fun SearchFieldEntry(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .pocketFocusRing(PocketShapes.full, scheme.primary),
        shape = PocketShapes.full,
        color = scheme.surfaceContainerLowest,
        contentColor = scheme.onSurfaceVariant,
    ) {
        SearchPillLayout(modifier = Modifier, text = { SearchPlaceholder() })
    }
}

@Composable
private fun SearchFieldEntryAndField() {
    // The entry above the empty field it opens: the two must look the same.
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s3)) {
        SearchFieldEntry(onClick = {})
        SearchField(query = "", onQueryChange = {})
    }
}

@Preview(name = "Entry, above the empty field", widthDp = 360)
@Composable
private fun SearchFieldEntryPreview() = PocketPreview { SearchFieldEntryAndField() }

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun SearchFieldEntryDarkPreview() = PocketPreview(darkTheme = true) { SearchFieldEntryAndField() }

@Preview(name = "Font scale 2x", widthDp = 360)
@Composable
private fun SearchFieldEntryLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { SearchFieldEntryAndField() }

@Preview(name = "Compact width", widthDp = 320)
@Composable
private fun SearchFieldEntryCompactPreview() = PocketPreview { SearchFieldEntryAndField() }
