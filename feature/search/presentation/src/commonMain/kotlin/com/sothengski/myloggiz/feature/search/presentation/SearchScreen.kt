package com.sothengski.myloggiz.feature.search.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sothengski.myloggiz.core.designsystem.components.EmptyState
import com.sothengski.myloggiz.core.designsystem.components.EmptyStateKind
import com.sothengski.myloggiz.core.designsystem.components.PocketSnackbarHost
import com.sothengski.myloggiz.core.designsystem.components.SearchResult
import com.sothengski.myloggiz.core.designsystem.components.SearchTopBar
import com.sothengski.myloggiz.core.designsystem.components.SectionLabel
import com.sothengski.myloggiz.core.designsystem.components.showPocketMessage
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.section_in_note_text
import com.sothengski.myloggiz.core.designsystem.generated.resources.section_in_titles
import com.sothengski.myloggiz.core.designsystem.theme.MyLoggizTheme
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.presentation.ObserveAsEvents
import com.sothengski.myloggiz.feature.search.domain.SearchableNote
import com.sothengski.myloggiz.core.designsystem.markdown.markdownPlainText
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

/**
 * The search screen. [onOpenNote] opens a result; [onBack] returns to the notes
 * list. [searchFieldModifier] goes on the field so the list's entry can morph into it.
 */
@Composable
fun SearchRoot(
    onOpenNote: (noteId: Long) -> Unit,
    onBack: () -> Unit,
    searchFieldModifier: Modifier = Modifier,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is SearchEvent.ShowError -> scope.launch {
                snackbarHostState.showPocketMessage(event.message.asStringAsync(), isError = true)
            }
        }
    }

    SearchScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onResultClick = onOpenNote,
        onBackClick = onBack,
        searchFieldModifier = searchFieldModifier,
    )
}

@Composable
fun SearchScreen(
    state: SearchState,
    snackbarHostState: SnackbarHostState,
    onAction: (SearchAction) -> Unit,
    onResultClick: (Long) -> Unit,
    onBackClick: () -> Unit,
    searchFieldModifier: Modifier = Modifier,
) {
    val fieldFocus = remember { FocusRequester() }
    LaunchedEffect(state.focusFieldRequested) {
        if (state.focusFieldRequested) {
            fieldFocus.requestFocus()
            onAction(SearchAction.OnFieldFocusHandled)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            // Landscape: keep everything clear of a display cutout or side navigation bar.
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
    ) {
        Column(Modifier.fillMaxSize()) {
            SearchTopBar(
                query = state.query,
                onQueryChange = { onAction(SearchAction.OnQueryChange(it)) },
                onBackClick = onBackClick,
                focusRequester = fieldFocus,
                fieldModifier = searchFieldModifier,
            )
            when (val results = state.results) {
                SearchResultsUi.Start -> EmptyState(EmptyStateKind.SearchStart)
                SearchResultsUi.Loading -> Unit
                is SearchResultsUi.NoResults -> EmptyState(EmptyStateKind.NoResults(results.query))
                is SearchResultsUi.Found -> ResultsList(results, onResultClick, Modifier.weight(1f))
            }
        }
        PocketSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                .padding(PocketSpacing.s4),
        )
    }
}

@Composable
private fun ResultsList(
    results: SearchResultsUi.Found,
    onResultClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        resultGroup("titles", Res.string.section_in_titles, results.inTitles, onResultClick)
        resultGroup("text", Res.string.section_in_note_text, results.inText, onResultClick)
        item(key = "end-space", contentType = "spacer") {
            Column {
                Spacer(Modifier.height(ListEndSpace))
                // Keeps the last result above the keyboard and the home indicator.
                Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
            }
        }
    }
}

/** A "In titles" / "In note text" label and its results; nothing when [hits] is empty. */
private fun LazyListScope.resultGroup(
    group: String,
    label: StringResource,
    hits: List<SearchHitUi>,
    onResultClick: (Long) -> Unit,
) {
    if (hits.isEmpty()) return
    item(key = "$group-label", contentType = "label") { SectionLabel(stringResource(label)) }
    itemsIndexed(hits, key = { _, hit -> "$group-${hit.noteId}" }, contentType = { _, _ -> "result" }) { index, hit ->
        SearchResult(
            title = hit.title,
            titleMatches = hit.titleMatches,
            snippet = hit.snippet,
            snippetMatches = hit.snippetMatches,
            onClick = { onResultClick(hit.noteId) },
            modifier = Modifier
                .padding(horizontal = PocketSpacing.s4)
                .padding(top = if (index > 0) PocketSpacing.s2 else 0.dp),
        )
    }
}

/** The design leaves 24dp below the last result. */
private val ListEndSpace = 24.dp

// ---- Previews: the search.html states ----

private fun sample(id: Long, title: String, markdown: String) =
    SearchableNote(id, title, markdownPlainText(markdown), editedAt = Instant.fromEpochMilliseconds(1_000_000L - id))

