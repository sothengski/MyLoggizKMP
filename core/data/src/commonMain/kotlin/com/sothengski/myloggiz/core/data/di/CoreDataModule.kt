package com.sothengski.myloggiz.core.data.di

import com.sothengski.myloggiz.core.data.note.RoomNoteDataSource
import com.sothengski.myloggiz.core.domain.note.NoteLocalDataSource
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import kotlin.time.Clock

/** Shared data sources. Needs `databaseModule` for the DAO. */
val coreDataModule = module {
    single<Clock> { Clock.System }
    singleOf(::RoomNoteDataSource) { bind<NoteLocalDataSource>() }
}
