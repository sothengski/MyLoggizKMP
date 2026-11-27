package com.sothengski.myloggiz.core.designsystem.markdown

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class ListMarkersTest {

    @Test
    fun `bullets go disc then ring then square and stay square deeper`() {
        assertThat((1..5).map(::bulletShape)).isEqualTo(
            listOf(BulletShape.Disc, BulletShape.Ring, BulletShape.Square, BulletShape.Square, BulletShape.Square),
        )
    }

    @Test
    fun `numbers go decimal then letters then roman numerals`() {
        assertThat(orderedMarker(3, depth = 1)).isEqualTo("3.")
        assertThat(orderedMarker(3, depth = 2)).isEqualTo("c.")
        assertThat(orderedMarker(3, depth = 3)).isEqualTo("iii.")
        assertThat(orderedMarker(3, depth = 7)).isEqualTo("iii.")
    }

    @Test
    fun `letters continue past z like spreadsheet columns`() {
        assertThat(listOf(1, 26, 27, 28, 52, 53, 702, 703).map { orderedMarker(it, 2) })
            .isEqualTo(listOf("a.", "z.", "aa.", "ab.", "az.", "ba.", "zz.", "aaa."))
    }

    @Test
    fun `roman numerals use subtractive pairs`() {
        assertThat(listOf(4, 9, 14, 40, 90, 400, 944, 1994, 3999).map { orderedMarker(it, 3) })
            .isEqualTo(listOf("iv.", "ix.", "xiv.", "xl.", "xc.", "cd.", "cmxliv.", "mcmxciv.", "mmmcmxcix."))
    }

    @Test
    fun `numbers the style cannot show fall back to digits`() {
        assertThat(orderedMarker(0, 2)).isEqualTo("0.")
        assertThat(orderedMarker(0, 3)).isEqualTo("0.")
        assertThat(orderedMarker(4000, 3)).isEqualTo("4000.")
        assertThat(orderedMarker(Int.MAX_VALUE, 2).length > 2).isEqualTo(true)
        assertThat(orderedMarker(0, 1)).isEqualTo("0.")
    }
}
