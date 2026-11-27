package com.sothengski.myloggiz.core.data.settings

import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

internal actual val settingsPlatformModule: Module = module {
    single<KeyValueStore> { UserDefaultsStore(NSUserDefaults.standardUserDefaults) }
}

/** App settings in the app's standard `NSUserDefaults`. */
private class UserDefaultsStore(private val defaults: NSUserDefaults) : KeyValueStore {
    override fun getString(key: String): String? = defaults.stringForKey(keyFor(key))

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = keyFor(key))
    }

    /** Prefixed so the app's keys can't clash with system or framework keys in the same domain. */
    private fun keyFor(key: String) = "myloggiz.$key"
}
