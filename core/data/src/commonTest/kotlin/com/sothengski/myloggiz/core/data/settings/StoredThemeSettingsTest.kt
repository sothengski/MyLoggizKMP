package com.sothengski.myloggiz.core.data.settings

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.sothengski.myloggiz.core.domain.settings.ThemePreference
import kotlin.test.Test

class StoredThemeSettingsTest {

    private class FakeStore(val values: MutableMap<String, String> = mutableMapOf()) : KeyValueStore {
        override fun getString(key: String): String? = values[key]
        override fun putString(key: String, value: String) {
            values[key] = value
        }
    }

    @Test
    fun `nothing saved follows the system`() {
        assertThat(StoredThemeSettings(FakeStore()).preference.value).isEqualTo(ThemePreference.SYSTEM)
    }

    @Test
    fun `a saved choice is there from the start`() {
        val settings = StoredThemeSettings(FakeStore(mutableMapOf("theme" to "DARK")))

        assertThat(settings.preference.value).isEqualTo(ThemePreference.DARK)
    }

    @Test
    fun `values this version does not know follow the system`() {
        listOf("", "dark", "SEPIA", " DARK").forEach { saved ->
            val settings = StoredThemeSettings(FakeStore(mutableMapOf("theme" to saved)))
            assertThat(settings.preference.value, name = "saved=\"$saved\"").isEqualTo(ThemePreference.SYSTEM)
        }
    }

    @Test
    fun `a new choice shows at once and survives a restart`() {
        val store = FakeStore()
        val settings = StoredThemeSettings(store)

        settings.setPreference(ThemePreference.LIGHT)

        assertThat(settings.preference.value).isEqualTo(ThemePreference.LIGHT)
        assertThat(StoredThemeSettings(store).preference.value).isEqualTo(ThemePreference.LIGHT)
    }
}
