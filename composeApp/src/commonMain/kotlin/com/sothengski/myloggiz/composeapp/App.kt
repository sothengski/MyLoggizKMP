package com.sothengski.myloggiz.composeapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.sothengski.myloggiz.core.designsystem.theme.MyLoggizTheme
import com.sothengski.myloggiz.feature.myloggiz.presentation.navigation.NoteRoute
import com.sothengski.myloggiz.feature.myloggiz.presentation.navigation.NotesListRoute
import com.sothengski.myloggiz.feature.myloggiz.presentation.navigation.myLoggizGraph
import com.sothengski.myloggiz.feature.search.presentation.navigation.SearchRoute
import com.sothengski.myloggiz.feature.search.presentation.navigation.searchGraph

/** Root of the shared UI: the Pocket theme (light or dark from the system) and the app's screens. */
@Composable
fun App() {
    MyLoggizTheme {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = NotesListRoute) {
                myLoggizGraph(
                    navController = navController,
                    // Single top: a double tap opens search once.
                    onSearchClick = { navController.navigate(SearchRoute) { launchSingleTop = true } },
                )
                // Back from a note opened here returns to search; deleting it returns to the list.
                searchGraph(
                    navController = navController,
                    onOpenNote = { noteId -> navController.navigate(NoteRoute(noteId)) },
                )
            }
        }
    }
}
