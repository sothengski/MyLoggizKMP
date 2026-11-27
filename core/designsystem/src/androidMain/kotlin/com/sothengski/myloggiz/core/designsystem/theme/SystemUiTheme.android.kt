package com.sothengski.myloggiz.core.designsystem.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowInsetsController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView

/** Light or dark status and navigation bar icons, so they stay visible on the app's background. */
@Composable
actual fun SystemUiTheme(darkTheme: Boolean, followsSystem: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        view.context.findActivity()?.window?.setLightSystemBars(light = !darkTheme)
    }
}

private fun Window.setLightSystemBars(light: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
            WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        insetsController?.setSystemBarsAppearance(if (light) mask else 0, mask)
    } else {
        // API 26–29: the only way before WindowInsetsController.
        @Suppress("DEPRECATION")
        val flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        @Suppress("DEPRECATION")
        decorView.systemUiVisibility = if (light) {
            decorView.systemUiVisibility or flags
        } else {
            decorView.systemUiVisibility and flags.inv()
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
