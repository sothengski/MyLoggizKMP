package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import com.sothengski.myloggiz.core.designsystem.markdown.BulletShape
import com.sothengski.myloggiz.core.designsystem.markdown.bulletShape
import com.sothengski.myloggiz.core.designsystem.markdown.orderedMarker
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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

/**
 * One block. [depth] is how many lists the block sits in plus one (1 at the top
 * level); it picks the list markers for nested lists.
 */
@Composable
private fun MarkdownBlockContent(
    block: MarkdownBlock,
    inlineStyles: InlineStyles,
    onCheckedChange: (line: Int, checked: Boolean) -> Unit,
    onLinkClick: (url: String) -> Unit,
    depth: Int = 1,
) {
    val nested: @Composable (List<MarkdownBlock>) -> Unit = { children ->
        NestedBlocks(children, depth + 1, inlineStyles, onCheckedChange, onLinkClick)
    }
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

        is MarkdownBlock.BulletList -> Column(verticalArrangement = Arrangement.spacedBy(ListItemGap)) {
            block.items.forEach { item ->
                Column {
                    ListItemRow(
                        marker = { BulletMarker(bulletShape(depth)) },
                        text = item.content.toAnnotatedString(inlineStyles, onLinkClick),
                    )
                    nested(item.children)
                }
            }
        }

        is MarkdownBlock.OrderedList -> Column(verticalArrangement = Arrangement.spacedBy(ListItemGap)) {
            block.items.forEach { item ->
                Column {
                    ListItemRow(
                        marker = { NumberMarker(orderedMarker(item.number, depth)) },
                        text = item.content.toAnnotatedString(inlineStyles, onLinkClick),
                    )
                    nested(item.children)
                }
            }
        }

        is MarkdownBlock.Checklist -> Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s2)) {
            block.items.forEach { entry ->
                Column {
                    ChecklistItem(
                        text = entry.content.toAnnotatedString(inlineStyles, onLinkClick),
                        checked = entry.checked,
                        onCheckedChange = { checked -> onCheckedChange(entry.line, checked) },
                    )
                    nested(entry.children)
                }
            }
        }

        // The sage panel holds the quote's own blocks (text, lists, checklists, code), s-2 apart.
        is MarkdownBlock.Quote -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MyLoggizTheme.colors.pinSage, PocketShapes.lg)
                .padding(horizontal = PocketSpacing.s4, vertical = PanelVerticalPadding),
            verticalArrangement = Arrangement.spacedBy(PocketSpacing.s2),
        ) {
            block.blocks.forEach { quoted ->
                MarkdownBlockContent(quoted, inlineStyles, onCheckedChange, onLinkClick, depth)
            }
        }

        is MarkdownBlock.CodeBlock -> CodePanel(language = block.language, code = block.code)
    }
}

/**
 * What is nested in a list item, 22dp in so it starts where the item's text
 * starts (or 22dp in from a checklist row). Nested bulleted and numbered lists
 * sit 4dp below the item; checklists, code and anything else sit `s-2` below.
 */
@Composable
private fun NestedBlocks(
    children: List<MarkdownBlock>,
    depth: Int,
    inlineStyles: InlineStyles,
    onCheckedChange: (line: Int, checked: Boolean) -> Unit,
    onLinkClick: (url: String) -> Unit,
) {
    if (children.isEmpty()) return
    Column(Modifier.fillMaxWidth().padding(start = ListIndent)) {
        children.forEach { child ->
            val gap = if (child is MarkdownBlock.BulletList || child is MarkdownBlock.OrderedList) ListItemGap else PocketSpacing.s2
            Box(Modifier.padding(top = gap)) {
                MarkdownBlockContent(child, inlineStyles, onCheckedChange, onLinkClick, depth)
            }
        }
    }
}

