package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.preview_empty_note
import com.sothengski.myloggiz.core.designsystem.markdown.InlineSpan
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownBlock
import com.sothengski.myloggiz.core.designsystem.markdown.MarkdownDocument
import com.sothengski.myloggiz.core.designsystem.theme.MyLoggizTheme
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import org.jetbrains.compose.resources.stringResource

/**
 * A note's Markdown rendered for Preview mode (MarkdownPreview README):
 * `#` headlineSmall, `##` titleLarge, `###` titleSmall, body in bodyLarge,
 * `c-primary` list markers, checklist rows, sage quote panels, code on
 * `c-surfaceContainerHigh`, and `c-primary` underlined links.
 *
 * Parse with [MarkdownDocument.parse] outside composition. Ticking a row calls
 * [onCheckedChange] with the item's source line; tapping a link calls
 * [onLinkClick] (the caller opens the system browser). An empty document
 * reads "This note is empty. Switch to Edit to start writing."
 */
@Composable
fun MarkdownPreview(
    document: MarkdownDocument,
    onCheckedChange: (line: Int, checked: Boolean) -> Unit,
    onLinkClick: (url: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    if (document.isEmpty) {
        Text(
            text = stringResource(Res.string.preview_empty_note),
            modifier = modifier,
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurfaceVariant,
        )
        return
    }
    val inlineStyles = InlineStyles(
        link = scheme.primary,
        linkPressedBackground = scheme.primaryContainer,
        linkPressedText = scheme.onPrimaryContainer,
        codeBackground = scheme.surfaceContainerHigh,
        codeFamily = MyLoggizTheme.codeTextStyle.fontFamily,
    )
    Column(modifier = modifier.fillMaxWidth()) {
        var previousBottom: Dp? = null
        document.blocks.forEach { block ->
            val spacing = block.spacing()
            // CSS-style collapsing margins: the larger of the two wins; none above the first block.
            val gap = previousBottom?.let { maxOf(it, spacing.top) } ?: 0.dp
            Box(Modifier.padding(top = gap)) {
                MarkdownBlockContent(
                    block = block,
                    inlineStyles = inlineStyles,
                    onCheckedChange = onCheckedChange,
                    onLinkClick = onLinkClick,
                )
            }
            previousBottom = spacing.bottom
        }
    }
}

private data class BlockSpacing(val top: Dp, val bottom: Dp)

/** Margins from the Pocket `.pk-md` rules. */
private fun MarkdownBlock.spacing(): BlockSpacing = when (this) {
    is MarkdownBlock.Heading -> when (level) {
        1, 2 -> BlockSpacing(top = PocketSpacing.s6, bottom = PocketSpacing.s2)
        else -> BlockSpacing(top = PocketSpacing.s5, bottom = PocketSpacing.s1)
    }
    is MarkdownBlock.Paragraph, is MarkdownBlock.BulletList, is MarkdownBlock.OrderedList ->
        BlockSpacing(top = 0.dp, bottom = ParagraphGap)
    is MarkdownBlock.Checklist, is MarkdownBlock.Quote, is MarkdownBlock.CodeBlock ->
        BlockSpacing(top = 0.dp, bottom = PocketSpacing.s4)
}

private val ParagraphGap = 14.dp
private val ListIndent = 22.dp
private val ListItemGap = 4.dp
private val PanelVerticalPadding = 14.dp

@Composable
private fun MarkdownBlockContent(
    block: MarkdownBlock,
    inlineStyles: InlineStyles,
    onCheckedChange: (line: Int, checked: Boolean) -> Unit,
    onLinkClick: (url: String) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    when (block) {
        is MarkdownBlock.Heading -> Text(
            text = block.content.toAnnotatedString(inlineStyles, onLinkClick),
            modifier = Modifier.semantics { heading() },
            style = when (block.level) {
                1 -> type.headlineSmall
                2 -> type.titleLarge
                else -> type.titleSmall
            },
            color = scheme.onSurface,
        )

        is MarkdownBlock.Paragraph -> Text(
            text = block.content.toAnnotatedString(inlineStyles, onLinkClick),
            style = type.bodyLarge,
            color = scheme.onSurface,
        )

        is MarkdownBlock.BulletList -> ListItems(
            markers = block.items.map { BulletMarker },
            items = block.items.map { it.toAnnotatedString(inlineStyles, onLinkClick) },
        )

        is MarkdownBlock.OrderedList -> ListItems(
            markers = block.items.map { "${it.number}. " },
            items = block.items.map { it.content.toAnnotatedString(inlineStyles, onLinkClick) },
        )

        is MarkdownBlock.Checklist -> Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
            block.items.forEach { entry ->
                ChecklistItem(
                    text = entry.content.toAnnotatedString(inlineStyles, onLinkClick),
                    checked = entry.checked,
                    onCheckedChange = { checked -> onCheckedChange(entry.line, checked) },
                )
            }
        }

        is MarkdownBlock.Quote -> Text(
            text = block.content.toAnnotatedString(inlineStyles, onLinkClick),
            modifier = Modifier
                .fillMaxWidth()
                .background(MyLoggizTheme.colors.pinSage, PocketShapes.lg)
                .padding(horizontal = PocketSpacing.s4, vertical = PanelVerticalPadding),
            style = type.bodyLarge,
            color = scheme.onSurface,
        )

        is MarkdownBlock.CodeBlock -> CodePanel(language = block.language, code = block.code)
    }
}

