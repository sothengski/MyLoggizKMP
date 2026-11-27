package com.sothengski.myloggiz.feature.search.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_disk_full
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_load_failed
import com.sothengski.myloggiz.core.designsystem.markdown.markdownPlainText
import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.note.NoteLocalDataSource
import com.sothengski.myloggiz.core.presentation.UiText
import com.sothengski.myloggiz.feature.search.domain.SearchableNote
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingCommand
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Search: every note's Markdown is stripped once each time the notes change,
 * then each keystroke matches the query against titles and that text (see
 * [searchResultsUi]), only while the screen is collecting [state]. The query
 * survives process death; [defaultDispatcher] runs the parsing and matching
 * off the main thread.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val savedStateHandle: SavedStateHandle,
    notes: NoteLocalDataSource,
    defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val query = MutableStateFlow(savedStateHandle.get<String>(KEY_QUERY).orEmpty())

    private val _state = MutableStateFlow(SearchState(query = query.value, results = initialResults(query.value)))
    val state: StateFlow<SearchState> = _state.asStateFlow()

    private val _events = Channel<SearchEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** Each note with its Markdown stripped; an empty list once the notes can't be read. */
    private val searchableNotes = notes.observeNotes()
        .map { result ->
            when (result) {
                is Result.Success -> result.data.map { SearchableNote(it.id, it.title, markdownPlainText(it.body), it.editedAt) }
                is Result.Error -> {
                    _events.send(SearchEvent.ShowError(result.error.toLoadErrorText()))
                    emptyList()
                }
            }
        }
        .flowOn(defaultDispatcher)

    /** Results for each query and notes change. A newer keystroke cancels matching still running for an older one. */
    private val results = combine(query, searchableNotes) { query, notes -> query to notes }
        .mapLatest { (query, notes) -> query to searchResultsUi(query, notes) }
        .flowOn(defaultDispatcher)

    init {
        viewModelScope.launch {
            // Match only while the screen is shown: a note opened from here autosaves on every
            // keystroke, and search shouldn't re-parse every note for each of those saves.
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS)
                .command(_state.subscriptionCount)
                .distinctUntilChanged()
                .flatMapLatest { command -> if (command == SharingCommand.START) results else emptyFlow() }
                .collect { (query, results) ->
                    // Drop results for a query the user has already typed past.
                    _state.update { if (it.query == query) it.copy(results = results) else it }
                }
        }
    }

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.OnQueryChange -> changeQuery(action.query)
            SearchAction.OnFieldFocusHandled -> _state.update { it.copy(focusFieldRequested = false) }
        }
    }

    private fun changeQuery(newQuery: String) {
        savedStateHandle[KEY_QUERY] = newQuery
        // The field updates at once; a blank query needs no matching, so Start shows at once too.
        _state.update {
            it.copy(query = newQuery, results = if (newQuery.isBlank()) SearchResultsUi.Start else it.results)
        }
        query.value = newQuery
    }

    private fun DataError.Local.toLoadErrorText(): UiText = when (this) {
        DataError.Local.DISK_FULL -> UiText.Resource(Res.string.error_disk_full)
        DataError.Local.NOT_FOUND, DataError.Local.UNKNOWN -> UiText.Resource(Res.string.error_load_failed)
    }

    private companion object {
        const val KEY_QUERY = "query"

        /** Keep matching through a rotation; stop once the screen is off screen. */
        const val STOP_TIMEOUT_MILLIS = 5_000L

        fun initialResults(query: String): SearchResultsUi =
            if (query.isBlank()) SearchResultsUi.Start else SearchResultsUi.Loading
    }
}
