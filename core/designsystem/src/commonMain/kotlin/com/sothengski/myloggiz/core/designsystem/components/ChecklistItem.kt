package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSizes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.designsystem.theme.pocketFocusRing

/**
 * A tappable Markdown checklist row (`- [ ]` / `- [x]`) in Preview.
 * 48dp min height, `c-surface`, `r-md`, a 22dp round box (2dp `c-outline`
 * ring; checked fills `c-primary` with a check). Checked text turns
 * `c-onSurfaceVariant` with a strikethrough. Long text wraps onto as many
 * lines as it needs and the box stays vertically centred on the whole text.
 * Tapping calls [onCheckedChange]; rewriting the Markdown and saving is the
 * caller's job.
 */
@Composable
fun ChecklistItem(
    text: AnnotatedString,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier
            .pocketFocusRing(PocketShapes.md, scheme.primary)
            .semantics { role = Role.Checkbox },
        shape = PocketShapes.md,
        color = scheme.surfaceContainerLowest,
        contentColor = scheme.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = PocketSizes.touchTarget)
                .padding(horizontal = RowHorizontalPadding, vertical = RowVerticalPadding),
            horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CheckBox(checked = checked)
            Text(
                text = text,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = if (checked) scheme.onSurfaceVariant else scheme.onSurface,
                textDecoration = if (checked) TextDecoration.LineThrough else null,
            )
        }
    }
}

/** Plain-text convenience overload of [ChecklistItem]. */
@Composable
fun ChecklistItem(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    ChecklistItem(AnnotatedString(text), checked, onCheckedChange, modifier)
}

@Composable
private fun CheckBox(checked: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(BoxSize)
            .then(
                if (checked) {
                    Modifier.background(scheme.primary, PocketShapes.full)
                } else {
                    Modifier.border(BoxRingWidth, scheme.outline, PocketShapes.full)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            PocketIcon(
                PocketIcons.Small.Check,
                contentDescription = null,
                size = PocketSizes.iconSmall,
                tint = scheme.onPrimary,
            )
        }
    }
}

private val BoxSize = 22.dp
private val BoxRingWidth = 2.dp
private val RowHorizontalPadding = 14.dp
private val RowVerticalPadding = 10.dp

@Composable
private fun ChecklistStates() {
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
        ChecklistItem("Return library books", checked = false, onCheckedChange = {})
        ChecklistItem("Farmers market before 10", checked = true, onCheckedChange = {})
        ChecklistItem(
            text = buildAnnotatedString {
                append("Bike tune-up at ")
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append("Spoke & Chain") }
                append(", then pick up the new inner tube on the way back")
            },
            checked = false,
            onCheckedChange = {},
        )
        ChecklistItem(
            "Long checked item that wraps onto a second line so the strikethrough spans both",
            checked = true,
            onCheckedChange = {},
        )
        ChecklistItem(
            "Build the iOS app from Xcode, install it on a real phone and walk through every screen once before tagging the release",
            checked = false,
            onCheckedChange = {},
        )
    }
}

@Preview(name = "Unchecked, checked, two and three lines", widthDp = 360)
@Composable
private fun ChecklistItemPreview() = PocketPreview { ChecklistStates() }

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun ChecklistItemDarkPreview() = PocketPreview(darkTheme = true) { ChecklistStates() }

@Preview(name = "Font scale 2x", widthDp = 360)
@Composable
private fun ChecklistItemLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { ChecklistStates() }
