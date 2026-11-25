package com.sothengski.myloggiz.core.designsystem.theme

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class MyLoggizColorsTest {

    private val colors = PocketLightExtraColors

    @Test
    fun `pin tiles rotate peach then sage then sky then butter in pin order`() {
        val expected = listOf(colors.pinPeach, colors.pinSage, colors.pinSky, colors.pinButter)
        (0 until 12).forEach { position ->
            assertThat(colors.pinTile(position), name = "position=$position")
                .isEqualTo(expected[position % 4])
        }
    }

    @Test
    fun `pin tile colour never fails on extreme or negative positions`() {
        assertThat(colors.pinTile(Int.MAX_VALUE)).isEqualTo(colors.pinButter) // MAX_VALUE % 4 == 3
        assertThat(colors.pinTile(Int.MIN_VALUE)).isEqualTo(colors.pinPeach) // MIN_VALUE mod 4 == 0
        assertThat(colors.pinTile(-1)).isEqualTo(colors.pinButter)
    }

    @Test
    fun `dark theme rotates through its own tile colours`() {
        val dark = PocketDarkExtraColors
        assertThat(dark.pinTile(0)).isEqualTo(dark.pinPeach)
        assertThat(dark.pinTile(5)).isEqualTo(dark.pinSage)
    }
}
