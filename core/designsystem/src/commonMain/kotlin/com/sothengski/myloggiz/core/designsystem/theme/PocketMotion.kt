package com.sothengski.myloggiz.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/** Pocket's motion (SearchField README, *Motion*). */
object PocketMotion {
    /** Material 3 standard easing, `cubic-bezier(.2, 0, 0, 1)`. */
    val StandardEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** Opening and closing search: the field's morph and the screens' fades. */
    const val SEARCH_OPEN_MILLIS = 250
}
