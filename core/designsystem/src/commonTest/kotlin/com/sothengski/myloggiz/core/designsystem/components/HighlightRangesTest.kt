package com.sothengski.myloggiz.core.designsystem.components

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import kotlin.test.Test

class HighlightRangesTest {

    @Test
    fun `ranges inside the text are kept as they are`() {
        assertThat(listOf(0..3, 5..9).clampedTo(10)).containsExactly(0..3, 5..9)
    }

    @Test
    fun `ranges running past either end are trimmed to the text`() {
        assertThat(listOf(-3..2, 8..40).clampedTo(10)).containsExactly(0..2, 8..9)
    }

    @Test
    fun `ranges wholly outside the text or reversed are dropped`() {
        assertThat(listOf(10..12, -5..-1, 6..4, Int.MIN_VALUE..-1).clampedTo(10)).isEmpty()
    }

    @Test
    fun `nothing can be highlighted in empty text`() {
        assertThat(listOf(0..0, 0..Int.MAX_VALUE).clampedTo(0)).isEmpty()
    }

    @Test
    fun `huge ranges do not overflow`() {
        assertThat(listOf(Int.MIN_VALUE..Int.MAX_VALUE).clampedTo(4)).containsExactly(0..3)
    }
}
