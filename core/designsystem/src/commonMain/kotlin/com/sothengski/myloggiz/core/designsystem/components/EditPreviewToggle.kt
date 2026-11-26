package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.mode_edit
import com.sothengski.myloggiz.core.designsystem.generated.resources.mode_preview
import com.sothengski.myloggiz.core.designsystem.generated.resources.toggle_edit_or_preview
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSizes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.designsystem.theme.pocketFocusRing
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The two note modes. Notes open in [Preview]; New note opens in [Edit]. */
enum class NoteMode {
    /** Raw Markdown editing. */
    Edit,

    /** The formatted note. */
    Preview,
}

/**
 * Two-segment Edit / Preview switch in the note bar: a 44dp `c-surface` pill
 * track (the same height as a [PocketButton]) with a 4dp inset around 36dp
 * segments, each with a 20dp icon and a `labelLarge` label. The selected
 * segment uses `c-primaryContainer`. There is no disabled state.
 */
@Composable
fun EditPreviewToggle(
    mode: NoteMode,
    onModeChange: (NoteMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groupLabel = stringResource(Res.string.toggle_edit_or_preview)
    val scheme = MaterialTheme.colorScheme
    val trackColor = scheme.surfaceContainerLowest
    // Each 36dp segment sits centred in its 48dp touch target, so the row is
    // 48dp tall. The 44dp track is drawn behind it, like a button's 44dp
    // container inside its 48dp touch target, which leaves the 4dp inset.
    SingleChoiceSegmentedButtonRow(
        modifier = modifier
            .semantics { contentDescription = groupLabel }
            .drawBehind { drawTrack(trackColor) }
            .padding(horizontal = ToggleInset),
        // The row spaces segments by -space (it overlaps M3 borders).
        space = -SegmentGap,
    ) {
        NoteMode.entries.forEach { segment ->
            SegmentedButton(
                selected = segment == mode,
                onClick = { onModeChange(segment) },
                shape = PocketShapes.full,
                // A non-zero min height overrides M3's 40dp segment minimum.
                modifier = Modifier
                    .pocketFocusRing(
                        shape = PocketShapes.full,
                        color = scheme.primary,
                        visualHeight = SegmentHeight,
                    )
                    .heightIn(min = SegmentHeight),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = scheme.primaryContainer,
                    activeContentColor = scheme.onPrimaryContainer,
                    activeBorderColor = Color.Transparent,
                    inactiveContainerColor = Color.Transparent,
                    inactiveContentColor = scheme.onSurfaceVariant,
                    inactiveBorderColor = Color.Transparent,
                ),
                border = BorderStroke(width = 1.dp, color = Color.Transparent),
                contentPadding = PaddingValues(start = 12.dp, end = 14.dp),
                icon = {
                    PocketIcon(segment.icon, contentDescription = null, size = PocketSizes.iconControl)
                },
                label = { Text(stringResource(segment.label)) },
            )
        }
    }
}

/**
 * The pill track: 44dp tall and centred in the 48dp row. When a large font
 * grows the segments past the touch target, the track fills the row instead.
 */
private fun DrawScope.drawTrack(color: Color) {
    val trackHeight = if (size.height > PocketSizes.touchTarget.toPx()) {
        size.height
    } else {
        minOf(PocketSizes.control.toPx(), size.height)
    }
    drawRoundRect(
        color = color,
        topLeft = Offset(0f, (size.height - trackHeight) / 2),
        size = Size(size.width, trackHeight),
        cornerRadius = CornerRadius(trackHeight / 2),
    )
}

private val ToggleInset = 4.dp
private val SegmentGap = 2.dp
private val SegmentHeight = 36.dp

private val NoteMode.icon: ImageVector
    get() = when (this) {
        NoteMode.Edit -> PocketIcons.Pencil
        NoteMode.Preview -> PocketIcons.Eye
    }

private val NoteMode.label: StringResource
    get() = when (this) {
        NoteMode.Edit -> Res.string.mode_edit
        NoteMode.Preview -> Res.string.mode_preview
    }

@Preview(name = "Edit selected")
@Composable
private fun EditSelectedPreview() = PocketPreview { EditPreviewToggle(mode = NoteMode.Edit, onModeChange = {}) }

@Preview(name = "Preview selected")
@Composable
private fun PreviewSelectedPreview() = PocketPreview { EditPreviewToggle(mode = NoteMode.Preview, onModeChange = {}) }

@Preview(name = "Dark, both modes")
@Composable
private fun EditPreviewToggleDarkPreview() = PocketPreview(darkTheme = true) {
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
        EditPreviewToggle(mode = NoteMode.Edit, onModeChange = {})
        EditPreviewToggle(mode = NoteMode.Preview, onModeChange = {})
    }
}

@Preview(name = "Font scale 2x")
@Composable
private fun EditPreviewToggleLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) {
    EditPreviewToggle(mode = NoteMode.Preview, onModeChange = {})
}
