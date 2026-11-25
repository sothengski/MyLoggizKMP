package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.MyLoggizTheme
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSizes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.designsystem.theme.pocketFocusRing

/** Pocket icon button variants. */
enum class PocketIconButtonStyle {
    /** Default: a 44dp `c-surface` disc on `c-background` (bar actions). */
    Tonal,

    /** 44dp, no container (Back on the search screen). */
    Standard,

    /** 40dp, no container (Clear inside the search field). */
    Small,
}

/**
 * Round icon-only button with a 24dp icon in `c-onSurface`, always inside a
 * 48dp touch target. [contentDescription] names the action ("Import a .md file").
 */
@Composable
fun PocketIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: PocketIconButtonStyle = PocketIconButtonStyle.Tonal,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val extra = MyLoggizTheme.colors
    val visualSize = if (style == PocketIconButtonStyle.Small) PocketSizes.smallControl else PocketSizes.control
    val buttonModifier = modifier
        .pocketFocusRing(PocketShapes.full, scheme.primary, visualSize, visualSize)
        .padding((PocketSizes.touchTarget - visualSize) / 2)
        .size(visualSize)
    val iconContent: @Composable () -> Unit = {
        PocketIcon(icon, contentDescription = contentDescription)
    }
    when (style) {
        PocketIconButtonStyle.Tonal -> FilledTonalIconButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = PocketShapes.full,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = scheme.surfaceContainerLowest,
                contentColor = scheme.onSurface,
                disabledContainerColor = extra.disabledContainer,
                disabledContentColor = extra.disabledContent,
            ),
            content = iconContent,
        )

        PocketIconButtonStyle.Standard, PocketIconButtonStyle.Small -> IconButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = PocketShapes.full,
            colors = IconButtonDefaults.iconButtonColors(
                contentColor = scheme.onSurface,
                disabledContentColor = extra.disabledContent,
            ),
            content = iconContent,
        )
    }
}

@Composable
private fun IconButtonsSample(enabled: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
        Row {
            PocketIconButton(PocketIcons.Import, "Import a .md file", onClick = {}, enabled = enabled)
            PocketIconButton(PocketIcons.Search, "Search", onClick = {}, enabled = enabled)
        }
        Row {
            PocketIconButton(PocketIcons.BackIos, "Back to notes", onClick = {}, style = PocketIconButtonStyle.Standard, enabled = enabled)
            PocketIconButton(PocketIcons.BackAndroid, "Back to notes", onClick = {}, style = PocketIconButtonStyle.Standard, enabled = enabled)
        }
        Row {
            PocketIconButton(PocketIcons.Close, "Clear search", onClick = {}, style = PocketIconButtonStyle.Small, enabled = enabled)
        }
    }
}

@Preview(name = "Tonal, standard, small")
@Composable
private fun PocketIconButtonPreview() = PocketPreview { IconButtonsSample(enabled = true) }

@Preview(name = "Disabled")
@Composable
private fun PocketIconButtonDisabledPreview() = PocketPreview { IconButtonsSample(enabled = false) }

@Preview(name = "Dark")
@Composable
private fun PocketIconButtonDarkPreview() = PocketPreview(darkTheme = true) { IconButtonsSample(enabled = true) }

@Preview(name = "Disabled, dark")
@Composable
private fun PocketIconButtonDisabledDarkPreview() = PocketPreview(darkTheme = true) { IconButtonsSample(enabled = false) }
