package com.sothengski.myloggiz.core.database.di

import com.sothengski.myloggiz.core.database.MyLoggizDatabase
import com.sothengski.myloggiz.core.database.createMyLoggizDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

/** Provides the database (one instance) and its DAOs. Needs a `Clock` (from `coreDataModule`). */
val databaseModule = module {
    includes(databasePlatformModule)
    single { createMyLoggizDatabase(get(), get()) }
    single { get<MyLoggizDatabase>().noteDao() }
}

/** Supplies the platform's `RoomDatabase.Builder<MyLoggizDatabase>` (where the file lives). */
internal expect val databasePlatformModule: Module