private const val BulletMarker = "• "

@Composable
private fun ListItems(markers: List<String>, items: List<AnnotatedString>) {
    val scheme = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.bodyLarge
    Column(verticalArrangement = Arrangement.spacedBy(ListItemGap)) {
        items.forEachIndexed { index, item ->
            Row {
                // The marker hangs in the 22dp indent, right-aligned to the text like a CSS outside marker.
                Text(
                    text = markers[index],
                    modifier = Modifier.width(ListIndent),
                    style = style,
                    color = scheme.primary,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false,
                )
                Text(text = item, modifier = Modifier.weight(1f), style = style, color = scheme.onSurface)
            }
        }
    }
}

@Composable
private fun CodePanel(language: String?, code: String) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(scheme.surfaceContainerHigh, PocketShapes.md)
            .padding(
                start = PocketSpacing.s4,
                end = PocketSpacing.s4,
                top = if (language != null) PocketSpacing.s2 else PanelVerticalPadding,
                bottom = PanelVerticalPadding,
            ),
    ) {
        if (language != null) {
            Text(
                text = language,
                modifier = Modifier.padding(bottom = CodeLabelGap),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
        Text(
            text = code,
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            style = MyLoggizTheme.codeTextStyle,
            color = scheme.onSurface,
            softWrap = false,
        )
    }
}

/** Label at 8dp, code at 30dp: 8 + 16 (labelSmall line) + 6. */
private val CodeLabelGap = 6.dp

private class InlineStyles(
    val link: Color,
    val linkPressedBackground: Color,
    val linkPressedText: Color,
    val codeBackground: Color,
    val codeFamily: FontFamily?,
)

private fun List<InlineSpan>.toAnnotatedString(
    styles: InlineStyles,
    onLinkClick: (url: String) -> Unit,
): AnnotatedString = buildAnnotatedString {
    forEach { span ->
        val spanStyle = SpanStyle(
            fontWeight = if (span.bold) FontWeight.Bold else null,
            fontStyle = if (span.italic) FontStyle.Italic else null,
            fontFamily = if (span.code) styles.codeFamily else null,
            fontSize = if (span.code) InlineCodeSize else TextUnit.Unspecified,
            background = if (span.code) styles.codeBackground else Color.Unspecified,
        )
        val url = span.linkUrl
        if (url != null) {
            val link = LinkAnnotation.Url(
                url = url,
                styles = TextLinkStyles(
                    style = SpanStyle(color = styles.link, textDecoration = TextDecoration.Underline),
                    pressedStyle = SpanStyle(
                        color = styles.linkPressedText,
                        background = styles.linkPressedBackground,
                        textDecoration = TextDecoration.Underline,
                    ),
                ),
                linkInteractionListener = { onLinkClick(url) },
            )
            withLink(link) { withStyle(spanStyle) { append(span.text) } }
        } else {
            withStyle(spanStyle) { append(span.text) }
        }
    }
}

/** Inline code is 0.88em of the surrounding text (`.pk-md code`). */
private val InlineCodeSize = 0.88.em

private val SampleWelcome = """
    MyLoggiz keeps your notes as plain **Markdown**. Type the symbols as you write, then switch to *Preview* to read the note formatted.

    ## The basics
    - Start a line with `#` to make a heading
    - Wrap words in `**` for **bold** or `*` for *italic*
    - Start a line with `- ` for a list, or `- [ ] ` for a checklist

    ## Your notes stay here
    Every note lives on this device, with no account and no sync. More about the format at [commonmark.org](https://commonmark.org).
""".trimIndent()

private val SampleWeekend = """
    Tick items in **Preview**. The text changes too, so the note still makes sense in any editor.

    ## Saturday
    - [x] Farmers market before 10
    - [ ] Return library books
    - [ ] Call grandma

    ## Sunday
    - [ ] Bike tune-up at *Spoke & Chain*
    - [x] Water the plants

    > Leave Sunday evening empty.
""".trimIndent()

private val SampleSnippets = """
    # Snippets
    ## Undo the last commit
    Keeps your changes and removes only the commit:

    ```bash
    git reset --soft HEAD~1
    ```

    ### Worth keeping
    > The faintest ink is better than the best memory.
    > *Chinese proverb*

    Reading list:
    1. *A Pattern Language* by Christopher Alexander
    2. *The Elements of Typographic Style*
    3. [The Markdown guide](https://www.markdownguide.org)

    ```
    a very long line of code that does not wrap and scrolls sideways instead of breaking
    ```
""".trimIndent()

@Composable
private fun PreviewSample(markdown: String) {
    MarkdownPreview(
        document = MarkdownDocument.parse(markdown),
        onCheckedChange = { _, _ -> },
        onLinkClick = {},
    )
}

@Preview(name = "Welcome: lists, inline code, link", widthDp = 393)
@Composable
private fun MarkdownPreviewWelcomePreview() = PocketPreview { PreviewSample(SampleWelcome) }

@Preview(name = "Weekend checklist", widthDp = 393)
@Composable
private fun MarkdownPreviewWeekendPreview() = PocketPreview { PreviewSample(SampleWeekend) }

@Preview(name = "Snippets: headings, code, quote, numbered", widthDp = 393, heightDp = 900)
@Composable
private fun MarkdownPreviewSnippetsPreview() = PocketPreview { PreviewSample(SampleSnippets) }

@Preview(name = "Empty note", widthDp = 393)
@Composable
private fun MarkdownPreviewEmptyPreview() = PocketPreview { PreviewSample("") }

@Preview(name = "Weekend, dark", widthDp = 393)
@Composable
private fun MarkdownPreviewWeekendDarkPreview() = PocketPreview(darkTheme = true) { PreviewSample(SampleWeekend) }

@Preview(name = "Snippets, dark", widthDp = 393, heightDp = 900)
@Composable
private fun MarkdownPreviewSnippetsDarkPreview() = PocketPreview(darkTheme = true) { PreviewSample(SampleSnippets) }

@Preview(name = "Empty, dark", widthDp = 393)
@Composable
private fun MarkdownPreviewEmptyDarkPreview() = PocketPreview(darkTheme = true) { PreviewSample("") }

@Preview(name = "Weekend, font scale 2x", widthDp = 393, heightDp = 1200)
@Composable
private fun MarkdownPreviewLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { PreviewSample(SampleWeekend) }
