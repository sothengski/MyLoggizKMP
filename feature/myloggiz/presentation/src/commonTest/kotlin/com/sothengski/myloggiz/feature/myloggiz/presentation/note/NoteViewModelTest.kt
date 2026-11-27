package com.sothengski.myloggiz.feature.myloggiz.presentation.note

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.sothengski.myloggiz.core.designsystem.components.FormattingTool
import com.sothengski.myloggiz.core.designsystem.components.NoteMode
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_disk_full
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_save_failed
import com.sothengski.myloggiz.core.designsystem.generated.resources.export_done
import com.sothengski.myloggiz.core.designsystem.generated.resources.export_failed
import com.sothengski.myloggiz.core.designsystem.generated.resources.pinned_message
import com.sothengski.myloggiz.core.designsystem.generated.resources.unpinned_message
import com.sothengski.myloggiz.core.designsystem.generated.resources.untitled_file
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock
import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.files.FileError
import com.sothengski.myloggiz.core.files.SavedFile
import com.sothengski.myloggiz.core.presentation.UiText
import com.sothengski.myloggiz.feature.myloggiz.domain.NoteSaveResult
import com.sothengski.myloggiz.feature.myloggiz.presentation.navigation.NoteRoute
import com.sothengski.myloggiz.feature.myloggiz.presentation.note.markdown.ToolPlaceholders
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.FakeClock
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.FakeNoteLocalDataSource
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.FakeNoteWriter
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.FakeTicker
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.T0
import com.sothengski.myloggiz.feature.myloggiz.presentation.testing.note
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.RelativeTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
class NoteViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val clock = FakeClock(T0)
    private val ticker = FakeTicker()
    private val notes = FakeNoteLocalDataSource(listOf(note(1, "Weekend", "- [ ] Books\n- [x] Market", isPinned = true)))
    private val writer = FakeNoteWriter()
    private val placeholders = ToolPlaceholders("bold", "italic", "code", "link text")

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(
        noteId: Long = 1,
        isNew: Boolean = false,
        handle: SavedStateHandle = SavedStateHandle(),
    ) = NoteViewModel(NoteRoute(noteId, isNew), handle, notes, writer, clock, TimeZone.UTC, ticker, dispatcher).also { runCurrent() }

    private fun NoteViewModel.type(text: String) = onAction(NoteAction.OnBodyChange(TextFieldValue(text, TextRange(text.length))))

    @Test
    fun `an existing note opens in preview with its text parsed`() = runTest(dispatcher) {
        val state = viewModel().state.value
        assertThat(state.isLoaded).isTrue()
        assertThat(state.mode).isEqualTo(NoteMode.Preview)
        assertThat(state.title).isEqualTo("Weekend")
        assertThat(state.isPinned).isTrue()
        assertThat(state.document.blocks.single()).isInstanceOf<MarkdownBlock.Checklist>()
        assertThat(state.focusBodyRequested).isFalse()
    }

    @Test
    fun `a new note opens in edit and asks for the text to be focused`() = runTest(dispatcher) {
        val vm = viewModel(isNew = true)
        assertThat(vm.state.value.mode).isEqualTo(NoteMode.Edit)
        assertThat(vm.state.value.focusBodyRequested).isTrue()
        vm.onAction(NoteAction.OnBodyFocusHandled)
        assertThat(vm.state.value.focusBodyRequested).isFalse()
    }

    @Test
    fun `the chosen mode survives process death`() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        viewModel(handle = handle).onAction(NoteAction.OnModeChange(NoteMode.Edit))
        assertThat(viewModel(handle = handle).state.value.mode).isEqualTo(NoteMode.Edit)
    }

    @Test
    fun `each edit is saved with the current title and text`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onAction(NoteAction.OnModeChange(NoteMode.Edit))
        vm.type("a")
        vm.onAction(NoteAction.OnTitleChange("Weekend plan"))
        vm.type("ab")
        assertThat(writer.saves).containsExactly(
            Triple(1L, "Weekend", "a"),
            Triple(1L, "Weekend plan", "a"),
            Triple(1L, "Weekend plan", "ab"),
        )
    }

    @Test
    fun `moving the caret saves nothing`() = runTest(dispatcher) {
        val vm = viewModel()
        val text = vm.state.value.body.text
        vm.onAction(NoteAction.OnBodyChange(TextFieldValue(text, TextRange(3))))
        assertThat(writer.saves).isEmpty()
        assertThat(vm.state.value.body.selection).isEqualTo(TextRange(3))
    }

    @Test
    fun `the note in the database never overwrites what is being typed`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.type("typed after the save")
        notes.notes.value = listOf(note(1, "Weekend", "an older save", editedAt = T0 + 1.minutes, isPinned = false))
        runCurrent()
        assertThat(vm.state.value.body.text).isEqualTo("typed after the save")
        assertThat(vm.state.value.isPinned).isFalse()
    }

    @Test
    fun `saved shows after a successful save until four seconds after the last keystroke`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onAction(NoteAction.OnModeChange(NoteMode.Edit))
        vm.type("a")
        writer.results.emit(NoteSaveResult(1, Result.Success(Unit)))
        runCurrent()
        assertThat(vm.state.value.showSaved).isTrue()
        advanceTimeBy(3_000)
        vm.type("ab")
        advanceTimeBy(3_999)
        assertThat(vm.state.value.showSaved).isTrue()
        advanceTimeBy(2)
        assertThat(vm.state.value.showSaved).isFalse()
    }

    @Test
    fun `a save for another note changes nothing`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onAction(NoteAction.OnModeChange(NoteMode.Edit))
        vm.type("a")
        writer.results.emit(NoteSaveResult(2, Result.Success(Unit)))
        runCurrent()
        assertThat(vm.state.value.isSaved).isFalse()
    }

    @Test
    fun `a failed save says why once per run of failures and keeps the text`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.events.test {
            vm.type("a")
            writer.results.emit(NoteSaveResult(1, Result.Error(DataError.Local.DISK_FULL)))
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteEvent.ShowMessage(UiText.Resource(Res.string.error_disk_full), isError = true))
            vm.type("ab")
            writer.results.emit(NoteSaveResult(1, Result.Error(DataError.Local.DISK_FULL)))
            runCurrent()
            expectNoEvents()
            writer.results.emit(NoteSaveResult(1, Result.Success(Unit)))
            writer.results.emit(NoteSaveResult(1, Result.Error(DataError.Local.UNKNOWN)))
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteEvent.ShowMessage(UiText.Resource(Res.string.error_save_failed), isError = true))
        }
        assertThat(vm.state.value.body.text).isEqualTo("ab")
    }

    @Test
    fun `a tool applies to the selection and is saved`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onAction(NoteAction.OnBodyChange(TextFieldValue("Feed starter", TextRange(5, 12))))
        vm.onAction(NoteAction.OnToolClick(FormattingTool.Bold, placeholders))
        assertThat(vm.state.value.body.text).isEqualTo("Feed **starter**")
        assertThat(vm.state.value.body.selection).isEqualTo(TextRange(7, 14))
        assertThat(writer.saves.last()).isEqualTo(Triple(1L, "Weekend", "Feed **starter**"))
    }

    @Test
    fun `ticking a checklist item rewrites its line saves it and reparses`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onAction(NoteAction.OnChecklistToggle(line = 0, checked = true))
        runCurrent()
        assertThat(vm.state.value.body.text).isEqualTo("- [x] Books\n- [x] Market")
        assertThat(writer.saves.single()).isEqualTo(Triple(1L, "Weekend", "- [x] Books\n- [x] Market"))
        val items = (vm.state.value.document.blocks.single() as MarkdownBlock.Checklist).items
        assertThat(items.map { it.checked }).containsExactly(true, true)
    }

    @Test
    fun `ticking a line that is not a checklist item is ignored`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onAction(NoteAction.OnChecklistToggle(line = 7, checked = true))
        assertThat(writer.saves).isEmpty()
    }

    @Test
    fun `switching to preview hides the toolbar and parses the latest text`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onAction(NoteAction.OnModeChange(NoteMode.Edit))
        vm.onAction(NoteAction.OnBodyFocusChange(true))
        assertThat(vm.state.value.showToolbar).isTrue()
        vm.type("# Fresh")
        vm.onAction(NoteAction.OnModeChange(NoteMode.Preview))
        runCurrent()
        assertThat(vm.state.value.showToolbar).isFalse()
        assertThat(vm.state.value.document.blocks.single()).isInstanceOf<MarkdownBlock.Heading>()
    }

    @Test
    fun `the toolbar hides while the title has focus`() = runTest(dispatcher) {
        val vm = viewModel(isNew = true)
        vm.onAction(NoteAction.OnBodyFocusChange(true))
        vm.onAction(NoteAction.OnTitleFocusChange(true))
        assertThat(vm.state.value.showToolbar).isFalse()
    }

    @Test
    fun `the edited time refreshes on each tick`() = runTest(dispatcher) {
        val vm = viewModel()
        assertThat(vm.state.value.edited).isEqualTo(RelativeTime.JustNow)
        clock.now = T0 + 35.minutes
        ticker.tick()
        runCurrent()
        assertThat(vm.state.value.edited).isEqualTo(RelativeTime.Minutes(35))
    }

    @Test
    fun `pinning closes the menu and confirms either way`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NoteAction.OnMoreClick)
            vm.onAction(NoteAction.OnPinToggleClick)
            assertThat(vm.state.value.isMenuOpen).isFalse()
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteEvent.ShowMessage(UiText.Resource(Res.string.unpinned_message), isError = false))
            vm.onAction(NoteAction.OnPinToggleClick)
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteEvent.ShowMessage(UiText.Resource(Res.string.pinned_message), isError = false))
        }
        assertThat(notes.pinCalls).containsExactly(1L to false, 1L to true)
    }

    @Test
    fun `a failed pin shows the error`() = runTest(dispatcher) {
        notes.pinError = DataError.Local.UNKNOWN
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NoteAction.OnPinToggleClick)
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteEvent.ShowMessage(UiText.Resource(Res.string.error_save_failed), isError = true))
        }
    }

    @Test
    fun `export suggests the title as a safe md file name with the current text`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onAction(NoteAction.OnTitleChange("Plans: Q4/Q1"))
        vm.type("latest")
        vm.events.test {
            vm.onAction(NoteAction.OnExportClick)
            runCurrent()
            val event = awaitItem() as NoteEvent.StartExport
            assertThat(event.suggestedName).isEqualTo(UiText.DynamicString("Plans- Q4-Q1.md"))
            assertThat(event.bytes.decodeToString()).isEqualTo("latest")
        }
    }

    @Test
    fun `an untitled note exports as untitled md`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onAction(NoteAction.OnTitleChange("   "))
        vm.events.test {
            vm.onAction(NoteAction.OnExportClick)
            runCurrent()
            assertThat((awaitItem() as NoteEvent.StartExport).suggestedName).isEqualTo(UiText.Resource(Res.string.untitled_file))
        }
    }

    @Test
    fun `export results name the saved file or say it failed and cancel says nothing`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NoteAction.OnExportClick)
            runCurrent()
            awaitItem()
            vm.onAction(NoteAction.OnExportResult(Result.Success(SavedFile("Weekend.md.txt"))))
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteEvent.ShowMessage(UiText.Resource(Res.string.export_done, arrayOf("Weekend.md.txt")), isError = false))
            vm.onAction(NoteAction.OnExportResult(Result.Success(null)))
            runCurrent()
            expectNoEvents()
            vm.onAction(NoteAction.OnExportResult(Result.Error(FileError.WRITE_FAILED)))
            runCurrent()
            assertThat(awaitItem()).isEqualTo(
                NoteEvent.ShowMessage(UiText.Resource(Res.string.export_failed, arrayOf(UiText.DynamicString("Weekend.md"))), isError = true),
            )
        }
    }

    @Test
    fun `deleting asks first then deletes and goes back without closing twice`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NoteAction.OnMoreClick)
            vm.onAction(NoteAction.OnDeleteClick)
            assertThat(vm.state.value.isDeleteDialogOpen).isTrue()
            assertThat(vm.state.value.isMenuOpen).isFalse()
            vm.onAction(NoteAction.OnDeleteConfirm)
            runCurrent()
            notes.notes.value = emptyList()
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteEvent.Deleted)
            expectNoEvents()
        }
        assertThat(writer.deletes).containsExactly(1L)
        assertThat(vm.state.value.isDeleteDialogOpen).isFalse()
    }

    @Test
    fun `cancelling the dialog keeps the note`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onAction(NoteAction.OnDeleteClick)
        vm.onAction(NoteAction.OnDeleteDismiss)
        runCurrent()
        assertThat(vm.state.value.isDeleteDialogOpen).isFalse()
        assertThat(writer.deletes).isEmpty()
    }

    @Test
    fun `a failed delete stays on the note and says why`() = runTest(dispatcher) {
        writer.deleteResult = Result.Error(DataError.Local.DISK_FULL)
        val vm = viewModel()
        vm.events.test {
            vm.onAction(NoteAction.OnDeleteConfirm)
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteEvent.ShowMessage(UiText.Resource(Res.string.error_disk_full), isError = true))
        }
        vm.type("still editable")
        assertThat(writer.saves.single().third).isEqualTo("still editable")
    }

    @Test
    fun `a note that disappears closes the screen`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.events.test {
            notes.notes.value = emptyList()
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteEvent.Close)
        }
    }

    @Test
    fun `nothing is saved before the note has loaded`() = runTest(dispatcher) {
        val vm = viewModel(noteId = 99)
        vm.type("x")
        assertThat(writer.saves).isEmpty()
    }
}
