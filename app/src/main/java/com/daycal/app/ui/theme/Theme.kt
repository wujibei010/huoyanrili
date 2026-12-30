package com.daycal.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = IndigoOnPrimary,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = IndigoOnContainer,
    secondary = VioletAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFE4FF),
    onSecondaryContainer = Color(0xFF3C2169),
    tertiary = CoralAccent,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE7DC),
    onTertiaryContainer = Color(0xFF6B2B10),
    background = Color(0xFFF7F8FC),
    onBackground = Color(0xFF1B1C26),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1C26),
    surfaceVariant = Color(0xFFEEF0F8),
    onSurfaceVariant = Color(0xFF5C5F73),
    outline = Color(0xFFC8CBDA),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkContainer,
    onPrimaryContainer = DarkOnContainer,
    secondary = Color(0xFFCBB2FF),
    onSecondary = Color(0xFF3C2169),
    secondaryContainer = Color(0xFF4A3674),
    onSecondaryContainer = Color(0xFFEFE4FF),
    tertiary = Color(0xFFFFB393),
    onTertiary = Color(0xFF6B2B10),
    tertiaryContainer = Color(0xFF7A3A1E),
    onTertiaryContainer = Color(0xFFFFE7DC),
    background = Color(0xFF12131A),
    onBackground = Color(0xFFE9EAF2),
    surface = Color(0xFF1E2030),
    onSurface = Color(0xFFE9EAF2),
    surfaceVariant = Color(0xFF2C2E42),
    onSurfaceVariant = Color(0xFFB4B8CC),
    outline = Color(0xFF5A5D72),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

@Composable
fun DayCalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