/** The prototype's notes in use (`pocket.js`), newest first. */
private val SampleNotes = listOf(
    sample(
        1, "Welcome to MyLoggiz",
        """
        MyLoggiz keeps your notes as plain **Markdown**. Type the symbols as you write, then switch to *Preview* to read the note formatted.

        ## The basics
        - Start a line with `#` to make a heading
        - Wrap words in `**` for **bold** or `*` for *italic*
        - Start a line with `- ` for a list, or `- [ ] ` for a checklist

        ## Your notes stay here
        Every note lives on this device, with no account and no sync. Export any note as a `.md` file and open it in another editor. More about the format at [commonmark.org](https://commonmark.org).
        """.trimIndent(),
    ),
    sample(
        2, "Weekend checklist",
        """
        Tick items in **Preview**. The text changes too, so the note still makes sense in any editor.

        ## Saturday
        - [x] Farmers market before 10
        - [ ] Return library books
        - [ ] Call grandma

        ## Sunday
        - [ ] Bike tune-up at *Spoke & Chain*
        - [ ] Prep lunches for the week
        - [x] Water the plants

        > Leave Sunday evening empty.
        """.trimIndent(),
    ),
    sample(
        3, "Snippets & quotes",
        """
        ## Undo the last commit
        Keeps your changes and removes only the commit:

        ```bash
        git reset --soft HEAD~1
        ```

        ## Worth keeping
        > The faintest ink is better than the best memory.
        > *Chinese proverb*

        Reading list:
        1. *A Pattern Language* by Christopher Alexander
        2. *The Elements of Typographic Style*
        3. [The Markdown guide](https://www.markdownguide.org)
        """.trimIndent(),
    ),
    sample(
        4, "Q4 planning call",
        """
        Owners for each launch need to be named by **Friday**.
        - Budget review moves to the 12th
        - Ask Dana for the hiring plan
        """.trimIndent(),
    ),
    sample(
        5, "Gift ideas",
        """
        - [ ] Mum: the blue ceramic planter
        - [ ] Theo: climbing day pass
        - [x] Sam: *Piranesi*, hardback
        """.trimIndent(),
    ),
    sample(
        6, "Sourdough timings",
        "Feed starter at 8, mix at 12. Bulk ferment about **5 hours** at 24°C, then shape and cold proof overnight.",
    ),
    sample(
        7, "Ideas",
        """
        - A pocket field guide to city trees
        - Recipe cards written in Markdown
        """.trimIndent(),
    ),
    sample(
        8, "Apartment move",
        """
        ## Before
        - Book the van for the 30th
        - Change address at the bank

        ## After
        - Measure the hallway for the bookcase
        """.trimIndent(),
    ),
)

/** The state the screen shows for [query], built with the real matcher so highlights are exact. */
private fun stateFor(query: String) =
    SearchState(query = query, results = searchResultsUi(query, SampleNotes), focusFieldRequested = false)

/** The Pocket theme for a screen preview, optionally dark or with a larger font. */
@Composable
private fun ScreenPreviewTheme(darkTheme: Boolean = false, fontScale: Float = 1f, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
        MyLoggizTheme(darkTheme = darkTheme, content = content)
    }
}

@Composable
private fun SearchPreview(query: String, darkTheme: Boolean = false, fontScale: Float = 1f) =
    ScreenPreviewTheme(darkTheme = darkTheme, fontScale = fontScale) {
        SearchScreen(
            state = stateFor(query),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onResultClick = {},
            onBackClick = {},
        )
    }

private const val LargeFontScale = 2f

@Preview(name = "Start typing", widthDp = 393, heightDp = 852)
@Composable
private fun StartPreview() = SearchPreview("")

@Preview(name = "Title and text matches: plan", widthDp = 393, heightDp = 852)
@Composable
private fun TitleAndTextPreview() = SearchPreview("plan")

@Preview(name = "Text matches only: book", widthDp = 393, heightDp = 852)
@Composable
private fun TextOnlyPreview() = SearchPreview("book")

@Preview(name = "Title matches only: ideas", widthDp = 393, heightDp = 852)
@Composable
private fun TitleOnlyPreview() = SearchPreview("ideas")

@Preview(name = "No results: sourdouhg", widthDp = 393, heightDp = 852)
@Composable
private fun NoResultsPreview() = SearchPreview("sourdouhg")

@Preview(name = "Restored query, notes still loading", widthDp = 393, heightDp = 852)
@Composable
private fun LoadingPreview() = ScreenPreviewTheme {
    SearchScreen(
        state = SearchState(query = "plan", results = SearchResultsUi.Loading, focusFieldRequested = false),
        snackbarHostState = remember { SnackbarHostState() },
        onAction = {},
        onResultClick = {},
        onBackClick = {},
    )
}

@Preview(name = "Title and text matches, dark", widthDp = 393, heightDp = 852)
@Composable
private fun TitleAndTextDarkPreview() = SearchPreview("plan", darkTheme = true)

@Preview(name = "Start typing, dark", widthDp = 393, heightDp = 852)
@Composable
private fun StartDarkPreview() = SearchPreview("", darkTheme = true)

@Preview(name = "No results, dark", widthDp = 393, heightDp = 852)
@Composable
private fun NoResultsDarkPreview() = SearchPreview("sourdouhg", darkTheme = true)

@Preview(name = "Title and text matches, font scale 2x", widthDp = 393, heightDp = 852)
@Composable
private fun TitleAndTextLargeFontPreview() = SearchPreview("plan", fontScale = LargeFontScale)

@Preview(name = "Landscape", widthDp = 852, heightDp = 393)
@Composable
private fun LandscapePreview() = SearchPreview("plan")
