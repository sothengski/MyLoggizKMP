package com.sothengski.myloggiz.feature.myloggiz.data.di

import com.sothengski.myloggiz.feature.myloggiz.data.QueuedNoteWriter
import com.sothengski.myloggiz.feature.myloggiz.domain.NoteWriter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

/** Autosave. Needs `coreDataModule` for the note storage. */
val myLoggizDataModule = module {
    single<NoteWriter> {
        // Lives as long as the app, so writes finish after the note screen closes.
        QueuedNoteWriter(notes = get(), appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default))
    }
}
