package com.example.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = StarsNavyPrimaryDark,
    secondary = StarsSkySecondaryDark,
    tertiary = StarsOrangeTertiaryDark,
    background = StarsBackgroundDark,
    surface = StarsSurfaceDark,
    onPrimary = Color(0xFF0F172A),
    onSecondary = Color(0xFF0F172A),
    onTertiary = Color(0xFF0F172A),
    primaryContainer = StarsPrimaryContainerDark,
    onPrimaryContainer = StarsOnPrimaryContainerDark,
    secondaryContainer = StarsSecondaryContainerDark,
    onSecondaryContainer = StarsOnSecondaryContainerDark,
    onSurfaceVariant = StarsOnSurfaceVariantDark,
    outline = StarsOutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = StarsNavyPrimary,
    secondary = StarsSkySecondary,
    tertiary = StarsOrangeTertiary,
    background = StarsBackground,
    surface = StarsSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    primaryContainer = StarsPrimaryContainer,
    onPrimaryContainer = StarsOnPrimaryContainer,
    secondaryContainer = StarsSecondaryContainer,
    onSecondaryContainer = StarsOnSecondaryContainer,
    onSurfaceVariant = StarsOnSurfaceVariant,
    outline = StarsOutline
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set dynamicColor to false by default to ensure Star College brand colors are strictly preserved
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
