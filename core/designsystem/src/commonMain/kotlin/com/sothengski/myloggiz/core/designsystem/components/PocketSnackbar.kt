package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.MyLoggizTheme
import com.sothengski.myloggiz.core.designsystem.theme.PocketElevation
import com.sothengski.myloggiz.core.designsystem.theme.LargeFontScale
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketShapes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSizes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing
import com.sothengski.myloggiz.core.designsystem.theme.pocketShadow
import kotlinx.coroutines.withTimeoutOrNull

/**
 * A short confirmation or error at the bottom of the screen:
 * `c-inverseSurface`, `bodyMedium` text, `r-md`, `e-3`, 20dp icon (a check in
 * `c-inversePrimary`, or an alert in `c-inverseError` when [isError]).
 * No action button. Errors say what failed and why, without apologising.
 */
@Composable
fun PocketSnackbar(
    message: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pocketShadow(PocketElevation.Level3, MyLoggizTheme.colors, PocketShapes.md)
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = PocketShapes.md,
        color = scheme.inverseSurface,
        contentColor = scheme.inverseOnSurface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = PocketSpacing.s4, vertical = SnackbarVerticalPadding),
            horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s3),
            verticalAlignment = Alignment.Top,
        ) {
            PocketIcon(
                imageVector = if (isError) PocketIcons.Alert else PocketIcons.CheckCircle,
                contentDescription = null,
                modifier = Modifier.offset(y = (-1).dp),
                size = PocketSizes.iconControl,
                tint = if (isError) MyLoggizTheme.colors.inverseError else scheme.inversePrimary,
            )
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

private val SnackbarVerticalPadding = 14.dp

/**
 * What to show in a [PocketSnackbarHost]. Pocket messages show for 3.5 s;
 * the caller times that, so the duration here defaults to indefinite.
 */
class PocketSnackbarVisuals(
    override val message: String,
    val isError: Boolean = false,
    override val duration: SnackbarDuration = SnackbarDuration.Indefinite,
) : SnackbarVisuals {
    override val actionLabel: String? = null
    override val withDismissAction: Boolean = false
}

/** How long a Pocket message stays on screen (Snackbar README). */
const val PocketMessageMillis: Long = 3_500

/**
 * Shows [message] for [PocketMessageMillis], then dismisses it. A message
 * already on screen is replaced at once, as in the prototype. Suspends until
 * the message is gone; launch it from the screen's coroutine scope.
 */
suspend fun SnackbarHostState.showPocketMessage(message: String, isError: Boolean = false) {
    currentSnackbarData?.dismiss()
    withTimeoutOrNull(PocketMessageMillis) {
        showSnackbar(PocketSnackbarVisuals(message = message, isError = isError))
    }
}

/**
 * [SnackbarHost] that renders every message as a [PocketSnackbar]. Show
 * messages with [PocketSnackbarVisuals] to mark errors. The screen places the
 * host `s-4` from the edges (88dp up on the notes list, above New note).
 */
@Composable
fun PocketSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        PocketSnackbar(
            message = data.visuals.message,
            isError = (data.visuals as? PocketSnackbarVisuals)?.isError == true,
        )
    }
}

@Composable
private fun SnackbarStates() {
    Column(verticalArrangement = Arrangement.spacedBy(PocketSpacing.s3)) {
        PocketSnackbar(message = "Imported “Ideas”", isError = false)
        PocketSnackbar(message = "Note deleted", isError = false)
        PocketSnackbar(message = "Couldn’t import “Recipes.md”. The file isn’t readable text.", isError = true)
        PocketSnackbar(message = "Exported “Weekend checklist.md”", isError = false)
    }
}

@Preview(name = "Success, info, error, export", widthDp = 360)
@Composable
private fun PocketSnackbarPreview() = PocketPreview { SnackbarStates() }

@Preview(name = "Dark", widthDp = 360)
@Composable
private fun PocketSnackbarDarkPreview() = PocketPreview(darkTheme = true) { SnackbarStates() }

@Preview(name = "Font scale 2x", widthDp = 360)
@Composable
private fun PocketSnackbarLargeFontPreview() = PocketPreview(fontScale = LargeFontScale) { SnackbarStates() }
