package com.acooldog.toolbox.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import ui.feice.mochi.theme.ColorSchemeMode
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.ThemeController

private val BrandKeyColor = Color(0xFF00838F)

@Composable
fun PaodouTheme(content: @Composable () -> Unit) {
    val controller = remember {
        ThemeController(
            colorSchemeMode = ColorSchemeMode.System,
            keyColor = BrandKeyColor,
        )
    }
    MochiTheme(controller = controller, content = content)
}