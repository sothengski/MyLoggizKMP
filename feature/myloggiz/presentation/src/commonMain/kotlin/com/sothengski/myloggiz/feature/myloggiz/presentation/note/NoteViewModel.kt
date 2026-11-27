package com.sothengski.myloggiz.feature.myloggiz.presentation.note

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sothengski.myloggiz.core.designsystem.components.NoteMode
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.export_done
import com.sothengski.myloggiz.core.designsystem.generated.resources.export_failed
import com.sothengski.myloggiz.core.designsystem.generated.resources.pinned_message
import com.sothengski.myloggiz.core.designsystem.generated.resources.unpinned_message
import com.sothengski.myloggiz.core.designsystem.generated.resources.untitled_file
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownDocument
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.note.Note
import com.sothengski.myloggiz.core.domain.note.NoteLocalDataSource
import com.sothengski.myloggiz.core.domain.onFailure
import com.sothengski.myloggiz.core.domain.onSuccess
import com.sothengski.myloggiz.core.files.FileError
import com.sothengski.myloggiz.core.files.SavedFile
import com.sothengski.myloggiz.core.files.safeFileName
import com.sothengski.myloggiz.core.presentation.UiText
import com.sothengski.myloggiz.feature.myloggiz.domain.NoteWriter
import com.sothengski.myloggiz.feature.myloggiz.presentation.error.toLoadErrorText
import com.sothengski.myloggiz.feature.myloggiz.presentation.error.toWriteErrorText
import com.sothengski.myloggiz.feature.myloggiz.presentation.navigation.NoteRoute
import com.sothengski.myloggiz.feature.myloggiz.presentation.note.markdown.applyFormattingTool
import com.sothengski.myloggiz.feature.myloggiz.presentation.note.markdown.toggleChecklistLine
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.RelativeTime
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.TimeTicker
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * One note: reading in Preview, writing in Edit with autosave through
 * [NoteWriter], ticking checklists, and the More menu (pin, export, delete).
 *
 * [route] comes from the nav graph (passed with Koin `parametersOf`).
 * The title and text are taken from the database **once**. After that the
 * screen owns them: later emissions only update the pin and the edited time,
 * so a save that lands late can never overwrite newer typing or move the caret.
 */
