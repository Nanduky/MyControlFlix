package com.nanduky.mycontrolflix.ui.theme

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

@Suppress("DEPRECATION")
@Composable
fun SetStatusBarColor(color: Color, darkIcons: Boolean) {
    val activity = LocalActivity.current

    SideEffect {
        if (activity != null) {
            val window = activity.window
            WindowCompat.setDecorFitsSystemWindows(window, false) // optional
            window.statusBarColor = color.toArgb()

            WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars =
                darkIcons
        }
    }
}

