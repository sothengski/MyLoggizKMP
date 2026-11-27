package com.sothengski.myloggiz.feature.search.presentation.di

import com.sothengski.myloggiz.feature.search.presentation.SearchViewModel
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** The search screen. Needs `coreDataModule` for the notes. */
val searchPresentationModule = module {
    viewModel {
        SearchViewModel(
            savedStateHandle = get(),
            notes = get(),
            // Markdown parsing and matching run off the main thread.
            defaultDispatcher = Dispatchers.Default,
        )
    }
}
