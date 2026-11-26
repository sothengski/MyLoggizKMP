package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.menu_delete
import com.sothengski.myloggiz.core.designsystem.generated.resources.menu_export
import com.sothengski.myloggiz.core.designsystem.generated.resources.menu_pin
import com.sothengski.myloggiz.core.designsystem.generated.resources.menu_unpin
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.designsystem.theme.pocketFocusRing
import org.jetbrains.compose.resources.stringResource

/**
 * The note screen's overflow menu: Pin to top / Unpin, Export as .md, and
 * Delete note (in `c-error`, last). At least 224dp wide,
 * `c-surfaceContainerHighest`, `r-md`. Opens from the More button: place it
 * in the same box as that button (see `NoteTopBar`'s `moreMenu` slot).
 * Tapping outside calls [onDismissRequest]. Delete never deletes directly:
 * [onDeleteClick] should open the delete dialog.
 */
@Composable
fun NoteActionsMenu(
    expanded: Boolean,
    isPinned: Boolean,
    onDismissRequest: () -> Unit,
    onPinToggleClick: () -> Unit,
    onExportClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(min = MenuMinWidth),
        shape = PocketShapes.md,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        tonalElevation = 0.dp,
        shadowElevation = MenuShadowElevation,
    ) {
        NoteActionsMenuItems(
            isPinned = isPinned,
            onPinToggleClick = onPinToggleClick,
            onExportClick = onExportClick,
            onDeleteClick = onDeleteClick,
        )
    }
}

@Composable
private fun ColumnScope.NoteActionsMenuItems(
    isPinned: Boolean,
    onPinToggleClick: () -> Unit,
    onExportClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    MenuItem(
        icon = if (isPinned) PocketIcons.Unpin else PocketIcons.Pin,
        label = stringResource(if (isPinned) Res.string.menu_unpin else Res.string.menu_pin),
        iconColor = scheme.onSurfaceVariant,
        labelColor = scheme.onSurface,
        onClick = onPinToggleClick,
    )
    MenuItem(
        icon = PocketIcons.Export,
        label = stringResource(Res.string.menu_export),
        iconColor = scheme.onSurfaceVariant,
        labelColor = scheme.onSurface,
        onClick = onExportClick,
    )
    MenuItem(
        icon = PocketIcons.Trash,
        label = stringResource(Res.string.menu_delete),
        iconColor = scheme.error,
        labelColor = scheme.error,
        onClick = onDeleteClick,
    )
}

@Composable
private fun MenuItem(
    icon: ImageVector,
    label: String,
    iconColor: Color,
    labelColor: Color,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(label, style = MaterialTheme.typography.labelLarge) },
        onClick = onClick,
        modifier = Modifier.pocketFocusRing(RectangleShape, MaterialTheme.colorScheme.primary),
        leadingIcon = {
            // M3 puts 12dp between icon and label; Pocket uses 14dp.
            PocketIcon(icon, contentDescription = null, modifier = Modifier.padding(end = 2.dp))
        },
        colors = MenuDefaults.itemColors(
            textColor = labelColor,
            leadingIconColor = iconColor,
        ),
        contentPadding = PaddingValues(horizontal = PocketSpacing.s4),
    )
}

private val MenuMinWidth = 224.dp

/** Platform shadow standing in for `e-3`; a popup clips custom drop shadows. */
private val MenuShadowElevation = 6.dp

/** Static stand-in for the popup so the menu renders in previews. */
@Composable
private fun MenuPreviewContainer(isPinned: Boolean) {
    Surface(
        modifier = Modifier.widthIn(min = MenuMinWidth),
        shape = PocketShapes.md,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shadowElevation = MenuShadowElevation,
    ) {
        Column(Modifier.padding(vertical = PocketSpacing.s2)) {
            NoteActionsMenuItems(isPinned = isPinned, onPinToggleClick = {}, onExportClick = {}, onDeleteClick = {})
        }
    }
}

@Composable
private fun MenuStates() {
    Row(horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s4)) {
        MenuPreviewContainer(isPinned = false)
        MenuPreviewContainer(isPinned = true)
    }
}

@Preview(name = "Unpinned note, pinned note", widthDp = 520)
@Composable
private fun NoteActionsMenuPreview() = PocketPreview { MenuStates() }

@Preview(name = "Dark", widthDp = 520)
@Composable
private fun NoteActionsMenuDarkPreview() = PocketPreview(darkTheme = true) { MenuStates() }
