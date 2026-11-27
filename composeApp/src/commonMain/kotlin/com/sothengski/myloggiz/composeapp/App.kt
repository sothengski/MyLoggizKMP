package com.sothengski.myloggiz.composeapp

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.sothengski.myloggiz.core.designsystem.theme.MyLoggizTheme
import com.sothengski.myloggiz.core.designsystem.theme.PocketMotion
import com.sothengski.myloggiz.core.designsystem.theme.SystemUiTheme
import com.sothengski.myloggiz.core.domain.settings.ThemePreference
import com.sothengski.myloggiz.core.domain.settings.ThemeSettings
import com.sothengski.myloggiz.feature.myloggiz.presentation.navigation.NoteRoute
import com.sothengski.myloggiz.feature.myloggiz.presentation.navigation.NotesListRoute
import com.sothengski.myloggiz.feature.myloggiz.presentation.navigation.myLoggizGraph
import com.sothengski.myloggiz.feature.search.presentation.navigation.SearchRoute
import com.sothengski.myloggiz.feature.search.presentation.navigation.searchGraph
import org.koin.compose.koinInject

/**
 * Root of the shared UI: the Pocket theme and the app's screens. The theme
 * follows the system until the user picks one with the notes list's toggle.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun App(themeSettings: ThemeSettings = koinInject()) {
    val themePreference by themeSettings.preference.collectAsStateWithLifecycle()
    val darkTheme = themePreference.isDark(systemIsDark = isSystemInDarkTheme())
    SystemUiTheme(darkTheme = darkTheme, followsSystem = themePreference == ThemePreference.SYSTEM)
    MyLoggizTheme(darkTheme = darkTheme) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            val navController = rememberNavController()
            // The notes list's search entry morphs into the search screen's field.
            SharedTransitionLayout {
                NavHost(
                    navController = navController,
                    startDestination = NotesListRoute,
                    enterTransition = { if (involvesSearch()) SearchFadeIn else DefaultFadeIn },
                    exitTransition = { if (involvesSearch()) SearchFadeOut else DefaultFadeOut },
                ) {
                    myLoggizGraph(
                        navController = navController,
                        // Single top: a double tap opens search once.
                        onSearchClick = { navController.navigate(SearchRoute) { launchSingleTop = true } },
                        sharedTransitionScope = this@SharedTransitionLayout,
                    )
                    // Back from a note opened here returns to search; deleting it returns to the list.
                    searchGraph(
                        navController = navController,
                        onOpenNote = { noteId -> navController.navigate(NoteRoute(noteId)) },
                        sharedTransitionScope = this@SharedTransitionLayout,
                    )
                }
            }
        }
    }
}

/**
 * Whether search is opening or closing. The screens then fade over the same
 * 250ms as the field's morph (SearchField README, *Motion*); a longer fade on
 * either side would hold the transition open after the field has landed.
 */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.involvesSearch(): Boolean =
    initialState.destination.hasRoute<SearchRoute>() || targetState.destination.hasRoute<SearchRoute>()

private val SearchFadeIn: EnterTransition = fadeIn(tween(PocketMotion.SEARCH_OPEN_MILLIS, easing = PocketMotion.StandardEasing))
private val SearchFadeOut: ExitTransition = fadeOut(tween(PocketMotion.SEARCH_OPEN_MILLIS, easing = PocketMotion.StandardEasing))

/** Navigation's own defaults, kept for the list and note screens. */
private val DefaultFadeIn: EnterTransition = fadeIn(tween(DEFAULT_FADE_MILLIS))
private val DefaultFadeOut: ExitTransition = fadeOut(tween(DEFAULT_FADE_MILLIS))
private const val DEFAULT_FADE_MILLIS = 700
