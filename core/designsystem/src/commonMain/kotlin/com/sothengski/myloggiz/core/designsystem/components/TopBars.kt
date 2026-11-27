package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.action_back_to_notes
import com.sothengski.myloggiz.core.designsystem.generated.resources.action_import
import com.sothengski.myloggiz.core.designsystem.generated.resources.action_more
import com.sothengski.myloggiz.core.designsystem.generated.resources.action_theme_dark
import com.sothengski.myloggiz.core.designsystem.generated.resources.action_theme_light
import com.sothengski.myloggiz.core.designsystem.generated.resources.notes_title
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import org.jetbrains.compose.resources.stringResource

/*
 * The three screen headers. No bar has a fill or shadow: content scrolls under
 * the status bar on c-background. Each bar pads itself for the status bar and,
 * in landscape, for a display cutout or navigation bar at its sides.
 */

/** The top and sides of the safe drawing area: status bar, display cutout, side navigation bar. */
val PocketBarInsets: WindowInsets
    @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)

/**
 * Notes list bar: "Notes" in `displaySmall` with two tonal buttons, Import
 * then the theme toggle, and below it the [SearchFieldEntry] filling the
 * width (`s-4` sides, `s-2` above), which opens search. The screen keeps it
 * fixed while the list scrolls beneath it. [searchFieldModifier] goes on the
 * entry only, for the morph into the search screen's field ([rememberSharedSearchField]).
 *
 * The toggle shows what a tap switches to: a moon while [isDarkTheme] is
 * false, a sun while it is true.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListTopBar(
    onSearchClick: () -> Unit,
    onImportClick: () -> Unit,
    isDarkTheme: Boolean,
    onThemeToggleClick: () -> Unit,
    modifier: Modifier = Modifier,
    searchFieldModifier: Modifier = Modifier,
    windowInsets: WindowInsets = PocketBarInsets,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        TopAppBar(
            title = {
                Text(
                    text = stringResource(Res.string.notes_title),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.displaySmall,
                )
            },
            actions = {
                Row(horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s1)) {
                    PocketIconButton(
                        icon = PocketIcons.Import,
                        contentDescription = stringResource(Res.string.action_import),
                        onClick = onImportClick,
                    )
                    PocketIconButton(
                        icon = if (isDarkTheme) PocketIcons.Sun else PocketIcons.Moon,
                        contentDescription = stringResource(
                            if (isDarkTheme) Res.string.action_theme_light else Res.string.action_theme_dark,
                        ),
                        onClick = onThemeToggleClick,
                    )
                }
                // M3 leaves 4dp at the end; Pocket's list bar has 12dp.
                Spacer(Modifier.width(PocketSpacing.s2))
            },
            expandedHeight = ListBarHeight,
            windowInsets = windowInsets,
            colors = transparentBarColors(),
        )
        SearchFieldEntry(
            onClick = onSearchClick,
            modifier = Modifier
                // Landscape: the entry stays clear of a cutout like the bar above it.
                .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Horizontal))
                .padding(start = PocketSpacing.s4, top = PocketSpacing.s2, end = PocketSpacing.s4)
                .then(searchFieldModifier),
        )
    }
}

/**
 * Note bar, 64dp: Back (platform chevron or arrow), the Edit/Preview toggle
 * centred, and More. Put the [NoteActionsMenu] in [moreMenu] so it anchors to
 * the More button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteTopBar(
    mode: NoteMode,
    onModeChange: (NoteMode) -> Unit,
    onBackClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = PocketBarInsets,
    moreMenu: @Composable () -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = { EditPreviewToggle(mode = mode, onModeChange = onModeChange) },
        modifier = modifier,
        navigationIcon = {
            // M3 leaves 4dp at the start; Pocket's note bar has 8dp.
            PocketIconButton(
                icon = PocketIcons.Back,
                contentDescription = stringResource(Res.string.action_back_to_notes),
                onClick = onBackClick,
                modifier = Modifier.padding(start = NoteBarExtraInset),
            )
        },
        actions = {
            Box {
                PocketIconButton(
                    icon = PocketIcons.More,
                    contentDescription = stringResource(Res.string.action_more),
                    onClick = onMoreClick,
                )
                moreMenu()
            }
            Spacer(Modifier.width(NoteBarExtraInset))
        },
        windowInsets = windowInsets,
        colors = transparentBarColors(),
    )
}

/**
 * Search bar: a standard Back button and the [SearchField] filling the rest.
 * Pass a [focusRequester] to focus the field when the screen opens.
 * [fieldModifier] goes on the field only, for the morph from the notes list's
 * entry ([rememberSharedSearchField]).
 */
@Composable
fun SearchTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    fieldModifier: Modifier = Modifier,
    windowInsets: WindowInsets = PocketBarInsets,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(windowInsets)
            .padding(
                start = PocketSpacing.s2,
                top = PocketSpacing.s2,
                end = PocketSpacing.s4,
                bottom = PocketSpacing.s3,
            ),
        horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PocketIconButton(
            icon = PocketIcons.Back,
            contentDescription = stringResource(Res.string.action_back_to_notes),
            onClick = onBackClick,
            style = PocketIconButtonStyle.Standard,
        )
        SearchField(
            query = query,
            onQueryChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .then(fieldModifier),
            focusRequester = focusRequester,
        )
    }
}

private val ListBarHeight = 60.dp
private val NoteBarExtraInset = 4.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun transparentBarColors() = TopAppBarDefaults.topAppBarColors(
    containerColor = Color.Transparent,
    scrolledContainerColor = Color.Transparent,
    titleContentColor = MaterialTheme.colorScheme.onSurface,
    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
    actionIconContentColor = MaterialTheme.colorScheme.onSurface,
)

/** [isDarkTheme] matches the preview's theme, as the app passes it. */
@Composable
private fun TopBarsSample(isDarkTheme: Boolean = false) {
    val noInsets = WindowInsets(0.dp)
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s4)) {
        NotesListTopBar(
            onSearchClick = {},
            onImportClick = {},
            isDarkTheme = isDarkTheme,
            onThemeToggleClick = {},
            windowInsets = noInsets,
        )
        NoteTopBar(mode = NoteMode.Preview, onModeChange = {}, onBackClick = {}, onMoreClick = {}, windowInsets = noInsets)
        NoteTopBar(mode = NoteMode.Edit, onModeChange = {}, onBackClick = {}, onMoreClick = {}, windowInsets = noInsets)
        SearchTopBar(query = "", onQueryChange = {}, onBackClick = {}, windowInsets = noInsets)
        SearchTopBar(query = "sour", onQueryChange = {}, onBackClick = {}, windowInsets = noInsets)
    }
}

@Preview(name = "List, note (preview + edit), search (empty + query)", widthDp = 393)
@Composable
private fun TopBarsPreview() = PocketPreview { TopBarsSample() }

@Preview(name = "Dark", widthDp = 393)
@Composable
private fun TopBarsDarkPreview() = PocketPreview(darkTheme = true) { TopBarsSample(isDarkTheme = true) }

@Preview(name = "Compact width", widthDp = 320)
@Composable
private fun TopBarsCompactPreview() = PocketPreview { TopBarsSample() }

@Preview(name = "Font scale 2x", widthDp = 393)
@Composable
private fun TopBarsLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { TopBarsSample() }
