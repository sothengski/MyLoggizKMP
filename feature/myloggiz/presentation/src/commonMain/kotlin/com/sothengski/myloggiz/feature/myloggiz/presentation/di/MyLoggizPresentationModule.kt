package com.sothengski.myloggiz.feature.myloggiz.presentation.di

import com.sothengski.myloggiz.feature.myloggiz.presentation.list.NotesListViewModel
import com.sothengski.myloggiz.feature.myloggiz.presentation.note.NoteViewModel
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.MinuteTicker
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.TimeTicker
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Runs Markdown parsing and file decoding off the main thread. */
private val DefaultDispatcher = named("defaultDispatcher")

/** The notes list and note screens. Needs `coreDataModule` and `myLoggizDataModule`. */
val myLoggizPresentationModule = module {
    single<CoroutineDispatcher>(DefaultDispatcher) { Dispatchers.Default }
    single<TimeTicker> { MinuteTicker() }
    // Read per screen, so a time zone change shows up the next time a screen opens.
    factory<TimeZone> { TimeZone.currentSystemDefault() }

    viewModel {
        NotesListViewModel(
            notes = get(),
            clock = get(),
            timeZone = get(),
            ticker = get(),
            defaultDispatcher = get(DefaultDispatcher),
            themeSettings = get(),
        )
    }
    viewModel { params ->
        NoteViewModel(
            route = params.get(),
            savedStateHandle = get(),
            notes = get(),
            writer = get(),
            clock = get(),
            timeZone = get(),
            ticker = get(),
            defaultDispatcher = get(DefaultDispatcher),
        )
    }
}
