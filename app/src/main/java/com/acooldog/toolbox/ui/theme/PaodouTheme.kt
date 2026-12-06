package com.acooldog.toolbox.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

private val SaberCyan = Color(0xFF5CE1E6)
private val SaberGoldDark = Color(0xFFE8C872)
private val SaberGoldLight = Color(0xFF8A6100)

private val PaodouDarkColors = darkColorScheme(
    primary = SaberCyan,
    onPrimary = Color(0xFF071018),
    primaryVariant = Color(0xFF3FB6BC),
    onPrimaryVariant = Color(0xFFBFEFF1),
    primaryContainer = Color(0xFF1E4A50),
    onPrimaryContainer = SaberCyan,
    disabledPrimary = Color(0xFF1E3A44),
    disabledOnPrimary = Color(0xFF5A7A84),
    disabledPrimaryButton = Color(0xFF1E3A44),
    disabledOnPrimaryButton = Color(0xFF5A7A84),
    secondary = Color(0xFF293747),
    onSecondary = Color(0xFFE8F4FF),
    secondaryVariant = Color(0xFF1E2A3C),
    onSecondaryVariant = Color(0xFFA4B5C5),
    secondaryContainer = Color(0xFF1E2A3C),
    onSecondaryContainer = Color(0xFFA4B5C5),
    secondaryContainerVariant = Color(0xFF293747),
    onSecondaryContainerVariant = Color(0xFFE8F4FF),
    tertiaryContainer = Color(0xFF123039),
    onTertiaryContainer = SaberCyan,
    tertiaryContainerVariant = Color(0xFF1E2A3C),
    background = Color(0xFF070B14),
    onBackground = Color(0xFFE8F4FF),
    onBackgroundVariant = Color(0xFFA4B5C5),
    surface = Color(0xFF0A101C),
    onSurface = Color(0xFFE8F4FF),
    surfaceVariant = Color(0xFF121A28),
    onSurfaceSecondary = Color(0xCCE8F4FF),
    onSurfaceVariantSummary = Color(0xB3A4B5C5),
    onSurfaceVariantActions = Color(0x66E8F4FF),
    disabledOnSurface = Color(0xFF5A6B7C),
    surfaceContainer = Color(0xFF121A28),
    onSurfaceContainer = Color(0xFFE8F4FF),
    onSurfaceContainerVariant = Color(0xFFA4B5C5),
    surfaceContainerHigh = Color(0xFF1A2436),
    onSurfaceContainerHigh = Color(0xFFA4B5C5),
    surfaceContainerHighest = Color(0xFF22304A),
    onSurfaceContainerHighest = Color(0xFFE8F4FF),
    outline = Color(0xFF293747),
    dividerLine = Color(0xFF1C2839),
)

private val PaodouLightColors = lightColorScheme(
    primary = Color(0xFF00838F),
    onPrimary = Color.White,
    primaryVariant = Color(0xFF006C75),
    onPrimaryVariant = Color(0xFFD6F5F7),
    primaryContainer = Color(0xFFC9F2F4),
    onPrimaryContainer = Color(0xFF00565E),
    secondaryContainer = Color(0xFFF0F0F0),
    onSecondaryContainer = Color(0xFF5A6B7C),
    tertiaryContainer = Color(0xFFE0F5F6),
    onTertiaryContainer = Color(0xFF00838F),
    background = Color.White,
    onBackground = Color(0xFF10202B),
    onBackgroundVariant = Color(0xFF5A6B7C),
    surface = Color(0xFFF7F7F7),
    onSurface = Color(0xFF10202B),
    surfaceVariant = Color.White,
    surfaceContainer = Color.White,
    onSurfaceContainer = Color(0xFF10202B),
    onSurfaceContainerVariant = Color(0xFF5A6B7C),
    surfaceContainerHigh = Color(0xFFF0F0F0),
    surfaceContainerHighest = Color(0xFFE8E8E8),
    outline = Color(0xFFD9D9D9),
    dividerLine = Color(0xFFE0E0E0),
)

@Composable
fun PaodouTheme(content: @Composable () -> Unit) {
    val controller = remember {
        ThemeController(
            colorSchemeMode = ColorSchemeMode.System,
            lightColors = PaodouLightColors,
            darkColors = PaodouDarkColors,
        )
    }
    MiuixTheme(controller = controller, content = content)
}

@Composable
fun saberGold(): Color = if (isSystemInDarkTheme()) SaberGoldDark else SaberGoldLight