/** A list item's first line: the [marker] hangs in the 22dp indent, the text fills the rest. */
@Composable
private fun ListItemRow(marker: @Composable () -> Unit, text: AnnotatedString) {
    Row {
        Box(Modifier.width(ListIndent), contentAlignment = Alignment.TopEnd) { marker() }
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * `1.`, `a.` or `i.` in `c-primary`, right-aligned against the text like a CSS
 * outside marker. A wide marker (`viii.`) grows to the left rather than wrapping.
 */
@Composable
private fun NumberMarker(label: String) {
    Text(
        text = label,
        modifier = Modifier
            .wrapContentWidth(Alignment.End, unbounded = true)
            .padding(end = MarkerGap),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        softWrap = false,
    )
}

/** A disc, ring or square in `c-primary`, centred on the item's first line. */
@Composable
private fun BulletMarker(shape: BulletShape) {
    val style = MaterialTheme.typography.bodyLarge
    val color = MaterialTheme.colorScheme.primary
    val density = LocalDensity.current
    val lineHeight = with(density) { style.lineHeight.toDp() }
    val size = with(density) { (style.fontSize * BulletSizeEm).toDp() }
    Box(Modifier.height(lineHeight).padding(end = MarkerGap), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            when (shape) {
                BulletShape.Disc -> drawCircle(color)
                BulletShape.Ring -> {
                    val stroke = this.size.minDimension * RingStrokeFraction
                    drawCircle(color, radius = (this.size.minDimension - stroke) / 2, style = Stroke(stroke))
                }
                BulletShape.Square -> drawRect(color)
            }
        }
    }
}

/** Space between a marker and the item text. */
private val MarkerGap = 6.dp

/** Bullets are about a third of the text size, like a browser's list bullets. */
private const val BulletSizeEm = 0.35f

private const val RingStrokeFraction = 0.22f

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

private val SampleTrip = """
    ## Before we go
    1. Book the flights
    2. Reserve the flat in Alfama
       1. Ask about late check-in
       2. Confirm the deposit
          1. Card, not cash
    3. Packing
       - Light jacket
       - Walking shoes

    ## Ideas for the evenings
    - Food
      - Fado dinner
        - Book a table for Friday
      - Time Out Market
    - Views
      1. Miradouro da Senhora do Monte
      2. Santa Luzia at sunset
""".trimIndent()

private val SampleRelease = """
    ## Ship 2.4
    - [x] Freeze the branch
    - [ ] Run the checks
      - [x] Unit tests on both platforms
      - [ ] Build the iOS app from Xcode, install it on a real phone and walk through every screen once before tagging
      ```bash
      ./gradlew testAndroidHostTest iosSimulatorArm64Test
      ```
    - [ ] Tag the release
      1. Write the release notes
      2. Push the tag
         ```bash
         git tag v2.4 && git push --tags
         ```

    > Before you tag, in a quote:
    > - [ ] Read the changelog once more
    > - [ ] Check the version number

    ## After the launch
    - Support
      - [x] Answer the questions that came in overnight, starting with the ones about importing notes from other editors
      - [ ] Thank the beta testers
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

@Preview(name = "Nested lists", widthDp = 393, heightDp = 760)
@Composable
private fun MarkdownPreviewNestedListsPreview() = PocketPreview { PreviewSample(SampleTrip) }

@Preview(name = "Nested checklists and code", widthDp = 393, heightDp = 1000)
@Composable
private fun MarkdownPreviewNestedChecklistsPreview() = PocketPreview { PreviewSample(SampleRelease) }

@Preview(name = "Nested lists, dark", widthDp = 393, heightDp = 760)
@Composable
private fun MarkdownPreviewNestedListsDarkPreview() = PocketPreview(darkTheme = true) { PreviewSample(SampleTrip) }

@Preview(name = "Nested checklists and code, dark", widthDp = 393, heightDp = 1000)
@Composable
private fun MarkdownPreviewNestedChecklistsDarkPreview() = PocketPreview(darkTheme = true) { PreviewSample(SampleRelease) }

@Preview(name = "Nested lists, font scale 2x", widthDp = 393, heightDp = 1600)
@Composable
private fun MarkdownPreviewNestedLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { PreviewSample(SampleTrip) }
