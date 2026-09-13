package com.example.hesabyar.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81DC89),
    onPrimary = Color(0xFF00390A),
    primaryContainer = Color(0xFF1B4D21),
    onPrimaryContainer = Color(0xFFC8F7CB),
    secondary = Color(0xFF81C784),
    onSecondary = Color(0xFF00390B),
    secondaryContainer = Color(0xFF1E3822),
    onSecondaryContainer = Color(0xFFC8F7CB),
    tertiary = Color(0xFF263238),
    onTertiary = Color(0xFFCFD8DC),
    background = Color(0xFF121619),
    onBackground = Color(0xFFE2E7EC),
    surface = Color(0xFF1A2126),
    onSurface = Color(0xFFE2E7EC),
    surfaceVariant = Color(0xFF222B32),
    onSurfaceVariant = Color(0xFFA6B4B9),
    outline = Color(0xFF38464E),
    outlineVariant = Color(0xFF2B3740),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Color(0xFFDBF1FE),
    onTertiary = Color(0xFF071E27),
    background = Background,
    onBackground = OnBackground,
    surface = Color(0xFFFFFFFF),
    onSurface = OnSurface,
    surfaceVariant = Color(0xFFE6F6FF),
    onSurfaceVariant = Color(0xFF40493D),
    outline = Color(0xFFCFE6F2),
    outlineVariant = Color(0xFFDBF1FE),
    error = Error,
    onError = OnError
)

@Composable
fun HesabYarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
