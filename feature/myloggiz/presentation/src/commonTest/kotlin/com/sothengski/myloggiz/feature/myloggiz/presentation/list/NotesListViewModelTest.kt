package com.sothengski.myloggiz.feature.myloggiz.presentation.list

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_disk_full
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_load_failed
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_save_failed
import com.sothengski.myloggiz.core.designsystem.generated.resources.import_done
import com.sothengski.myloggiz.core.designsystem.generated.resources.import_failed_too_large
import com.sothengski.myloggiz.core.designsystem.generated.resources.import_failed_unreadable
import com.sothengski.myloggiz.core.designsystem.generated.resources.untitled
import com.sothengski.myloggiz.core.designsystem.generated.resources.untitled_file
import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.settings.ThemePreference
import com.sothengski.myloggiz.core.files.FileError
import com.sothengski.myloggiz.core.files.PickError
import com.sothengski.myloggiz.core.files.PickedFile
import com.sothengski.myloggiz.core.presentation.UiText
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.FakeClock
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.FakeNoteLocalDataSource
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.FakeThemeSettings
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.FakeTicker
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.T0
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.note
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.RelativeTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
class NotesListViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val clock = FakeClock(T0)
    private val ticker = FakeTicker()
    private val notes = FakeNoteLocalDataSource()
    private val theme = FakeThemeSettings()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = NotesListViewModel(notes, clock, TimeZone.UTC, ticker, dispatcher, theme)

    private fun picked(name: String, text: String) = Result.Success(PickedFile(name, text.encodeToByteArray()))

    @Test
    fun `pinned notes become tiles and the rest recent cards in data source order`() = runTest(dispatcher) {
        notes.notes.value = listOf(
            note(1, "Welcome", isPinned = true),
            note(2, "Weekend", isPinned = true),
            note(3, "Snippets"),
            note(4, "Q4"),
        )
        viewModel().state.test {
            val state = awaitItem()
            assertThat(state.isLoading).isFalse()
            assertThat(state.pinned.map { it.id }).containsExactly(1L, 2L)
            assertThat(state.recent.map { it.id }).containsExactly(3L, 4L)
            assertThat(state.totalCount).isEqualTo(4)
        }
    }

    @Test
    fun `previews are the note text without markdown`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1, body = "## Plan\n- [ ] **Book** the [van](https://van.example)"), note(2, title = "", body = "  \n"))
        viewModel().state.test {
            val recent = awaitItem().recent
            assertThat(recent[0].preview).isEqualTo("Plan Book the van")
            assertThat(recent[1].title).isEqualTo("")
            assertThat(recent[1].preview).isEqualTo("")
        }
    }

    @Test
    fun `no notes reads as empty once loaded but not while loading`() = runTest(dispatcher) {
        assertThat(NotesListState().isEmpty).isFalse()
        viewModel().state.test {
            assertThat(awaitItem().isEmpty).isTrue()
        }
    }

    @Test
    fun `edit times refresh on each tick`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1, editedAt = T0))
        viewModel().state.test {
            assertThat(awaitItem().recent.single().edited).isEqualTo(RelativeTime.JustNow)
            clock.now = T0 + 12.minutes
            ticker.tick()
            assertThat(awaitItem().recent.single().edited).isEqualTo(RelativeTime.Minutes(12))
        }
    }

    @Test
    fun `the list follows changes such as a note being pinned`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1), note(2))
        viewModel().state.test {
            assertThat(awaitItem().pinned).isEmpty()
            notes.notes.value = listOf(note(2, isPinned = true), note(1))
            val state = awaitItem()
            assertThat(state.pinned.map { it.id }).containsExactly(2L)
            assertThat(state.recent.map { it.id }).containsExactly(1L)
        }
    }

    @Test
    fun `a load failure shows an error and no empty state`() = runTest(dispatcher) {
        notes.observeError.value = DataError.Local.UNKNOWN
        val vm = viewModel()
        vm.events.test {
            vm.state.test {
                val state = awaitItem()
                assertThat(state.isLoading).isFalse()
                assertThat(state.totalCount).isEqualTo(0)
                cancelAndIgnoreRemainingEvents()
            }
            assertThat(awaitItem()).isEqualTo(NotesListEvent.ShowMessage(UiText.Resource(Res.string.error_load_failed), isError = true))
        }
    }

    @Test
    fun `new note creates a blank note and opens it in edit`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NotesListAction.OnNewNoteClick)
            assertThat(awaitItem()).isEqualTo(NotesListEvent.OpenNote(noteId = 1, isNew = true))
        }
        assertThat(notes.created).containsExactly("" to "")
    }

    @Test
    fun `a new note that cannot be created shows the disk full message`() = runTest(dispatcher) {
        notes.createError = DataError.Local.DISK_FULL
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NotesListAction.OnNewNoteClick)
            assertThat(awaitItem()).isEqualTo(NotesListEvent.ShowMessage(UiText.Resource(Res.string.error_disk_full), isError = true))
        }
    }

    @Test
    fun `importing a file creates a note titled after it and says so`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1, "Ideas"))
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NotesListAction.OnImportPicked(picked("Ideas.md", "﻿## From my old editor")))
            assertThat(awaitItem()).isEqualTo(
                NotesListEvent.ShowMessage(UiText.Resource(Res.string.import_done, arrayOf("Ideas")), isError = false),
            )
        }
        assertThat(notes.created).containsExactly("Ideas" to "## From my old editor")
        assertThat(notes.notes.value.count { it.title == "Ideas" }).isEqualTo(2)
    }

    @Test
    fun `a file named only md imports as untitled`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NotesListAction.OnImportPicked(picked(".md", "text")))
            assertThat(awaitItem()).isEqualTo(
                NotesListEvent.ShowMessage(UiText.Resource(Res.string.import_done, arrayOf(UiText.Resource(Res.string.untitled))), isError = false),
            )
        }
    }

    @Test
    fun `cancelling the picker does nothing`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NotesListAction.OnImportPicked(Result.Success(null)))
            expectNoEvents()
        }
        assertThat(notes.created).isEmpty()
    }

    @Test
    fun `a file over 1 MB is refused by name`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NotesListAction.OnImportPicked(Result.Error(PickError(FileError.TOO_LARGE, "Recipes.md"))))
            assertThat(awaitItem()).isEqualTo(
                NotesListEvent.ShowMessage(UiText.Resource(Res.string.import_failed_too_large, arrayOf("Recipes.md")), isError = true),
            )
        }
    }

    @Test
    fun `unreadable files and failed reads say the file is not readable text`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NotesListAction.OnImportPicked(Result.Success(PickedFile("Recipes.md", byteArrayOf(0xE9.toByte())))))
            assertThat(awaitItem()).isEqualTo(
                NotesListEvent.ShowMessage(UiText.Resource(Res.string.import_failed_unreadable, arrayOf("Recipes.md")), isError = true),
            )
            vm.onAction(NotesListAction.OnImportPicked(Result.Error(PickError(FileError.READ_FAILED, name = null))))
            assertThat(awaitItem()).isEqualTo(
                NotesListEvent.ShowMessage(
                    UiText.Resource(Res.string.import_failed_unreadable, arrayOf(UiText.Resource(Res.string.untitled_file))),
                    isError = true,
                ),
            )
        }
        assertThat(notes.created).isEmpty()
    }

    @Test
    fun `an import that cannot be saved shows the save error`() = runTest(dispatcher) {
        notes.createError = DataError.Local.UNKNOWN
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NotesListAction.OnImportPicked(picked("Ideas.md", "x")))
            assertThat(awaitItem()).isEqualTo(NotesListEvent.ShowMessage(UiText.Resource(Res.string.error_save_failed), isError = true))
        }
    }

    @Test
    fun `the theme toggle picks the opposite of how the app looks`() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.onAction(NotesListAction.OnThemeToggleClick(isDarkNow = false))
        viewModel.onAction(NotesListAction.OnThemeToggleClick(isDarkNow = true))

        assertThat(theme.saved).containsExactly(ThemePreference.DARK, ThemePreference.LIGHT)
    }

    @Test
    fun `the state carries the saved theme from the start and follows changes`() = runTest(dispatcher) {
        theme.setPreference(ThemePreference.DARK)
        val viewModel = viewModel()
        assertThat(viewModel.state.value.themePreference).isEqualTo(ThemePreference.DARK)

        viewModel.state.test {
            assertThat(awaitItem().themePreference).isEqualTo(ThemePreference.DARK)
            viewModel.onAction(NotesListAction.OnThemeToggleClick(isDarkNow = true))
            assertThat(awaitItem().themePreference).isEqualTo(ThemePreference.LIGHT)
        }
    }

    @Test
    fun `the theme still shows when the notes cannot be read`() = runTest(dispatcher) {
        theme.setPreference(ThemePreference.LIGHT)
        notes.observeError.value = DataError.Local.UNKNOWN

        viewModel().state.test {
            val failed = awaitItem().let { if (it.isLoading) awaitItem() else it }
            assertThat(failed.isLoading).isFalse()
            assertThat(failed.themePreference).isEqualTo(ThemePreference.LIGHT)
        }
    }
}
