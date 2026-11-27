package com.sothengski.myloggiz.feature.myloggiz.presentation.note

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sothengski.myloggiz.core.designsystem.components.DeleteNoteDialog
import com.sothengski.myloggiz.core.designsystem.components.FormattingToolbar
import com.sothengski.myloggiz.core.designsystem.components.MarkdownEditor
import com.sothengski.myloggiz.core.designsystem.components.MarkdownPreview
import com.sothengski.myloggiz.core.designsystem.components.NoteActionsMenu
import com.sothengski.myloggiz.core.designsystem.components.NoteMeta
import com.sothengski.myloggiz.core.designsystem.components.NoteMode
import com.sothengski.myloggiz.core.designsystem.components.NoteTitleField
import com.sothengski.myloggiz.core.designsystem.components.NoteTopBar
import com.sothengski.myloggiz.core.designsystem.components.PocketSnackbarHost
import com.sothengski.myloggiz.core.designsystem.components.showPocketMessage
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.opening_link
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_placeholder_bold
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_placeholder_code
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_placeholder_italic
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_placeholder_link_text
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownDocument
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.files.rememberFileSaver
import com.sothengski.myloggiz.core.presentation.ObserveAsEvents
import com.sothengski.myloggiz.feature.myloggiz.presentation.navigation.NoteRoute
import com.sothengski.myloggiz.feature.myloggiz.presentation.note.markdown.ToolPlaceholders
import com.sothengski.myloggiz.feature.myloggiz.presentation.note.markdown.linkHostLabel
import com.sothengski.myloggiz.feature.myloggiz.presentation.preview.LargeFontScale
import com.sothengski.myloggiz.feature.myloggiz.presentation.preview.ScreenPreview
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.RelativeTime
import com.sothengski.myloggiz.feature.myloggiz.presentation.time.editedLabel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The note screen for [route]. [onBack] returns to the list; [onDeleted] returns to it after a delete. */
@Composable
fun NoteRoot(
    route: NoteRoute,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: NoteViewModel = koinViewModel { parametersOf(route) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val saver = rememberFileSaver(mimeType = MARKDOWN_MIME_TYPE) { result ->
        viewModel.onAction(NoteAction.OnExportResult(result))
    }

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is NoteEvent.ShowMessage -> scope.launch {
                snackbarHostState.showPocketMessage(event.message.asStringAsync(), event.isError)
            }
            is NoteEvent.StartExport -> scope.launch { saver.launch(event.suggestedName.asStringAsync(), event.bytes) }
            NoteEvent.Deleted -> onDeleted()
            NoteEvent.Close -> onBack()
        }
    }

    NoteScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction,
        onBackClick = onBack,
        onLinkClick = { url ->
            // A malformed or relative link can't be opened; then there is nothing to announce.
            val opened = runCatching { uriHandler.openUri(url) }.isSuccess
            if (opened) {
                scope.launch { snackbarHostState.showPocketMessage(getString(Res.string.opening_link, linkHostLabel(url))) }
            }
        },
    )
}

