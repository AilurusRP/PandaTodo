package io.github.ailurusrp.panda_todo.common.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val LightColorScheme = lightColorScheme(
    primary = Color.Black,
    primaryContainer = Color.Gray,
    secondary = Color(0x66888888),
    secondaryContainer = Color(0x44888888),
    background = Color.White,
    surface = Color.White,
    onPrimary = Color.White,
    onPrimaryContainer = Color.White,
    onSecondary = Color.White,
    onSecondaryContainer = Color.Black,
    onBackground = Color.Black,
    onSurface = Color.Black,
    outline = Color.Black,
    outlineVariant = Color(0x44888888)
)

val DarkColorScheme = darkColorScheme(
    primary = Color.Black,
    primaryContainer = Color.Gray,
    secondary = Color(0x66888888),
    secondaryContainer = Color(0x44888888),
    background = Color.Black,
    surface = Color.Black,
    onPrimary = Color.White,
    onPrimaryContainer = Color.White,
    onSecondary = Color.White,
    onSecondaryContainer = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    outline = Color.Black,
    outlineVariant = Color(0x44888888)
)