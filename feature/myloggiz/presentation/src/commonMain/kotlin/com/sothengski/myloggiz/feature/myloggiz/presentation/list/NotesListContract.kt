package com.sothengski.myloggiz.feature.myloggiz.presentation.list

import androidx.compose.runtime.Immutable
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.settings.ThemePreference
import com.sothengski.myloggiz.core.files.PickError
import com.sothengski.myloggiz.core.files.PickedFile
import com.sothengski.myloggiz.core.presentation.UiText
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.RelativeTime

/** One note on the list. [title] and [preview] are `""` when blank (the components show "Untitled" / "No text yet"). */
@Immutable
data class NoteListItemUi(
    val id: Long,
    val title: String,
    val preview: String,
    val edited: RelativeTime,
)

/**
 * The notes list: [pinned] notes (tiles, colours rotate by position) on top,
 * then [recent] notes by last edited. [isLoading] is true until the first load.
 * [themePreference] is the user's theme choice, for the theme toggle.
 */
@Immutable
data class NotesListState(
    val pinned: List<NoteListItemUi> = emptyList(),
    val recent: List<NoteListItemUi> = emptyList(),
    val isLoading: Boolean = true,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
) {
    val totalCount: Int get() = pinned.size + recent.size
    val isEmpty: Boolean get() = !isLoading && totalCount == 0
}

sealed interface NotesListAction {
    data object OnNewNoteClick : NotesListAction
    data class OnImportPicked(val result: Result<PickedFile?, PickError>) : NotesListAction

    /** The theme toggle was tapped while the app looked dark ([isDarkNow]) or light. */
    data class OnThemeToggleClick(val isDarkNow: Boolean) : NotesListAction
}

sealed interface NotesListEvent {
    /** A note was created; open it ([isNew] opens it in Edit, ready to type). */
    data class OpenNote(val noteId: Long, val isNew: Boolean) : NotesListEvent

    data class ShowMessage(val message: UiText, val isError: Boolean) : NotesListEvent
}
