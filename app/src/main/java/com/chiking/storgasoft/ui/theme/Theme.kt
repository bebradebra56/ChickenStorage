package com.chiking.storgasoft.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryGold,
    onPrimary = White,
    primaryContainer = Color(0xFFFFF4CC),
    onPrimaryContainer = Color(0xFF3D2E00),
    
    secondary = SecondaryOrange,
    onSecondary = White,
    secondaryContainer = Color(0xFFFFE0CC),
    onSecondaryContainer = Color(0xFF3D1E00),
    
    tertiary = SuccessGreen,
    onTertiary = White,
    tertiaryContainer = Color(0xFFD7F5D9),
    onTertiaryContainer = Color(0xFF00210A),
    
    error = ErrorRed,
    onError = White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    
    background = BackgroundCream,
    onBackground = Color(0xFF1F1B16),
    
    surface = White,
    onSurface = Color(0xFF1F1B16),
    surfaceVariant = Color(0xFFF0E4D7),
    onSurfaceVariant = NeutralGray,
    
    outline = Color(0xFFD0C4B8),
    outlineVariant = Color(0xFFE8DDD2)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF3D2E00),
    primaryContainer = Color(0xFF5C4300),
    onPrimaryContainer = Color(0xFFFFDF9C),
    
    secondary = SecondaryOrange,
    onSecondary = Color(0xFF3D1E00),
    secondaryContainer = Color(0xFF5C2E00),
    onSecondaryContainer = Color(0xFFFFDCC7),
    
    tertiary = Color(0xFF81D884),
    onTertiary = Color(0xFF00390F),
    tertiaryContainer = Color(0xFF00531A),
    onTertiaryContainer = Color(0xFF9CF59F),
    
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    
    background = DarkBackground,
    onBackground = Color(0xFFEBE1D9),
    
    surface = DarkSurface,
    onSurface = Color(0xFFEBE1D9),
    surfaceVariant = Color(0xFF4F4539),
    onSurfaceVariant = Color(0xFFD0C4B8),
    
    outline = Color(0xFF9A8F83),
    outlineVariant = Color(0xFF4F4539)
)

private val FarmColorScheme = lightColorScheme(
    primary = FarmWood,
    onPrimary = White,
    primaryContainer = FarmBeige,
    onPrimaryContainer = Color(0xFF2D1F0A),
    
    secondary = FarmGreen,
    onSecondary = White,
    secondaryContainer = Color(0xFFD5E8C7),
    onSecondaryContainer = Color(0xFF1A2E00),
    
    tertiary = SuccessGreen,
    onTertiary = White,
    tertiaryContainer = Color(0xFFD7F5D9),
    onTertiaryContainer = Color(0xFF00210A),
    
    error = ErrorRed,
    onError = White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    
    background = Color(0xFFF5F0E8),
    onBackground = Color(0xFF1F1B16),
    
    surface = FarmBeige,
    onSurface = Color(0xFF1F1B16),
    surfaceVariant = Color(0xFFE8DDD2),
    onSurfaceVariant = Color(0xFF4F4539),
    
    outline = Color(0xFFA89981),
    outlineVariant = Color(0xFFD0C4B8)
)

@Composable
fun ChickenStorageTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    farmTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        farmTheme -> FarmColorScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
