package com.sothengski.myloggiz.feature.myloggiz.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sothengski.myloggiz.core.designsystem.components.EmptyState
import com.sothengski.myloggiz.core.designsystem.components.EmptyStateKind
import com.sothengski.myloggiz.core.designsystem.components.NewNoteFab
import com.sothengski.myloggiz.core.designsystem.components.NoteCard
import com.sothengski.myloggiz.core.designsystem.components.NoteCountFooter
import com.sothengski.myloggiz.core.designsystem.components.NotesListTopBar
import com.sothengski.myloggiz.core.designsystem.components.PinnedTile
import com.sothengski.myloggiz.core.designsystem.components.PocketSnackbarHost
import com.sothengski.myloggiz.core.designsystem.components.SectionLabel
import com.sothengski.myloggiz.core.designsystem.components.showPocketMessage
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.note_deleted
import com.sothengski.myloggiz.core.designsystem.generated.resources.pinned
import com.sothengski.myloggiz.core.designsystem.generated.resources.section_recent
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.files.rememberFilePicker
import com.sothengski.myloggiz.core.presentation.ObserveAsEvents
import com.sothengski.myloggiz.feature.myloggiz.presentation.preview.LargeFontScale
import com.sothengski.myloggiz.feature.myloggiz.presentation.preview.ScreenPreview
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.RelativeTime
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.listLabel
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Month
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * The home screen. [noteDeleted] is true when the user just deleted a note on
 * the note screen; the list then says "Note deleted" and calls
 * [onNoteDeletedShown] so the message shows once.
 */
@Composable
fun NotesListRoot(
    onOpenNote: (noteId: Long, isNew: Boolean) -> Unit,
    onSearchClick: () -> Unit,
    noteDeleted: Boolean,
    onNoteDeletedShown: () -> Unit,
    viewModel: NotesListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val picker = rememberFilePicker(filter = MarkdownFileFilter, maxBytes = MAX_IMPORT_BYTES) { result ->
        viewModel.onAction(NotesListAction.OnImportPicked(result))
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is NotesListEvent.OpenNote -> onOpenNote(event.noteId, event.isNew)
            is NotesListEvent.ShowMessage -> scope.launch {
                snackbarHostState.showPocketMessage(event.message.asStringAsync(), event.isError)
            }
        }
    }

    LaunchedEffect(noteDeleted) {
        if (noteDeleted) {
            // The message outlives this effect, which restarts once the flag is cleared.
            scope.launch { snackbarHostState.showPocketMessage(getString(Res.string.note_deleted)) }
            onNoteDeletedShown()
        }
    }

    NotesListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onNoteClick = { onOpenNote(it, false) },
        onSearchClick = onSearchClick,
        onImportClick = picker::launch,
    )
}

@Composable
fun NotesListScreen(
    state: NotesListState,
    snackbarHostState: SnackbarHostState,
    onAction: (NotesListAction) -> Unit,
    onNoteClick: (Long) -> Unit,
    onSearchClick: () -> Unit,
    onImportClick: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            // Landscape: keep everything clear of a display cutout or side navigation bar.
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
    ) {
        Column(Modifier.fillMaxSize()) {
            NotesListTopBar(onSearchClick = onSearchClick, onImportClick = onImportClick)
            when {
                state.isLoading -> Unit
                state.isEmpty -> EmptyState(EmptyStateKind.NoNotes)
                else -> NotesList(state = state, onNoteClick = onNoteClick, modifier = Modifier.weight(1f))
            }
        }
        NewNoteFab(
            onClick = { onAction(NotesListAction.OnNewNoteClick) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                .padding(PocketSpacing.s4),
        )
        PocketSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                .padding(start = PocketSpacing.s4, end = PocketSpacing.s4, bottom = SnackbarAboveFab),
        )
    }
}

@Composable
private fun NotesList(
    state: NotesListState,
    onNoteClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pinnedRows = remember(state.pinned) { state.pinned.chunked(2) }
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        if (pinnedRows.isNotEmpty()) {
            item(key = "pinned-label", contentType = "label") { SectionLabel(stringResource(Res.string.pinned)) }
            itemsIndexed(pinnedRows, key = { _, row -> "tiles-${row.first().id}" }, contentType = { _, _ -> "tiles" }) { rowIndex, row ->
                PinnedTileRow(
                    row = row,
                    firstPosition = rowIndex * 2,
                    onNoteClick = onNoteClick,
                    modifier = Modifier.padding(top = if (rowIndex > 0) PocketSpacing.s3 else 0.dp),
                )
            }
        }
        if (state.recent.isNotEmpty()) {
            item(key = "recent-label", contentType = "label") { SectionLabel(stringResource(Res.string.section_recent)) }
            itemsIndexed(state.recent, key = { _, note -> note.id }, contentType = { _, _ -> "card" }) { index, note ->
                NoteCard(
                    title = note.title,
                    preview = note.preview,
                    editedLabel = note.edited.listLabel(),
                    onClick = { onNoteClick(note.id) },
                    modifier = Modifier
                        .padding(horizontal = PocketSpacing.s4)
                        .padding(top = if (index > 0) PocketSpacing.s2 else 0.dp),
                )
            }
        }
        item(key = "count", contentType = "footer") { NoteCountFooter(count = state.totalCount) }
        item(key = "fab-space", contentType = "spacer") {
            Column {
                Spacer(Modifier.height(FabClearance))
                Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
            }
        }
    }
}

