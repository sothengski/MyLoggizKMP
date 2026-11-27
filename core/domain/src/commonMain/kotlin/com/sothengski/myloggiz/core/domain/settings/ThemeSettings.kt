package com.sothengski.myloggiz.core.domain.settings

import kotlinx.coroutines.flow.StateFlow

/** The user's theme choice, kept on this device. */
interface ThemeSettings {

    /**
     * The current choice. It holds the saved value from the start, so the
     * first frame already uses the right theme.
     */
    val preference: StateFlow<ThemePreference>

    /** Saves [preference]; [ThemeSettings.preference] updates at once. */
    fun setPreference(preference: ThemePreference)
}
