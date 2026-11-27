package com.sothengski.myloggiz.feature.search.presentation

import com.sothengski.myloggiz.feature.search.domain.SearchHit
import com.sothengski.myloggiz.feature.search.domain.SearchableNote
import com.sothengski.myloggiz.feature.search.domain.searchNotes

/** What the results area shows for [query] (as typed) over [notes]. */
internal fun searchResultsUi(query: String, notes: List<SearchableNote>): SearchResultsUi {
    if (query.isBlank()) return SearchResultsUi.Start
    val results = searchNotes(notes, query)
    return if (results.isEmpty) {
        SearchResultsUi.NoResults(query.trim())
    } else {
        SearchResultsUi.Found(results.inTitles.map { it.toUi() }, results.inText.map { it.toUi() })
    }
}

private fun SearchHit.toUi() = SearchHitUi(noteId, title, titleMatches, snippet, snippetMatches)
