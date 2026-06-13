package com.studyassistant.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val PrimaryBlue = Color(0xFF4F6AF0)
val PrimaryBlueDark = Color(0xFF3D56E0)
val SecondaryPurple = Color(0xFF9C7CF0)
val AccentTeal = Color(0xFF4ECDC4)
val BackgroundLight = Color(0xFFF7F8FC)
val BackgroundDark = Color(0xFF0F1117)
val SurfaceDark = Color(0xFF1A1D2E)
val SurfaceVariantDark = Color(0xFF242740)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2A3A8A),
    onPrimaryContainer = Color(0xFFD0D8FF),
    secondary = SecondaryPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4A3A8A),
    onSecondaryContainer = Color(0xFFE8DFFF),
    background = BackgroundDark,
    onBackground = Color(0xFFE8EAF6),
    surface = SurfaceDark,
    onSurface = Color(0xFFE8EAF6),
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Color(0xFFB0B7D4),
    error = Color(0xFFCF6679),
    tertiary = AccentTeal
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF001185),
    secondary = SecondaryPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE0FF),
    onSecondaryContainer = Color(0xFF2B0076),
    background = BackgroundLight,
    onBackground = Color(0xFF1A1C2E),
    surface = Color.White,
    onSurface = Color(0xFF1A1C2E),
    surfaceVariant = Color(0xFFE6E8F8),
    onSurfaceVariant = Color(0xFF44476A),
    error = Color(0xFFB3261E),
    tertiary = AccentTeal
)

@Composable
fun StudyAssistantTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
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
