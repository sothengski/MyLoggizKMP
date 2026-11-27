package com.sothengski.myloggiz.feature.myloggiz.presentation.navigation

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.sothengski.myloggiz.core.designsystem.components.rememberSharedSearchField
import com.sothengski.myloggiz.feature.myloggiz.presentation.list.NotesListRoot
import com.sothengski.myloggiz.feature.myloggiz.presentation.note.NoteRoot

/** Set on the list's entry when the note screen deleted a note, so the list says "Note deleted". */
private const val NOTE_DELETED_KEY = "note_deleted"

/**
 * The notes list and the note screen. [onSearchClick] leads to the search
 * feature, which the app module wires up; [sharedTransitionScope] lets the
 * list's search entry morph into the search screen's field.
 */
fun NavGraphBuilder.myLoggizGraph(
    navController: NavController,
    onSearchClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
) {
    composable<NotesListRoute> { entry ->
        val noteDeleted by entry.savedStateHandle.getStateFlow(NOTE_DELETED_KEY, false).collectAsStateWithLifecycle()
        NotesListRoot(
            // Opening a note waits for the list to be resumed, so a double tap opens it once.
            onOpenNote = { noteId, isNew ->
                if (entry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    navController.navigate(NoteRoute(noteId, isNew))
                }
            },
            onSearchClick = onSearchClick,
            noteDeleted = noteDeleted,
            onNoteDeletedShown = { entry.savedStateHandle[NOTE_DELETED_KEY] = false },
            searchFieldModifier = rememberSharedSearchField(sharedTransitionScope, this),
        )
    }
    composable<NoteRoute> { entry ->
        NoteRoot(
            route = entry.toRoute<NoteRoute>(),
            onBack = dropUnlessResumed { navController.popBackStack() },
            // A deleted note always returns to the list, even when it was opened from search.
            onDeleted = dropUnlessResumed {
                navController.getBackStackEntry<NotesListRoute>().savedStateHandle[NOTE_DELETED_KEY] = true
                navController.popBackStack<NotesListRoute>(inclusive = false)
            },
        )
    }
}
