package com.sothengski.myloggiz.core.domain.settings

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class ThemePreferenceTest {

    @Test
    fun `system follows the device and light and dark ignore it`() {
        listOf(true, false).forEach { systemIsDark ->
            assertThat(ThemePreference.SYSTEM.isDark(systemIsDark), name = "system dark=$systemIsDark").isEqualTo(systemIsDark)
            assertThat(ThemePreference.LIGHT.isDark(systemIsDark), name = "light, system dark=$systemIsDark").isEqualTo(false)
            assertThat(ThemePreference.DARK.isDark(systemIsDark), name = "dark, system dark=$systemIsDark").isEqualTo(true)
        }
    }

    @Test
    fun `the toggle picks the opposite of how the app looks`() {
        assertThat(ThemePreference.toggledFrom(isDarkNow = true)).isEqualTo(ThemePreference.LIGHT)
        assertThat(ThemePreference.toggledFrom(isDarkNow = false)).isEqualTo(ThemePreference.DARK)
    }
}
