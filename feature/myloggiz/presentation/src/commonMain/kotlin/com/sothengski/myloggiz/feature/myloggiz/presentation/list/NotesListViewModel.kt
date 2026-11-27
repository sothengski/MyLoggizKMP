package com.sothengski.myloggiz.feature.myloggiz.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sothengski.myloggiz.core.designsystem.error.toLoadErrorText
import com.sothengski.myloggiz.core.designsystem.error.toWriteErrorText
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.import_done
import com.sothengski.myloggiz.core.designsystem.generated.resources.import_failed_too_large
import com.sothengski.myloggiz.core.designsystem.generated.resources.import_failed_unreadable
import com.sothengski.myloggiz.core.designsystem.generated.resources.untitled
import com.sothengski.myloggiz.core.designsystem.generated.resources.untitled_file
import com.sothengski.myloggiz.core.designsystem.markdown.markdownPlainText
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.map
import com.sothengski.myloggiz.core.domain.note.Note
import com.sothengski.myloggiz.core.domain.note.NoteLocalDataSource
import com.sothengski.myloggiz.core.domain.onFailure
import com.sothengski.myloggiz.core.domain.onSuccess
import com.sothengski.myloggiz.core.domain.settings.ThemePreference
import com.sothengski.myloggiz.core.domain.settings.ThemeSettings
import com.sothengski.myloggiz.core.files.FileError
import com.sothengski.myloggiz.core.files.PickError
import com.sothengski.myloggiz.core.files.PickedFile
import com.sothengski.myloggiz.core.presentation.UiText
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.RelativeTime
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.TimeTicker
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone

/**
 * Notes list: every note, pinned first, with previews stripped of Markdown
 * and times that refresh each minute; creating and importing notes; the
 * theme toggle, which saves the user's choice in [themeSettings].
 * [defaultDispatcher] runs Markdown parsing and file decoding off the main thread.
 */
class NotesListViewModel(
    private val notes: NoteLocalDataSource,
    private val clock: Clock,
    private val timeZone: TimeZone,
    ticker: TimeTicker,
    private val defaultDispatcher: CoroutineDispatcher,
    private val themeSettings: ThemeSettings,
) : ViewModel() {

    private val _events = Channel<NotesListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** Previews are parsed only when the notes change, not on every tick. */
    private val parsedNotes = notes.observeNotes()
        .map { result -> result.map { list -> list.map { ParsedNote(it, markdownPlainText(it.body)) } } }
        .flowOn(defaultDispatcher)
        .onEach { result ->
            if (result is Result.Error) _events.send(NotesListEvent.ShowMessage(result.error.toLoadErrorText(), isError = true))
        }

    val state: StateFlow<NotesListState> = combine(
        parsedNotes,
        ticker.ticks().onStart { emit(Unit) },
        themeSettings.preference,
    ) { result, _, theme ->
        when (result) {
            is Result.Success -> result.data.toState().copy(themePreference = theme)
            is Result.Error -> NotesListState(isLoading = false, themePreference = theme)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        NotesListState(themePreference = themeSettings.preference.value),
    )

    fun onAction(action: NotesListAction) {
        when (action) {
            NotesListAction.OnNewNoteClick -> createNote()
            is NotesListAction.OnImportPicked -> import(action.result)
            is NotesListAction.OnThemeToggleClick ->
                themeSettings.setPreference(ThemePreference.toggledFrom(action.isDarkNow))
        }
    }

    private fun createNote() {
        viewModelScope.launch {
            notes.createNote(title = "", body = "")
                .onSuccess { id -> _events.send(NotesListEvent.OpenNote(id, isNew = true)) }
                .onFailure { error -> showMessage(error.toWriteErrorText(), isError = true) }
        }
    }

    private fun import(result: Result<PickedFile?, PickError>) {
        viewModelScope.launch {
            when (result) {
                is Result.Success -> result.data?.let { importFile(it) } // null: the user cancelled
                is Result.Error -> showMessage(result.error.toMessage(), isError = true)
            }
        }
    }

    private suspend fun importFile(file: PickedFile) {
        val note = withContext(defaultDispatcher) { importedNote(file) }
        if (note == null) {
            showMessage(UiText.Resource(Res.string.import_failed_unreadable, arrayOf(file.displayName())), isError = true)
            return
        }
        notes.createNote(note.title, note.body)
            .onSuccess {
                val title: Any = note.title.ifBlank { UiText.Resource(Res.string.untitled) }
                showMessage(UiText.Resource(Res.string.import_done, arrayOf(title)), isError = false)
            }
            .onFailure { error -> showMessage(error.toWriteErrorText(), isError = true) }
    }

    private fun PickError.toMessage(): UiText {
        val fileName: Any = name?.takeIf { it.isNotBlank() } ?: UiText.Resource(Res.string.untitled_file)
        return when (reason) {
            FileError.TOO_LARGE -> UiText.Resource(Res.string.import_failed_too_large, arrayOf(fileName))
            FileError.READ_FAILED, FileError.WRITE_FAILED -> UiText.Resource(Res.string.import_failed_unreadable, arrayOf(fileName))
        }
    }

    private fun PickedFile.displayName(): Any = name.takeIf { it.isNotBlank() } ?: UiText.Resource(Res.string.untitled_file)

    private suspend fun showMessage(message: UiText, isError: Boolean) {
        _events.send(NotesListEvent.ShowMessage(message, isError))
    }

    private fun List<ParsedNote>.toState(): NotesListState {
        val now = clock.now()
        val (pinned, recent) = map { it.toUi(now) to it.note.isPinned }.partition { it.second }
        return NotesListState(pinned = pinned.map { it.first }, recent = recent.map { it.first }, isLoading = false)
    }

    private fun ParsedNote.toUi(now: kotlin.time.Instant) = NoteListItemUi(
        id = note.id,
        title = note.title,
        preview = preview,
        edited = RelativeTime.between(note.editedAt, now, timeZone),
    )

    private class ParsedNote(val note: Note, val preview: String)

    private companion object {
        /** Keep collecting through a rotation; stop (and stop parsing) once the list is off screen. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
