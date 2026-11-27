package com.example.sherlock.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val DarkColors = darkColorScheme(
    primary = Yellow,
    onPrimary = DarkBlue,
    secondary = Teal,
    onSecondary = White,
    background = DarkBlue,
    onBackground = White,
    surface = DarkBlue,
    onSurface = White
)

@Composable
fun SherlockTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = DarkBlue.toArgb()
            window.navigationBarColor = DarkBlue.toArgb()
        }
    }
    MaterialTheme(
        colorScheme = DarkColors,
        typography = Typography,
        content = content
    )
}