/** Two tiles side by side at equal height; an odd last tile keeps half the width. */
@Composable
private fun PinnedTileRow(
    row: List<NoteListItemUi>,
    firstPosition: Int,
    onNoteClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PocketSpacing.s4)
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s3),
    ) {
        row.forEachIndexed { i, note ->
            PinnedTile(
                title = note.title,
                preview = note.preview,
                editedLabel = note.edited.listLabel(),
                pinPosition = firstPosition + i,
                onClick = { onNoteClick(note.id) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
        if (row.size == 1) Spacer(Modifier.weight(1f))
    }
}

/** The design keeps 96dp below the list so New note never covers the last card. */
private val FabClearance = 96.dp

/** On the notes list the snackbar sits 88dp up, above New note (Snackbar README). */
private val SnackbarAboveFab = 88.dp

// ---- Previews: the notes-list.html states ----

private fun item(id: Long, title: String, preview: String, edited: RelativeTime) = NoteListItemUi(id, title, preview, edited)

private val Welcome = item(
    1, "Welcome to MyLoggiz",
    "MyLoggiz keeps your notes as plain Markdown. Type the symbols as you write, then switch to Preview to read the note formatted. The basics Start a line with # to make a heading",
    RelativeTime.Weekday(DayOfWeek.SUNDAY),
)
private val Weekend = item(
    2, "Weekend checklist",
    "Tick items in Preview. The text changes too, so the note still makes sense in any editor. Saturday Farmers market before 10",
    RelativeTime.Minutes(35),
)
private val Snippets = item(3, "Snippets & quotes", "Undo the last commit Keeps your changes and removes only the commit: git reset --soft HEAD~1", RelativeTime.Hours(2))
private val Q4 = item(4, "Q4 planning call", "Owners for each launch need to be named by Friday. Budget review moves to the 12th Ask Dana for the hiring plan", RelativeTime.Yesterday)
private val Gifts = item(5, "Gift ideas", "Mum: the blue ceramic planter Theo: climbing day pass Sam: Piranesi, hardback", RelativeTime.Weekday(DayOfWeek.MONDAY))
private val Sourdough = item(6, "Sourdough timings", "Feed starter at 8, mix at 12. Bulk ferment about 5 hours at 24°C, then shape and cold proof overnight.", RelativeTime.Weekday(DayOfWeek.FRIDAY))
private val Ideas = item(7, "Ideas", "A pocket field guide to city trees Recipe cards written in Markdown", RelativeTime.Date(Month.NOVEMBER, 14))
private val Move = item(8, "Apartment move", "Before Book the van for the 30th Change address at the bank After Measure the hallway for the bookcase", RelativeTime.Date(Month.NOVEMBER, 1))
private val ImportedIdeas = item(9, "Ideas", "From my old editor Weekly review template Learn to bind a notebook by hand", RelativeTime.JustNow)
private val Blank = item(10, "", "", RelativeTime.JustNow)

private val InUse = NotesListState(pinned = listOf(Welcome, Weekend), recent = listOf(Snippets, Q4, Gifts, Sourdough, Ideas, Move), isLoading = false)

@Composable
private fun ListPreview(state: NotesListState, darkTheme: Boolean = false, fontScale: Float = 1f) =
    ScreenPreview(darkTheme = darkTheme, fontScale = fontScale) {
        NotesListScreen(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onNoteClick = {},
            onSearchClick = {},
            onImportClick = {},
        )
    }

@Preview(name = "In use", widthDp = 393, heightDp = 852)
@Composable
private fun InUsePreview() = ListPreview(InUse)

@Preview(name = "First launch", widthDp = 393, heightDp = 852)
@Composable
private fun FirstLaunchPreview() = ListPreview(
    NotesListState(
        pinned = listOf(Welcome.copy(edited = RelativeTime.JustNow)),
        recent = listOf(Weekend.copy(edited = RelativeTime.JustNow), Snippets.copy(edited = RelativeTime.JustNow)),
        isLoading = false,
    ),
)

@Preview(name = "No pinned notes", widthDp = 393, heightDp = 852)
@Composable
private fun NoPinnedPreview() = ListPreview(InUse.copy(pinned = emptyList(), recent = listOf(Weekend, Snippets, Q4, Gifts, Welcome, Sourdough)))

@Preview(name = "Untitled, empty note", widthDp = 393, heightDp = 852)
@Composable
private fun UntitledPreview() = ListPreview(InUse.copy(recent = listOf(Blank) + InUse.recent))

@Preview(name = "No notes", widthDp = 393, heightDp = 852)
@Composable
private fun NoNotesPreview() = ListPreview(NotesListState(isLoading = false))

@Preview(name = "Imported a second Ideas", widthDp = 393, heightDp = 852)
@Composable
private fun ImportedPreview() = ListPreview(InUse.copy(recent = listOf(ImportedIdeas) + InUse.recent))

@Preview(name = "After deleting Snippets & quotes", widthDp = 393, heightDp = 852)
@Composable
private fun DeletedPreview() = ListPreview(InUse.copy(recent = InUse.recent - Snippets))

@Preview(name = "Three pinned notes", widthDp = 393, heightDp = 852)
@Composable
private fun ThreePinnedPreview() = ListPreview(InUse.copy(pinned = listOf(Welcome, Weekend, Q4), recent = InUse.recent - Q4))

@Preview(name = "In use, dark", widthDp = 393, heightDp = 852)
@Composable
private fun InUseDarkPreview() = ListPreview(InUse, darkTheme = true)

@Preview(name = "In use, font scale 2x", widthDp = 393, heightDp = 852)
@Composable
private fun InUseLargeFontPreview() = ListPreview(InUse, fontScale = LargeFontScale)

@Preview(name = "No notes, dark", widthDp = 393, heightDp = 852)
@Composable
private fun NoNotesDarkPreview() = ListPreview(NotesListState(isLoading = false), darkTheme = true)
