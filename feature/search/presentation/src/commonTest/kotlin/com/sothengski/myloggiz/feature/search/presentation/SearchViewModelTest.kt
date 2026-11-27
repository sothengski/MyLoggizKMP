package com.sothengski.myloggiz.feature.search.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_disk_full
import com.sothengski.myloggiz.core.designsystem.generated.resources.error_load_failed
import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.presentation.UiText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val notes = FakeNoteLocalDataSource()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) =
        SearchViewModel(savedStateHandle, notes, dispatcher)

    /** Collects the state as the screen does; matching only runs while something collects. */
    private fun TestScope.subscribed(viewModel: SearchViewModel): SearchViewModel {
        backgroundScope.launch { viewModel.state.collect {} }
        return viewModel
    }

    private fun SearchViewModel.type(query: String) = onAction(SearchAction.OnQueryChange(query))

    private val SearchViewModel.found get() = state.value.results as SearchResultsUi.Found

    @Test
    fun `the screen opens on Start and asks for the field to be focused once`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1, "Plan"))
        val viewModel = subscribed(viewModel())

        assertThat(viewModel.state.value.results).isEqualTo(SearchResultsUi.Start)
        assertThat(viewModel.state.value.focusFieldRequested).isTrue()

        viewModel.onAction(SearchAction.OnFieldFocusHandled)

        assertThat(viewModel.state.value.focusFieldRequested).isFalse()
    }

    @Test
    fun `results follow each keystroke with title matches first`() = runTest(dispatcher) {
        notes.notes.value = listOf(
            note(1, title = "Q4 planning call", body = "Ask for the hiring plan"),
            note(2, title = "Gift ideas", body = "the blue ceramic planter"),
            note(3, title = "Sourdough", body = "Feed starter"),
        )
        val viewModel = subscribed(viewModel())

        viewModel.type("p")
        viewModel.type("pla")
        viewModel.type("plan")

        assertThat(viewModel.found.inTitles.map { it.noteId }).containsExactly(1L)
        assertThat(viewModel.found.inText.map { it.noteId }).containsExactly(2L)
    }

    @Test
    fun `the field keeps the query as typed while results use it trimmed`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1, title = "Plan"))
        val viewModel = subscribed(viewModel())

        viewModel.type("  sourdouhg ")

        assertThat(viewModel.state.value.query).isEqualTo("  sourdouhg ")
        assertThat(viewModel.state.value.results).isEqualTo(SearchResultsUi.NoResults("sourdouhg"))
    }

    @Test
    fun `clearing the field or typing only spaces goes back to Start`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1, title = "Plan"))
        val viewModel = subscribed(viewModel())

        listOf("", "   ").forEach { blank ->
            viewModel.type("plan")
            viewModel.type(blank)
            assertThat(viewModel.state.value.results, name = "query=\"$blank\"").isEqualTo(SearchResultsUi.Start)
        }
    }

    @Test
    fun `markdown is stripped before matching and link addresses are not searched`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1, title = "", body = "## Owners\n- [ ] **plan** the [launch](https://example.com/rocket)"))
        val viewModel = subscribed(viewModel())

        viewModel.type("plan the launch")
        val hit = viewModel.found.inText.single()
        assertThat(hit.snippet).isEqualTo("Owners plan the launch")
        assertThat(hit.snippetMatches).containsExactly(7..21)

        viewModel.type("rocket")
        assertThat(viewModel.state.value.results).isEqualTo(SearchResultsUi.NoResults("rocket"))
    }

    @Test
    fun `pinned notes get no priority within a group`() = runTest(dispatcher) {
        notes.notes.value = listOf(
            note(1, title = "Plan old", editedAt = T0, isPinned = true),
            note(2, title = "Plan new", editedAt = T0 + 5.minutes),
        )
        val viewModel = subscribed(viewModel())

        viewModel.type("plan")

        assertThat(viewModel.found.inTitles.map { it.noteId }).containsExactly(2L, 1L)
    }

    @Test
    fun `results update when the notes change`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1, title = "Plan"))
        val viewModel = subscribed(viewModel())
        viewModel.type("plan")

        notes.notes.value = listOf(note(1, title = "Plan"), note(2, title = "Other", body = "the plan"))
        assertThat(viewModel.found.inText.map { it.noteId }).containsExactly(2L)

        notes.notes.value = emptyList()
        assertThat(viewModel.state.value.results).isEqualTo(SearchResultsUi.NoResults("plan"))
    }

    @Test
    fun `the query is saved and restored after process death`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1, title = "Plan"))
        val handle = SavedStateHandle()
        viewModel(handle).type("plan")

        val restored = subscribed(viewModel(SavedStateHandle(mapOf("query" to handle.get<String>("query")))))

        assertThat(restored.state.value.query).isEqualTo("plan")
        assertThat(restored.found.inTitles.map { it.noteId }).containsExactly(1L)
    }

    @Test
    fun `a restored query shows nothing until the notes have loaded`() = runTest(dispatcher) {
        notes.notes.value = null
        val viewModel = subscribed(viewModel(SavedStateHandle(mapOf("query" to "plan"))))

        assertThat(viewModel.state.value.results).isEqualTo(SearchResultsUi.Loading)

        notes.notes.value = listOf(note(1, title = "Plan"))
        assertThat(viewModel.state.value.results).isInstanceOf(SearchResultsUi.Found::class)
    }

    @Test
    fun `notes that cannot be read say so and search finds nothing`() = runTest(dispatcher) {
        val cases = listOf(
            DataError.Local.DISK_FULL to UiText.Resource(Res.string.error_disk_full),
            DataError.Local.UNKNOWN to UiText.Resource(Res.string.error_load_failed),
            DataError.Local.NOT_FOUND to UiText.Resource(Res.string.error_load_failed),
        )
        cases.forEach { (error, message) ->
            val source = FakeNoteLocalDataSource(listOf(note(1, title = "Plan"))).apply { observeError.value = error }
            val viewModel = subscribed(SearchViewModel(SavedStateHandle(), source, dispatcher))
            viewModel.events.test {
                assertThat(awaitItem(), name = "$error").isEqualTo(SearchEvent.ShowError(message))
            }
            viewModel.type("plan")
            assertThat(viewModel.state.value.results, name = "$error").isEqualTo(SearchResultsUi.NoResults("plan"))
        }
    }

    @Test
    fun `matching pauses while the screen is not shown and catches up when it is`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1, title = "Plan"))
        val viewModel = viewModel()
        val screen = backgroundScope.launch { viewModel.state.collect {} }
        viewModel.type("plan")
        screen.cancel()
        advanceTimeBy(5_001)

        notes.notes.value = listOf(note(1, title = "Plan"), note(2, title = "Plan B"))
        assertThat(viewModel.found.inTitles.map { it.noteId }).containsExactly(1L)

        subscribed(viewModel)
        assertThat(viewModel.found.inTitles.map { it.noteId }).containsExactly(2L, 1L)
    }

    @Test
    fun `a rotation within five seconds keeps matching`() = runTest(dispatcher) {
        notes.notes.value = listOf(note(1, title = "Plan"))
        val viewModel = viewModel()
        val screen = backgroundScope.launch { viewModel.state.collect {} }
        viewModel.type("plan")
        screen.cancel()
        advanceTimeBy(4_000)

        notes.notes.value = listOf(note(1, title = "Plan"), note(2, title = "Plan B"))

        assertThat(viewModel.found.inTitles.map { it.noteId }).containsExactly(2L, 1L)
    }
}
