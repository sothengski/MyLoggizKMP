package com.sothengski.myloggiz.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.uikit.LocalUIViewController
import platform.UIKit.UIUserInterfaceStyle

/**
 * Overrides the hosting view controller's interface style, which iOS uses for
 * the status bar, the keyboard and presented sheets. Unspecified follows the device.
 */
@Composable
actual fun SystemUiTheme(darkTheme: Boolean, followsSystem: Boolean) {
    val controller = LocalUIViewController.current
    SideEffect {
        controller.overrideUserInterfaceStyle = when {
            followsSystem -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
            darkTheme -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
            else -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
        }
        controller.setNeedsStatusBarAppearanceUpdate()
    }
}
