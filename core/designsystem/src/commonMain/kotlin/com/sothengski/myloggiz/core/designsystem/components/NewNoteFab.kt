package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.new_note
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.MyLoggizTheme
import com.sothengski.myloggiz.core.designsystem.theme.PocketElevation
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.pocketFocusRing
import com.sothengski.myloggiz.core.designsystem.theme.pocketShadow
import org.jetbrains.compose.resources.stringResource

/**
 * The extended New note button (design: Fab): pencil + "New note", 56dp,
 * `r-lg`, `c-primary`, `e-2` shadow. One per screen, notes list only, pinned
 * bottom-right with `s-4` insets by the screen. The label never collapses.
 */
@Composable
fun NewNoteFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    ExtendedFloatingActionButton(
        text = { Text(stringResource(Res.string.new_note)) },
        icon = { PocketIcon(PocketIcons.Pencil, contentDescription = null) },
        onClick = onClick,
        modifier = modifier
            // c-onPrimary: a c-primary ring would vanish on the c-primary container.
            .pocketFocusRing(PocketShapes.lg, scheme.onPrimary)
            .pocketShadow(PocketElevation.Level2, MyLoggizTheme.colors, PocketShapes.lg),
        shape = PocketShapes.lg,
        containerColor = scheme.primary,
        contentColor = scheme.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
    )
}

@Preview(name = "Default")
@Composable
private fun NewNoteFabPreview() = PocketPreview { NewNoteFab(onClick = {}) }

@Preview(name = "Dark")
@Composable
private fun NewNoteFabDarkPreview() = PocketPreview(darkTheme = true) { NewNoteFab(onClick = {}) }
