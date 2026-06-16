package com.example.coffeebliss.ui.theme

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

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Cream,
    primaryContainer = MossGreen,
    onPrimaryContainer = Cream,
    secondary = MossGreen,
    onSecondary = Cream,
    tertiary = EarthBrown,
    onTertiary = Cream,
    background = Cream,
    onBackground = Charcoal,
    surface = CreamSurface,
    onSurface = Charcoal,
    surfaceVariant = Cream,
    onSurfaceVariant = EarthBrown,
    error = ErrorRed,
    onError = Cream,
    outline = MossGreen
)

private val DarkColors = darkColorScheme(
    primary = MossGreen,
    onPrimary = Charcoal,
    secondary = MossGreen,
    onSecondary = Charcoal,
    tertiary = EarthBrown,
    onTertiary = Charcoal,
    background = DarkBackground,
    onBackground = OnDark,
    surface = DarkSurface,
    onSurface = OnDark,
    onSurfaceVariant = OnDark,
    error = ErrorRed,
    onError = Cream,
    outline = MossGreen
)

@Composable
fun TeaTrailTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colors,
        typography = CoffeeTypography,
        shapes = CoffeeShapes,
        content = content
    )
}