@Composable
fun NoteScreen(
    state: NoteState,
    snackbarHostState: SnackbarHostState,
    onAction: (NoteAction) -> Unit,
    onBackClick: () -> Unit,
    onLinkClick: (url: String) -> Unit,
) {
    val bodyFocus = remember { FocusRequester() }
    val placeholders = ToolPlaceholders(
        bold = stringResource(Res.string.tool_placeholder_bold),
        italic = stringResource(Res.string.tool_placeholder_italic),
        code = stringResource(Res.string.tool_placeholder_code),
        linkText = stringResource(Res.string.tool_placeholder_link_text),
    )

    LaunchedEffect(state.isLoaded, state.mode, state.focusBodyRequested) {
        if (state.isLoaded && state.mode == NoteMode.Edit && state.focusBodyRequested) {
            bodyFocus.requestFocus()
            onAction(NoteAction.OnBodyFocusHandled)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            // Landscape: keep everything clear of a display cutout or side navigation bar.
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                // The toolbar sits above the keyboard, or above the navigation bar when there is none.
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
        ) {
            NoteTopBar(
                mode = state.mode,
                onModeChange = { onAction(NoteAction.OnModeChange(it)) },
                onBackClick = onBackClick,
                onMoreClick = { onAction(NoteAction.OnMoreClick) },
                moreMenu = {
                    NoteActionsMenu(
                        expanded = state.isMenuOpen,
                        isPinned = state.isPinned,
                        onDismissRequest = { onAction(NoteAction.OnMenuDismiss) },
                        onPinToggleClick = { onAction(NoteAction.OnPinToggleClick) },
                        onExportClick = { onAction(NoteAction.OnExportClick) },
                        onDeleteClick = { onAction(NoteAction.OnDeleteClick) },
                    )
                },
            )
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = PocketSpacing.s6, end = PocketSpacing.s6, top = PocketSpacing.s2, bottom = PocketSpacing.s8),
            ) {
                if (state.isLoaded) {
                    NoteContent(state, onAction, onLinkClick, bodyFocus)
                }
            }
            if (state.showToolbar) {
                FormattingToolbar(
                    onToolClick = { onAction(NoteAction.OnToolClick(it, placeholders)) },
                    modifier = Modifier.padding(start = PocketSpacing.s2, end = PocketSpacing.s2, bottom = PocketSpacing.s2),
                )
            }
        }
        PocketSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                .padding(PocketSpacing.s4),
        )
        if (state.isDeleteDialogOpen) {
            DeleteNoteDialog(
                noteTitle = state.title,
                onConfirm = { onAction(NoteAction.OnDeleteConfirm) },
                onDismissRequest = { onAction(NoteAction.OnDeleteDismiss) },
            )
        }
    }
}

@Composable
private fun NoteContent(
    state: NoteState,
    onAction: (NoteAction) -> Unit,
    onLinkClick: (url: String) -> Unit,
    bodyFocus: FocusRequester,
) {
    NoteTitleField(
        value = state.title,
        onValueChange = { onAction(NoteAction.OnTitleChange(it)) },
        onFocusChange = { onAction(NoteAction.OnTitleFocusChange(it)) },
    )
    Spacer(Modifier.height(PocketSpacing.s2))
    NoteMeta(isPinned = state.isPinned, editedLabel = state.edited.editedLabel(), isSaved = state.showSaved)
    Spacer(Modifier.height(PocketSpacing.s5))
    when (state.mode) {
        NoteMode.Edit -> MarkdownEditor(
            value = state.body,
            onValueChange = { onAction(NoteAction.OnBodyChange(it)) },
            modifier = Modifier
                .heightIn(min = EditorMinHeight)
                .onFocusChanged { onAction(NoteAction.OnBodyFocusChange(it.isFocused)) },
            focusRequester = bodyFocus,
        )
        NoteMode.Preview -> MarkdownPreview(
            document = state.document,
            onCheckedChange = { line, checked -> onAction(NoteAction.OnChecklistToggle(line, checked)) },
            onLinkClick = onLinkClick,
        )
    }
}

/** The editor fills at least this much so a tap below short text still starts writing (`.pk-editor pre`). */
private val EditorMinHeight = 240.dp

private const val MARKDOWN_MIME_TYPE = "text/markdown"

// ---- Previews: the note.html states ----

private val WeekendBody = """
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
""".trimIndent()

private val SnippetsBody = """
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
""".trimIndent()

private val WelcomeBody = """
    MyLoggiz keeps your notes as plain **Markdown**. Type the symbols as you write, then switch to *Preview* to read the note formatted.

    ## The basics
    - Start a line with `#` to make a heading
    - Wrap words in `**` for **bold** or `*` for *italic*
    - Start a line with `- ` for a list, or `- [ ] ` for a checklist

    ## Your notes stay here
    Every note lives on this device, with no account and no sync. Export any note as a `.md` file and open it in another editor. More about the format at [commonmark.org](https://commonmark.org).
""".trimIndent()

private val Q4Body = "Owners for each launch need to be named by **Friday**.\n- Budget review moves to the 12th\n- Ask Dana for the hiring plan"

private fun previewState(
    title: String,
    body: String,
    mode: NoteMode = NoteMode.Preview,
    isPinned: Boolean = false,
    edited: RelativeTime = RelativeTime.Minutes(35),
) = NoteState(
    mode = mode,
    isLoaded = true,
    title = title,
    body = TextFieldValue(body, selection = TextRange(body.length)),
    document = MarkdownDocument.parse(body),
    isPinned = isPinned,
    edited = edited,
)

