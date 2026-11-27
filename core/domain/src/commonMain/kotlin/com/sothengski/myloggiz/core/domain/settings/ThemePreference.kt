package com.sothengski.myloggiz.core.domain.settings

/**
 * Which theme the app uses. [SYSTEM] follows the device's light or dark
 * setting; it is the default until the user picks a theme with the toggle.
 */
enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
    ;

    /** Whether the app is dark under this preference when the system is [systemIsDark]. */
    fun isDark(systemIsDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemIsDark
        LIGHT -> false
        DARK -> true
    }

    companion object {
        /** What the toggle picks: the opposite of how the app looks now ([isDarkNow]). */
        fun toggledFrom(isDarkNow: Boolean): ThemePreference = if (isDarkNow) LIGHT else DARK
    }
}
