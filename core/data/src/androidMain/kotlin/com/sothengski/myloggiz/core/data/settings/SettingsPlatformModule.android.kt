package com.sothengski.myloggiz.core.data.settings

import android.content.Context
import android.content.SharedPreferences
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val settingsPlatformModule: Module = module {
    single<KeyValueStore> {
        SharedPreferencesStore(androidContext().getSharedPreferences(SETTINGS_FILE, Context.MODE_PRIVATE))
    }
}

/** App settings in the app's private `SharedPreferences` file; writes are applied in the background. */
private class SharedPreferencesStore(private val preferences: SharedPreferences) : KeyValueStore {
    override fun getString(key: String): String? = preferences.getString(key, null)

    override fun putString(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }
}

private const val SETTINGS_FILE = "myloggiz_settings"
