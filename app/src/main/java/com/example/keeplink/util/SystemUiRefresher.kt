package com.example.keeplink.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.google.accompanist.systemuicontroller.SystemUiController

//@Composable
fun setSystemBarsColor(
    systemUiController: SystemUiController,
    isSystemInDarkTheme: Boolean
) {
    systemUiController.setSystemBarsColor(
        color = if (isSystemInDarkTheme) Color.Black else Color.White,
        darkIcons = !isSystemInDarkTheme
    )
}
