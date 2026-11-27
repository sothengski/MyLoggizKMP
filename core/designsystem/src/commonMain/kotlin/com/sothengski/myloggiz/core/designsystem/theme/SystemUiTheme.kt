package com.sothengski.myloggiz.core.designsystem.theme

import androidx.compose.runtime.Composable

/**
 * Makes the system UI around the app match its theme when the user picked one
 * that differs from the device's: the status and navigation bar icons on
 * Android; the status bar, keyboard and system sheets (such as the file
 * pickers) on iOS. [followsSystem] hands control back to the device setting.
 * Call it once, at the app root.
 */
@Composable
expect fun SystemUiTheme(darkTheme: Boolean, followsSystem: Boolean)
