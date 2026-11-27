package com.sothengski.myloggiz.feature.myloggiz.presentation.note

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.input.TextFieldValue
import com.sothengski.myloggiz.core.designsystem.components.FormattingTool
import com.sothengski.myloggiz.core.designsystem.components.NoteMode
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownDocument
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.files.FileError
import com.sothengski.myloggiz.core.files.SavedFile
import com.sothengski.myloggiz.core.presentation.UiText
import com.sothengski.myloggiz.feature.myloggiz.presentation.note.markdown.ToolPlaceholders
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.RelativeTime

/**
 * The note screen. [title] and [body] are loaded once and then owned by the
 * screen while the user types; [document] is [body] parsed for Preview.
 * [isSaved] is true for about four seconds after the last keystroke once the
 * change is saved. [focusBodyRequested] asks the screen to focus the text
 * (New note, or switching to Edit).
 */
@Immutable
data class NoteState(
    val mode: NoteMode,
    val isLoaded: Boolean = false,
    val title: String = "",
    val body: TextFieldValue = TextFieldValue(""),
    val document: MarkdownDocument = MarkdownDocument.parse(""),
    val isPinned: Boolean = false,
    val edited: RelativeTime = RelativeTime.JustNow,
    val isSaved: Boolean = false,
    val isBodyFocused: Boolean = false,
    val isTitleFocused: Boolean = false,
    val isMenuOpen: Boolean = false,
    val isDeleteDialogOpen: Boolean = false,
    val focusBodyRequested: Boolean = false,
) {
    /** The toolbar is only shown in Edit while the text (not the title) has focus. */
    val showToolbar: Boolean get() = mode == NoteMode.Edit && isBodyFocused && !isTitleFocused

    /** "Saved" replaces the edited time only while writing. */
    val showSaved: Boolean get() = mode == NoteMode.Edit && isSaved
}

sealed interface NoteAction {
    data class OnTitleChange(val title: String) : NoteAction
    data class OnBodyChange(val body: TextFieldValue) : NoteAction
    data class OnModeChange(val mode: NoteMode) : NoteAction
    data class OnTitleFocusChange(val isFocused: Boolean) : NoteAction
    data class OnBodyFocusChange(val isFocused: Boolean) : NoteAction
    data object OnBodyFocusHandled : NoteAction
    data class OnToolClick(val tool: FormattingTool, val placeholders: ToolPlaceholders) : NoteAction
    data class OnChecklistToggle(val line: Int, val checked: Boolean) : NoteAction
    data object OnMoreClick : NoteAction
    data object OnMenuDismiss : NoteAction
    data object OnPinToggleClick : NoteAction
    data object OnExportClick : NoteAction
    data class OnExportResult(val result: Result<SavedFile?, FileError>) : NoteAction
    data object OnDeleteClick : NoteAction
    data object OnDeleteDismiss : NoteAction
    data object OnDeleteConfirm : NoteAction
}

sealed interface NoteEvent {
    data class ShowMessage(val message: UiText, val isError: Boolean) : NoteEvent

    /** Open the system save screen for [bytes] under [suggestedName]. */
    class StartExport(val suggestedName: UiText, val bytes: ByteArray) : NoteEvent

    /** The note was deleted; go back to the list, which says so. */
    data object Deleted : NoteEvent

    /** The note no longer exists; go back. */
    data object Close : NoteEvent
}
