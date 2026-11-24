package com.sothengski.myloggiz.composeapp.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/**
 * Starts Koin. Called exactly once per platform: from the Android
 * `Application` and from `iOSApp.init` in Swift (as `doInitKoin`).
 *
 * Register each core and feature Koin module here as it is created.
 */
fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules()
    }
}
