package com.sothengski.myloggiz.feature.search.presentation.navigation

import androidx.compose.animation.SharedTransitionScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sothengski.myloggiz.core.designsystem.components.rememberSharedSearchField
import com.sothengski.myloggiz.feature.search.presentation.SearchRoot

/**
 * The search screen. [onOpenNote] opens a result in the notes feature, which
 * the app module wires up; Back pops the screen. [sharedTransitionScope] lets
 * the notes list's search entry morph into this screen's field.
 */
fun NavGraphBuilder.searchGraph(
    navController: NavController,
    onOpenNote: (noteId: Long) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
) {
    composable<SearchRoute> { entry ->
        SearchRoot(
            // Opening a result waits for the screen to be resumed, so a double tap opens it once.
            onOpenNote = { noteId ->
                if (entry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) onOpenNote(noteId)
            },
            onBack = dropUnlessResumed { navController.popBackStack() },
            searchFieldModifier = rememberSharedSearchField(sharedTransitionScope, this),
        )
    }
}
