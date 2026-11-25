package com.sothengski.myloggiz.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sothengski.myloggiz.core.designsystem.icons.PocketIcons
import com.sothengski.myloggiz.core.designsystem.theme.PocketPreview
import com.sothengski.myloggiz.core.designsystem.theme.PocketSizes
import com.sothengski.myloggiz.core.designsystem.theme.PocketSpacing

/**
 * A Pocket line icon at one of the design's sizes (24 default, 20 in controls,
 * 16 in chips, 40 in empty states). Pick the matching set from [PocketIcons]
 * (`PocketIcons.Small` for 16dp, `PocketIcons.Large` for 40dp).
 */
@Composable
fun PocketIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = PocketSizes.icon,
    tint: Color = LocalContentColor.current,
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint,
    )
}

@Composable
private fun IconSetSample() {
    val icons: List<Pair<String, ImageVector>> = with(PocketIcons) {
        listOf(
            "search" to Search, "import" to Import, "pencil" to Pencil, "eye" to Eye,
            "pin" to Pin, "unpin" to Unpin, "more" to More, "back_ios" to BackIos,
            "back_android" to BackAndroid, "close" to Close, "export" to Export, "trash" to Trash,
            "check" to Check, "check_circle" to CheckCircle, "alert" to Alert, "note" to Note,
            "search_off" to SearchOff, "h" to Heading, "b" to Bold, "i" to Italic,
            "ul" to BulletedList, "task" to Checklist, "quote" to Quote, "code" to Code, "link" to Link,
        )
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s3),
        verticalArrangement = Arrangement.spacedBy(PocketSpacing.s3),
    ) {
        icons.forEach { (name, icon) ->
            Column(
                modifier = Modifier.width(64.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PocketIcon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                Text(name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun IconSizesSample() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PocketSpacing.s4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val tint = MaterialTheme.colorScheme.onSurface
        PocketIcon(PocketIcons.Small.Pin, null, size = PocketSizes.iconSmall, tint = tint)
        PocketIcon(PocketIcons.Pin, null, size = PocketSizes.iconControl, tint = tint)
        PocketIcon(PocketIcons.Pin, null, tint = tint)
        PocketIcon(PocketIcons.Large.Pin, null, size = PocketSizes.iconLarge, tint = tint)
    }
}

@Preview(name = "Icon set, light", widthDp = 400)
@Composable
private fun IconSetLightPreview() = PocketPreview { IconSetSample() }

@Preview(name = "Icon set, dark", widthDp = 400)
@Composable
private fun IconSetDarkPreview() = PocketPreview(darkTheme = true) { IconSetSample() }

@Preview(name = "Sizes 16 / 20 / 24 / 40")
@Composable
private fun IconSizesPreview() = PocketPreview { IconSizesSample() }

@Preview(name = "Sizes, dark")
@Composable
private fun IconSizesDarkPreview() = PocketPreview(darkTheme = true) { IconSizesSample() }
