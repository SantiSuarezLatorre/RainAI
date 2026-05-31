package com.rainai.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = Green40,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = Green80,
    onPrimaryContainer = Green40,
    secondary = GreenGrey40,
    secondaryContainer = GreenGrey80,
)

private val DarkColors = darkColorScheme(
    primary = Green80,
    onPrimary = Green40,
    primaryContainer = Green60,
    onPrimaryContainer = androidx.compose.ui.graphics.Color.White,
    secondary = GreenGrey80,
    secondaryContainer = GreenGrey40,
)

@Composable
fun RainAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}