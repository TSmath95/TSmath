package com.tsmath.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// One UI 8.0 — 포커스 블록, 뷰잉/인터랙션 영역, 소프트 톤
private val OneUI_Light_Primary = Color(0xFF0D47A1)
private val OneUI_Light_OnPrimary = Color.White
private val OneUI_Light_Secondary = Color(0xFF5C6BC0)
private val OneUI_Light_Background = Color(0xFFF5F6F8)
private val OneUI_Light_Surface = Color.White
private val OneUI_Light_OnSurface = Color(0xFF1A1A1A)
private val OneUI_Light_Outline = Color(0xFFE0E0E0)

private val OneUI_Dark_Primary = Color(0xFF90CAF9)
private val OneUI_Dark_OnPrimary = Color(0xFF0D47A1)
private val OneUI_Dark_Secondary = Color(0xFFB39DDB)
private val OneUI_Dark_Background = Color(0xFF121212)
private val OneUI_Dark_Surface = Color(0xFF1E1E1E)
private val OneUI_Dark_OnSurface = Color(0xFFE8E8E8)
private val OneUI_Dark_Outline = Color(0xFF3D3D3D)

private val LightColorScheme = lightColorScheme(
    primary = OneUI_Light_Primary,
    onPrimary = OneUI_Light_OnPrimary,
    primaryContainer = Color(0xFFE3F2FD),
    secondary = OneUI_Light_Secondary,
    background = OneUI_Light_Background,
    surface = OneUI_Light_Surface,
    onSurface = OneUI_Light_OnSurface,
    onSurfaceVariant = Color(0xFF5C5C5C),
    outline = OneUI_Light_Outline
)

private val DarkColorScheme = darkColorScheme(
    primary = OneUI_Dark_Primary,
    onPrimary = OneUI_Dark_OnPrimary,
    primaryContainer = Color(0xFF1E3A5F),
    secondary = OneUI_Dark_Secondary,
    background = OneUI_Dark_Background,
    surface = OneUI_Dark_Surface,
    onSurface = OneUI_Dark_OnSurface,
    onSurfaceVariant = Color(0xFFB0B0B0),
    outline = OneUI_Dark_Outline
)

@Composable
fun TSmathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
            }
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = OneUITypography,
        shapes = OneUIShapes,
        content = content
    )
}
