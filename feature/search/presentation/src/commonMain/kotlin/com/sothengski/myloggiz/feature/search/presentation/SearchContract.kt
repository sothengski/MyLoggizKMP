package com.sothengski.myloggiz.feature.search.presentation

import androidx.compose.runtime.Immutable
import com.sothengski.myloggiz.core.presentation.UiText

/**
 * One result. [title] and [snippet] are `""` when blank (the component shows
 * "Untitled" / "No text yet"); matches are end-inclusive char ranges into each.
 */
@Immutable
data class SearchHitUi(
    val noteId: Long,
    val title: String,
    val titleMatches: List<IntRange>,
    val snippet: String,
    val snippetMatches: List<IntRange>,
)

/** What the results area shows. */
@Immutable
sealed interface SearchResultsUi {
    /** Nothing typed yet (or only spaces): "Search your notes". */
    data object Start : SearchResultsUi

    /** A query was typed but the notes haven't loaded yet: nothing is shown. */
    data object Loading : SearchResultsUi

    /** Title matches first, then notes whose text matches. At least one list is non-empty. */
    data class Found(val inTitles: List<SearchHitUi>, val inText: List<SearchHitUi>) : SearchResultsUi

    /** Nothing matches the (trimmed) [query]. */
    data class NoResults(val query: String) : SearchResultsUi
}

/**
 * The search screen: the field's [query] exactly as typed, and the results for it.
 * [focusFieldRequested] is true until the field has been focused once, so
 * coming back from a note doesn't open the keyboard again.
 */
@Immutable
data class SearchState(
    val query: String = "",
    val results: SearchResultsUi = SearchResultsUi.Start,
    val focusFieldRequested: Boolean = true,
)

sealed interface SearchAction {
    data class OnQueryChange(val query: String) : SearchAction

    /** The screen focused the field after [SearchState.focusFieldRequested]. */
    data object OnFieldFocusHandled : SearchAction
}

sealed interface SearchEvent {
    /** The notes couldn't be read. */
    data class ShowError(val message: UiText) : SearchEvent
}