@Composable
private fun NotePreview(state: NoteState, darkTheme: Boolean = false, fontScale: Float = 1f) =
    ScreenPreview(darkTheme = darkTheme, fontScale = fontScale) {
        NoteScreen(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
            onBackClick = {},
            onLinkClick = {},
        )
    }

private val Weekend = previewState("Weekend checklist", WeekendBody, isPinned = true)

@Preview(name = "Read: checklist", widthDp = 393, heightDp = 852)
@Composable
private fun ReadChecklistPreview() = NotePreview(Weekend)

@Preview(name = "Read: code, quotes, lists", widthDp = 393, heightDp = 852)
@Composable
private fun ReadSnippetsPreview() = NotePreview(previewState("Snippets & quotes", SnippetsBody, edited = RelativeTime.Hours(2)))

@Preview(name = "Read: headings and links (pinned)", widthDp = 393, heightDp = 852)
@Composable
private fun ReadWelcomePreview() =
    NotePreview(previewState("Welcome to MyLoggiz", WelcomeBody, isPinned = true, edited = RelativeTime.Weekday(kotlinx.datetime.DayOfWeek.SUNDAY)))

@Preview(name = "Read: empty note", widthDp = 393, heightDp = 852)
@Composable
private fun ReadEmptyPreview() = NotePreview(previewState("", "", edited = RelativeTime.JustNow))

@Preview(name = "Menu: pinned note", widthDp = 393, heightDp = 852)
@Composable
private fun MenuPinnedPreview() = NotePreview(Weekend.copy(isMenuOpen = true))

@Preview(name = "Menu: unpinned note", widthDp = 393, heightDp = 852)
@Composable
private fun MenuUnpinnedPreview() = NotePreview(previewState("Q4 planning call", Q4Body, edited = RelativeTime.Yesterday).copy(isMenuOpen = true))

@Preview(name = "Delete confirmation", widthDp = 393, heightDp = 852)
@Composable
private fun DeleteDialogPreview() =
    NotePreview(previewState("Q4 planning call", Q4Body, edited = RelativeTime.Yesterday).copy(isDeleteDialogOpen = true))

@Preview(name = "Write: editing with the toolbar", widthDp = 393, heightDp = 852)
@Composable
private fun EditingPreview() = NotePreview(previewState("Weekend checklist", WeekendBody, mode = NoteMode.Edit, isPinned = true).copy(isBodyFocused = true))

@Preview(name = "Write: saved while typing", widthDp = 393, heightDp = 852)
@Composable
private fun SavedPreview() =
    NotePreview(previewState("Weekend checklist", WeekendBody, mode = NoteMode.Edit, isPinned = true).copy(isBodyFocused = true, isSaved = true))

@Preview(name = "Write: new note", widthDp = 393, heightDp = 852)
@Composable
private fun NewNotePreview() = NotePreview(previewState("", "", mode = NoteMode.Edit, edited = RelativeTime.JustNow).copy(isBodyFocused = true))

@Preview(name = "Write: editing the title (no toolbar)", widthDp = 393, heightDp = 852)
@Composable
private fun EditingTitlePreview() =
    NotePreview(previewState("Q4 planning call", Q4Body, mode = NoteMode.Edit, edited = RelativeTime.Yesterday).copy(isTitleFocused = true))

@Preview(name = "Read: checklist, dark", widthDp = 393, heightDp = 852)
@Composable
private fun ReadChecklistDarkPreview() = NotePreview(Weekend, darkTheme = true)

@Preview(name = "Write: editing, dark", widthDp = 393, heightDp = 852)
@Composable
private fun EditingDarkPreview() =
    NotePreview(previewState("Weekend checklist", WeekendBody, mode = NoteMode.Edit, isPinned = true).copy(isBodyFocused = true), darkTheme = true)

@Preview(name = "Read: checklist, font scale 2x", widthDp = 393, heightDp = 852)
@Composable
private fun ReadChecklistLargeFontPreview() = NotePreview(Weekend, fontScale = LargeFontScale)