class NoteViewModel(
    private val route: NoteRoute,
    private val savedStateHandle: SavedStateHandle,
    private val notes: NoteLocalDataSource,
    private val writer: NoteWriter,
    private val clock: Clock,
    private val timeZone: TimeZone,
    private val ticker: TimeTicker,
    private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val noteId = route.noteId

    private val _state = MutableStateFlow(
        NoteState(
            mode = savedStateHandle.get<String>(KEY_MODE)?.let(NoteMode::valueOf)
                ?: if (route.isNew) NoteMode.Edit else NoteMode.Preview,
            focusBodyRequested = route.isNew,
        ),
    )
    val state: StateFlow<NoteState> = _state.asStateFlow()

    private val _events = Channel<NoteEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var editedAt: Instant? = null
    private var isDeleting = false
    private var lastSaveFailed = false
    private var savedHideJob: Job? = null
    private var parseJob: Job? = null
    private var exportName: UiText? = null

    init {
        observeNote()
        observeSaves()
        viewModelScope.launch { ticker.ticks().collect { refreshEdited() } }
    }

    fun onAction(action: NoteAction) {
        when (action) {
            is NoteAction.OnTitleChange -> changeContent(title = action.title, body = _state.value.body)
            is NoteAction.OnBodyChange -> onBodyChange(action.body)
            is NoteAction.OnModeChange -> changeMode(action.mode)
            is NoteAction.OnTitleFocusChange -> _state.update { it.copy(isTitleFocused = action.isFocused) }
            is NoteAction.OnBodyFocusChange -> _state.update { it.copy(isBodyFocused = action.isFocused) }
            NoteAction.OnBodyFocusHandled -> _state.update { it.copy(focusBodyRequested = false) }
            is NoteAction.OnToolClick ->
                changeContent(_state.value.title, applyFormattingTool(_state.value.body, action.tool, action.placeholders))
            is NoteAction.OnChecklistToggle -> toggleChecklist(action.line, action.checked)
            NoteAction.OnMoreClick -> _state.update { it.copy(isMenuOpen = true) }
            NoteAction.OnMenuDismiss -> _state.update { it.copy(isMenuOpen = false) }
            NoteAction.OnPinToggleClick -> togglePin()
            NoteAction.OnExportClick -> startExport()
            is NoteAction.OnExportResult -> onExportResult(action.result)
            NoteAction.OnDeleteClick -> _state.update { it.copy(isMenuOpen = false, isDeleteDialogOpen = true) }
            NoteAction.OnDeleteDismiss -> _state.update { it.copy(isDeleteDialogOpen = false) }
            NoteAction.OnDeleteConfirm -> delete()
        }
    }

    private fun observeNote() {
        viewModelScope.launch {
            notes.observeNote(noteId).collect { result ->
                when (result) {
                    is Result.Error -> send(NoteEvent.ShowMessage(result.error.toLoadErrorText(), isError = true))
                    is Result.Success -> {
                        val note = result.data
                        if (note == null) {
                            if (!isDeleting) send(NoteEvent.Close)
                        } else {
                            onNoteEmitted(note)
                        }
                    }
                }
            }
        }
    }

    private fun onNoteEmitted(note: Note) {
        editedAt = note.editedAt
        val firstLoad = !_state.value.isLoaded
        _state.update { current ->
            val base = current.copy(isPinned = note.isPinned, edited = relativeEdited(note.editedAt))
            if (firstLoad) base.copy(isLoaded = true, title = note.title, body = TextFieldValue(note.body)) else base
        }
        if (firstLoad && _state.value.mode == NoteMode.Preview) parseDocument()
    }

    private fun observeSaves() {
        viewModelScope.launch {
            writer.saveResults.filter { it.noteId == noteId }.collect { saved ->
                when (val result = saved.result) {
                    is Result.Success -> {
                        lastSaveFailed = false
                        // Only while the four seconds after the last keystroke are still running.
                        if (savedHideJob?.isActive == true) _state.update { it.copy(isSaved = true) }
                    }
                    is Result.Error -> {
                        _state.update { it.copy(isSaved = false) }
                        // One message per run of failures, not one per keystroke.
                        if (!lastSaveFailed) send(NoteEvent.ShowMessage(result.error.toWriteErrorText(), isError = true))
                        lastSaveFailed = true
                    }
                }
            }
        }
    }

    private fun onBodyChange(body: TextFieldValue) {
        if (body.text == _state.value.body.text) {
            _state.update { it.copy(body = body) } // caret, selection or composition only
        } else {
            changeContent(_state.value.title, body)
        }
    }

    /** Applies typed or tool-made content, saves it and restarts the "Saved" timer. */
    private fun changeContent(title: String, body: TextFieldValue) {
        if (!_state.value.isLoaded || isDeleting) return
        _state.update { it.copy(title = title, body = body) }
        writer.save(noteId, title, body.text)
        savedHideJob?.cancel()
        savedHideJob = viewModelScope.launch {
            delay(SAVED_VISIBLE_MILLIS)
            _state.update { it.copy(isSaved = false) }
        }
    }

    private fun changeMode(mode: NoteMode) {
        savedStateHandle[KEY_MODE] = mode.name
        _state.update {
            it.copy(
                mode = mode,
                isSaved = false,
                isBodyFocused = if (mode == NoteMode.Preview) false else it.isBodyFocused,
                focusBodyRequested = mode == NoteMode.Edit,
            )
        }
        if (mode == NoteMode.Preview) parseDocument()
    }

    private fun toggleChecklist(line: Int, checked: Boolean) {
        val current = _state.value
        if (!current.isLoaded || isDeleting) return
        val newText = toggleChecklistLine(current.body.text, line, checked) ?: return
        _state.update { it.copy(body = TextFieldValue(newText)) }
        writer.save(noteId, current.title, newText)
        parseDocument()
    }

    private fun parseDocument() {
        val text = _state.value.body.text
        parseJob?.cancel()
        parseJob = viewModelScope.launch {
            val document = withContext(defaultDispatcher) { MarkdownDocument.parse(text) }
            _state.update { if (it.body.text == text) it.copy(document = document) else it }
        }
    }

    private fun togglePin() {
        val pin = !_state.value.isPinned
        _state.update { it.copy(isMenuOpen = false) }
        viewModelScope.launch {
            notes.setPinned(noteId, pin)
                .onSuccess {
                    val message = if (pin) Res.string.pinned_message else Res.string.unpinned_message
                    send(NoteEvent.ShowMessage(UiText.Resource(message), isError = false))
                }
                .onFailure { send(NoteEvent.ShowMessage(it.toWriteErrorText(), isError = true)) }
        }
    }

    private fun startExport() {
        val current = _state.value
        _state.update { it.copy(isMenuOpen = false) }
        val name = safeFileName("${current.title}.md")
            .takeIf { it.isNotEmpty() }
            ?.let { UiText.DynamicString(it) }
            ?: UiText.Resource(Res.string.untitled_file)
        exportName = name
        viewModelScope.launch { send(NoteEvent.StartExport(name, current.body.text.encodeToByteArray())) }
    }

    private fun onExportResult(result: Result<SavedFile?, FileError>) {
        viewModelScope.launch {
            when (result) {
                is Result.Success -> result.data?.let { saved ->
                    send(NoteEvent.ShowMessage(UiText.Resource(Res.string.export_done, arrayOf(saved.name)), isError = false))
                }
                is Result.Error -> {
                    val name: Any = exportName ?: UiText.Resource(Res.string.untitled_file)
                    send(NoteEvent.ShowMessage(UiText.Resource(Res.string.export_failed, arrayOf(name)), isError = true))
                }
            }
        }
    }

    private fun delete() {
        isDeleting = true
        _state.update { it.copy(isDeleteDialogOpen = false) }
        viewModelScope.launch {
            writer.delete(noteId)
                .onSuccess { send(NoteEvent.Deleted) }
                .onFailure { error ->
                    isDeleting = false
                    send(NoteEvent.ShowMessage(error.toWriteErrorText(), isError = true))
                }
        }
    }

    private fun refreshEdited() {
        val at = editedAt ?: return
        _state.update { it.copy(edited = relativeEdited(at)) }
    }

    private fun relativeEdited(at: Instant) = RelativeTime.between(at, clock.now(), timeZone)

    private suspend fun send(event: NoteEvent) = _events.send(event)

    private companion object {
        const val KEY_MODE = "note_mode"

        /** "Saved" shows for about four seconds after the last keystroke (NoteMeta README). */
        const val SAVED_VISIBLE_MILLIS = 4_000L
    }
}
