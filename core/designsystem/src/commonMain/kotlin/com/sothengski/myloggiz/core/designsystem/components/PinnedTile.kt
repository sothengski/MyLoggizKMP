package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.no_text_yet
import com.sothengski.myloggiz.core.designsystem.generated.resources.pinned
import com.sothengski.myloggiz.core.designsystem.generated.resources.untitled
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.MyLoggizTheme
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSizes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.designsystem.theme.pocketFocusRing
import org.jetbrains.compose.resources.stringResource

/**
 * Coloured tile for a pinned note, shown in a [PinnedTileRow] at the top of
 * the list. `r-xl`, `s-4` padding, 156dp wide and at least 156dp tall:
 * `titleMedium` title (two lines) with a 16dp pin top-right, a three-line
 * `bodyMedium` [preview], and [editedLabel] at the bottom.
 *
 * [pinPosition] is the note's 0-based place in pin order and picks the colour
 * (peach, sage, sky, butter, repeat); colour marks position, never meaning.
 * Untitled and empty notes read as on [NoteCard]. Pass `Modifier.fillMaxHeight()`
 * inside a [PinnedTileRow] so every tile matches the tallest.
 */
@Composable
fun PinnedTile(
    title: String,
    preview: String,
    editedLabel: String,
    pinPosition: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = modifier
            .width(PinnedTileWidth)
            .pocketFocusRing(PocketShapes.xl, scheme.primary),
        shape = PocketShapes.xl,
        colors = CardDefaults.cardColors(
            containerColor = MyLoggizTheme.colors.pinTile(pinPosition),
            contentColor = scheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
    ) {
        Box(modifier = Modifier.fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .heightIn(min = PocketSizes.pinnedTileMinHeight)
                    .fillMaxHeight()
                    .padding(PocketSpacing.s4),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(TileGap)) {
                    Text(
                        text = title.ifBlank { stringResource(Res.string.untitled) },
                        modifier = Modifier.padding(end = PocketSpacing.s6),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (title.isBlank()) scheme.onSurfaceVariant else scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = preview.ifBlank { stringResource(Res.string.no_text_yet) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        fontStyle = if (preview.isBlank()) FontStyle.Italic else null,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = editedLabel,
                    modifier = Modifier.padding(top = TileGap + PocketSpacing.s1),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            PocketIcon(
                PocketIcons.Small.Pin,
                contentDescription = stringResource(Res.string.pinned),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = PocketSpacing.s4, end = PinIconEndPadding),
                size = PocketSizes.iconSmall,
                tint = scheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * The pinned tiles in one row that scrolls sideways (no scroll bar), with an
 * `s-3` gap inside the `s-4` gutter. On a phone the next tile peeks in at the
 * edge. The row is as tall as its tallest tile; give each tile
 * `Modifier.fillMaxHeight()` to match it.
 */
@Composable
fun PinnedTileRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = PocketSpacing.s4),
        horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s3),
        content = content,
    )
}

/** Tiles keep this width in their row (PinnedTile README). */
val PinnedTileWidth = 156.dp

private val TileGap = 6.dp
private val PinIconEndPadding = 14.dp

private val SampleTiles = listOf(
    "Welcome to MyLoggiz" to "MyLoggiz keeps your notes as plain Markdown. Type the symbols as you write, then switch to Preview to read the note formatted.",
    "Weekend checklist" to "Tick items in Preview. The text changes too, so the note still makes sense in any editor.",
    "Snippets & quotes" to "Undo the last commit Keeps your changes and removes only the commit",
    "" to "",
    "Q4 planning call" to "Owners for each launch need to be named by Friday.",
)

@Composable
private fun PinnedTileSamples(count: Int = SampleTiles.size) {
    PinnedTileRow {
        SampleTiles.take(count).forEachIndexed { i, (title, preview) ->
            PinnedTile(title, preview, "4 days ago", pinPosition = i, onClick = {}, modifier = Modifier.fillMaxHeight())
        }
    }
}

@Preview(name = "Row: colour rotation, untitled + empty, scrolls", widthDp = 393)
@Composable
private fun PinnedTilePreview() = PocketPreview { PinnedTileSamples() }

@Preview(name = "Row: one tile", widthDp = 393)
@Composable
private fun PinnedTileSinglePreview() = PocketPreview { PinnedTileSamples(count = 1) }

@Preview(name = "Dark", widthDp = 393)
@Composable
private fun PinnedTileDarkPreview() = PocketPreview(darkTheme = true) { PinnedTileSamples() }

@Preview(name = "Wide", widthDp = 840)
@Composable
private fun PinnedTileWidePreview() = PocketPreview { PinnedTileSamples() }

@Preview(name = "Font scale 2x", widthDp = 393)
@Composable
private fun PinnedTileLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { PinnedTileSamples() }
