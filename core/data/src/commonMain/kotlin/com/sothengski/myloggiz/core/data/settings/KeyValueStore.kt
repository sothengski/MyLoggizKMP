package com.sothengski.myloggiz.core.data.settings

/**
 * Small strings kept on this device across restarts: Android
 * `SharedPreferences`, iOS `NSUserDefaults`. Reads are synchronous so a
 * setting is known before the first frame.
 */
interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}
