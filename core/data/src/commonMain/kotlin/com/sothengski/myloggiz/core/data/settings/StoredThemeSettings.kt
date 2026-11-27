package com.sothengski.myloggiz.core.data.settings

import com.sothengski.myloggiz.core.domain.settings.ThemePreference
import com.sothengski.myloggiz.core.domain.settings.ThemeSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * [ThemeSettings] kept in a [KeyValueStore]. The saved choice is read once,
 * when this is created; nothing saved (or a value this version doesn't know)
 * means [ThemePreference.SYSTEM].
 */
class StoredThemeSettings(private val store: KeyValueStore) : ThemeSettings {

    private val _preference = MutableStateFlow(readSaved())
    override val preference: StateFlow<ThemePreference> = _preference.asStateFlow()

    override fun setPreference(preference: ThemePreference) {
        store.putString(KEY_THEME, preference.name)
        _preference.value = preference
    }

    private fun readSaved(): ThemePreference {
        val saved = store.getString(KEY_THEME) ?: return ThemePreference.SYSTEM
        return ThemePreference.entries.firstOrNull { it.name == saved } ?: ThemePreference.SYSTEM
    }

    private companion object {
        const val KEY_THEME = "theme"
    }
}
