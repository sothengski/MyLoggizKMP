package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_bold
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_bulleted_list
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_checklist
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_code_block
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_heading
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_italic
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_link
import com.sothengski.myloggiz.core.designsystem.generated.resources.tool_quote
import com.sothengski.myloggiz.core.designsystem.generated.resources.toolbar_formatting
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.MyLoggizTheme
import com.sothengski.myloggiz.core.designsystem.theme.PocketElevation
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSizes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.designsystem.theme.pocketFocusRing
import com.sothengski.myloggiz.core.designsystem.theme.pocketShadow
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The toolbar's tools, in design order. Each one inserts the Markdown a user
 * could type by hand; applying it to the text is the caller's job.
 */
enum class FormattingTool {
    /** `## ` at line start. */
    Heading,

    /** `**…**` around the selection. */
    Bold,

    /** `*…*` around the selection. */
    Italic,

    /** `- ` at line start. */
    BulletedList,

    /** `- [ ] ` at line start. */
    Checklist,

    /** `> ` at line start. */
    Quote,

    /** A fenced code block. */
    CodeBlock,

    /** `[text](https://)`. */
    Link,
}

/**
 * The floating Markdown toolbar above the keyboard: `c-surface` bar, `r-sm`
 * (the same radius as its buttons),
 * `e-1` shadow, `s-1` padding, eight 44dp tool buttons with `c-primary` icons.
 * Show it only in edit mode while the body has focus; the screen places it
 * `s-2` from the screen edges. When the tools don't fit (phones under 376dp),
 * the row scrolls sideways.
 */
@Composable
fun FormattingToolbar(
    onToolClick: (FormattingTool) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val toolbarLabel = stringResource(Res.string.toolbar_formatting)
    Surface(
        modifier = modifier
            .pocketShadow(PocketElevation.Level1, MyLoggizTheme.colors, PocketShapes.sm)
            .semantics { contentDescription = toolbarLabel },
        shape = PocketShapes.sm,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        // Spread the tools across the bar when they fit; on narrow phones the
        // row keeps its 44dp tools and scrolls sideways instead of cutting off Link.
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .widthIn(min = maxWidth)
                    .padding(PocketSpacing.s1),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FormattingTool.entries.forEach { tool ->
                    ToolButton(tool = tool, enabled = enabled, onClick = { onToolClick(tool) })
                }
            }
        }
    }
}

@Composable
private fun ToolButton(
    tool: FormattingTool,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .pocketFocusRing(PocketShapes.sm, scheme.primary)
            .size(PocketSizes.control),
        enabled = enabled,
        shape = PocketShapes.sm,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = scheme.primary,
            disabledContentColor = MyLoggizTheme.colors.disabledContent,
        ),
    ) {
        PocketIcon(tool.icon, contentDescription = stringResource(tool.label))
    }
}

private val FormattingTool.icon: ImageVector
    get() = when (this) {
        FormattingTool.Heading -> PocketIcons.Heading
        FormattingTool.Bold -> PocketIcons.Bold
        FormattingTool.Italic -> PocketIcons.Italic
        FormattingTool.BulletedList -> PocketIcons.BulletedList
        FormattingTool.Checklist -> PocketIcons.Checklist
        FormattingTool.Quote -> PocketIcons.Quote
        FormattingTool.CodeBlock -> PocketIcons.Code
        FormattingTool.Link -> PocketIcons.Link
    }

private val FormattingTool.label: StringResource
    get() = when (this) {
        FormattingTool.Heading -> Res.string.tool_heading
        FormattingTool.Bold -> Res.string.tool_bold
        FormattingTool.Italic -> Res.string.tool_italic
        FormattingTool.BulletedList -> Res.string.tool_bulleted_list
        FormattingTool.Checklist -> Res.string.tool_checklist
        FormattingTool.Quote -> Res.string.tool_quote
        FormattingTool.CodeBlock -> Res.string.tool_code_block
        FormattingTool.Link -> Res.string.tool_link
    }

@Preview(name = "Edit mode", widthDp = 393)
@Composable
private fun FormattingToolbarPreview() = PocketPreview { FormattingToolbar(onToolClick = {}) }

@Preview(name = "Disabled", widthDp = 393)
@Composable
private fun FormattingToolbarDisabledPreview() = PocketPreview { FormattingToolbar(onToolClick = {}, enabled = false) }

@Preview(name = "Dark", widthDp = 393)
@Composable
private fun FormattingToolbarDarkPreview() = PocketPreview(darkTheme = true) { FormattingToolbar(onToolClick = {}) }

/**
 * A 360dp phone: the toolbar gets 344dp (8dp screen margins) but its tools need
 * 360dp, so the row scrolls sideways to reach Link (agreed; the design has no
 * narrow layout).
 */
@Preview(name = "360dp phone: scrolls", widthDp = 376)
@Composable
private fun FormattingToolbarNarrowPreview() = PocketPreview { FormattingToolbar(onToolClick = {}) }
