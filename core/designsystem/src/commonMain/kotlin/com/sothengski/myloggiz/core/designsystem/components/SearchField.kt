package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.generated.resources.Res
import com.sothengski.myloggiz.core.designsystem.generated.resources.clear_search
import com.sothengski.myloggiz.core.designsystem.generated.resources.search_notes
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSizes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import org.jetbrains.compose.resources.stringResource

/**
 * The pill search input: 52dp, `c-surface`, 20dp search icon, `bodyLarge` text,
 * "Search notes" placeholder and a Clear button only while there is a query.
 * Focused: a 2dp inset `c-primary` ring. Search runs on every keystroke, so
 * there is no submit; the keyboard action is Search.
 *
 * The search screen focuses it on open: pass a [focusRequester] and request it.
 * Clearing calls [onQueryChange] with "" and keeps focus in the field.
 */
@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val placeholder = stringResource(Res.string.search_notes)
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface)
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .semantics { contentDescription = placeholder },
        textStyle = textStyle,
        singleLine = true,
        cursorBrush = SolidColor(scheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            SearchPillLayout(
                modifier = Modifier
                    .background(scheme.surfaceContainerLowest, PocketShapes.full)
                    .then(
                        if (isFocused) Modifier.border(FocusedRingWidth, scheme.primary, PocketShapes.full) else Modifier,
                    ),
                text = {
                    if (query.isEmpty()) SearchPlaceholder()
                    innerTextField()
                },
                trailing = if (query.isEmpty()) {
                    null
                } else {
                    {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier
                                .padding(PocketSpacing.s1)
                                .size(PocketSizes.smallControl),
                            shape = PocketShapes.full,
                            colors = IconButtonDefaults.iconButtonColors(contentColor = scheme.onSurfaceVariant),
                        ) {
                            PocketIcon(
                                PocketIcons.Close,
                                contentDescription = stringResource(Res.string.clear_search),
                                size = PocketSizes.iconControl,
                            )
                        }
                    }
                },
            )
        },
    )
}

/**
 * The search pill's inside, shared by [SearchField] and [SearchFieldEntry] so
 * the two line up exactly while one morphs into the other: 52dp tall, 18dp
 * start, the 20dp search icon, then [text] filling the rest and an optional
 * [trailing] control. [modifier] draws the pill itself.
 */
@Composable
internal fun SearchPillLayout(
    modifier: Modifier,
    text: @Composable BoxScope.() -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(PocketSizes.searchFieldHeight)
            .padding(start = FieldStartPadding, end = PocketSpacing.s1),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s3),
    ) {
        PocketIcon(
            PocketIcons.Search,
            contentDescription = null,
            size = PocketSizes.iconControl,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(modifier = Modifier.weight(1f), content = text)
        trailing?.invoke()
    }
}

/** "Search notes" in `bodyLarge`, `c-onSurfaceVariant`. */
@Composable
internal fun SearchPlaceholder() {
    Text(
        text = stringResource(Res.string.search_notes),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
    )
}

private val FieldStartPadding = 18.dp
private val FocusedRingWidth = 2.dp

@Composable
private fun SearchFieldStates() {
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s3)) {
        SearchField(query = "", onQueryChange = {})
        SearchField(query = "plan", onQueryChange = {})
        SearchField(query = "a very long search query that keeps going past the edge", onQueryChange = {})
    }
}

@Preview(name = "Empty, filled, long", widthDp = 360)
@Composable
private fun SearchFieldPreview() = PocketPreview { SearchFieldStates() }

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun SearchFieldDarkPreview() = PocketPreview(darkTheme = true) { SearchFieldStates() }

@Preview(name = "Font scale 2x", widthDp = 360)
@Composable
private fun SearchFieldLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { SearchFieldStates() }
