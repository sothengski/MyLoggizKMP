package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.MyLoggizTheme
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSizes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.designsystem.theme.pocketFocusRing

/** The three Pocket button kinds. */
enum class PocketButtonKind {
    /** `c-primary`: a confirming action that is not destructive. */
    Filled,

    /** `c-error`: Delete, the only destructive action. */
    Danger,

    /** No container, `c-primary` label: Cancel and other dismissive actions. */
    Text,
}

/**
 * Pocket pill button: 44dp tall inside a 48dp touch target, `labelLarge` label,
 * optional 20dp leading icon. Labels are verbs ("Delete", not "OK").
 * At most one filled or danger button per dialog, placed last.
 */
@Composable
fun PocketButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: PocketButtonKind = PocketButtonKind.Filled,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val extra = MyLoggizTheme.colors
    // A c-primary ring would vanish on the c-primary Filled container.
    val ringColor = if (kind == PocketButtonKind.Filled) scheme.onPrimary else scheme.primary
    val buttonModifier = modifier
        .pocketFocusRing(PocketShapes.full, ringColor, visualHeight = PocketSizes.control)
        .heightIn(min = PocketSizes.control)
    val content: @Composable () -> Unit = {
        if (icon != null) {
            PocketIcon(icon, contentDescription = null, size = PocketSizes.iconControl)
            Spacer(Modifier.width(PocketSpacing.s2))
        }
        Text(text = text, maxLines = 1)
    }
    when (kind) {
        PocketButtonKind.Filled, PocketButtonKind.Danger -> Button(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = PocketShapes.full,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (kind == PocketButtonKind.Danger) scheme.error else scheme.primary,
                contentColor = if (kind == PocketButtonKind.Danger) scheme.onError else scheme.onPrimary,
                disabledContainerColor = extra.disabledContainer,
                disabledContentColor = extra.disabledContent,
            ),
            contentPadding = PaddingValues(horizontal = PocketSpacing.s5),
        ) { content() }

        PocketButtonKind.Text -> TextButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            shape = PocketShapes.full,
            colors = ButtonDefaults.textButtonColors(
                contentColor = scheme.primary,
                disabledContentColor = extra.disabledContent,
            ),
            contentPadding = PaddingValues(horizontal = TextKindHorizontalPadding),
        ) { content() }
    }
}

private val TextKindHorizontalPadding = 14.dp

@Composable
private fun ButtonKindsSample(enabled: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
        Row(horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
            PocketButton("Export", onClick = {}, kind = PocketButtonKind.Filled, enabled = enabled)
            PocketButton("Delete", onClick = {}, kind = PocketButtonKind.Danger, enabled = enabled)
            PocketButton("Cancel", onClick = {}, kind = PocketButtonKind.Text, enabled = enabled)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
            PocketButton("Export", onClick = {}, icon = PocketIcons.Export, enabled = enabled)
            PocketButton("Delete", onClick = {}, kind = PocketButtonKind.Danger, icon = PocketIcons.Trash, enabled = enabled)
        }
    }
}

@Preview(name = "Filled, danger, text + icons")
@Composable
private fun PocketButtonPreview() = PocketPreview { ButtonKindsSample(enabled = true) }

@Preview(name = "Disabled")
@Composable
private fun PocketButtonDisabledPreview() = PocketPreview { ButtonKindsSample(enabled = false) }

@Preview(name = "Dark")
@Composable
private fun PocketButtonDarkPreview() = PocketPreview(darkTheme = true) { ButtonKindsSample(enabled = true) }

@Preview(name = "Disabled, dark")
@Composable
private fun PocketButtonDisabledDarkPreview() = PocketPreview(darkTheme = true) { ButtonKindsSample(enabled = false) }

@Preview(name = "Font scale 2x", widthDp = 393)
@Composable
private fun PocketButtonLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { ButtonKindsSample(enabled = true) }
