package com.example.learnkotlin.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BlackWhiteScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    secondary = Color.Gray,
    onSecondary = Color.White
)

@Composable
fun LearnkotlinTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BlackWhiteScheme,
        typography = Typography,
        content = content
    )
}
