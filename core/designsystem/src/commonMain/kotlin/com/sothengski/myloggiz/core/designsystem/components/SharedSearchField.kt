package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SharedTransitionScope.OverlayClip
import androidx.compose.animation.SharedTransitionScope.ResizeMode.Companion.RemeasureToBounds
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sothengski.myloggiz.core.designsystem.theme.PocketMotion
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes

/**
 * The modifier that morphs the notes list's [SearchFieldEntry] into the search
 * screen's [SearchField] and back (SearchField README, *Motion*): the pill's
 * position, width and shape move together over [PocketMotion.SEARCH_OPEN_MILLIS]
 * with standard easing while its contents cross-fade.
 *
 * Call it in each screen's navigation destination, where
 * [animatedVisibilityScope] is the destination's `AnimatedContentScope`, and
 * put the result on the entry and on the field. Previews pass nothing.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun rememberSharedSearchField(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
): Modifier = with(sharedTransitionScope) {
    Modifier.sharedBounds(
        sharedContentState = rememberSharedContentState(key = SHARED_SEARCH_FIELD_KEY),
        animatedVisibilityScope = animatedVisibilityScope,
        enter = fadeIn(tween(PocketMotion.SEARCH_OPEN_MILLIS, easing = PocketMotion.StandardEasing)),
        exit = fadeOut(tween(PocketMotion.SEARCH_OPEN_MILLIS, easing = PocketMotion.StandardEasing)),
        boundsTransform = SearchFieldBoundsTransform,
        // The placeholder and icon keep their place while the pill narrows.
        resizeMode = RemeasureToBounds,
        clipInOverlayDuringTransition = OverlayClip(PocketShapes.full),
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
private val SearchFieldBoundsTransform = BoundsTransform { _, _ ->
    tween(PocketMotion.SEARCH_OPEN_MILLIS, easing = PocketMotion.StandardEasing)
}

private const val SHARED_SEARCH_FIELD_KEY = "pocket-search-field"
