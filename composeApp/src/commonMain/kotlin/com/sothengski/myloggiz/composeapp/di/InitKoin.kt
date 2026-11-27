package com.sothengski.myloggiz.composeapp.di

import com.sothengski.myloggiz.core.data.di.coreDataModule
import com.sothengski.myloggiz.core.database.di.databaseModule
import com.sothengski.myloggiz.feature.myloggiz.data.di.myLoggizDataModule
import com.sothengski.myloggiz.feature.myloggiz.presentation.di.myLoggizPresentationModule
import com.sothengski.myloggiz.feature.search.presentation.di.searchPresentationModule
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
        modules(
            // core
            databaseModule,
            coreDataModule,
            // feature: notes
            myLoggizDataModule,
            myLoggizPresentationModule,
            // feature: search
            searchPresentationModule,
        )
    }
}
