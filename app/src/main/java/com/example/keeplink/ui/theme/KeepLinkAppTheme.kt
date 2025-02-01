package com.example.keeplink.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColors(
    primary = Purple80,
    secondary = PurpleGrey80,
)

private val LightColorScheme = lightColors(
    primary = Purple40,
    secondary = PurpleGrey40,
)

@Composable
fun KeepLinkAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        darkColors(
            primary = DarkColorScheme.primary,
            secondary = DarkColorScheme.secondary,
        )
    } else {
        lightColors(
            primary = LightColorScheme.primary,
            secondary = LightColorScheme.secondary,
        )
    }

    MaterialTheme(
        colors = colors,
        typography = Typography,
        content = content
    )
}
