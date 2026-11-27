package com.sothengski.myloggiz.core.data.di

import com.sothengski.myloggiz.core.data.note.RoomNoteDataSource
import com.sothengski.myloggiz.core.data.settings.StoredThemeSettings
import com.sothengski.myloggiz.core.data.settings.settingsPlatformModule
import com.sothengski.myloggiz.core.domain.note.NoteLocalDataSource
import com.sothengski.myloggiz.core.domain.settings.ThemeSettings
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import kotlin.time.Clock

/** Shared data sources and settings. Needs `databaseModule` for the DAO. */
val coreDataModule = module {
    includes(settingsPlatformModule)
    single<Clock> { Clock.System }
    singleOf(::RoomNoteDataSource) { bind<NoteLocalDataSource>() }
    singleOf(::StoredThemeSettings) { bind<ThemeSettings>() }
}
