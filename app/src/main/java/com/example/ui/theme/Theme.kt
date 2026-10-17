package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SubtleDarkColorScheme = darkColorScheme(
    primary = AmberAccent,
    onPrimary = Slate950,
    primaryContainer = AmberAccentContainer,
    onPrimaryContainer = AmberAccentText,
    secondary = CyanAccent,
    onSecondary = Slate950,
    secondaryContainer = CyanAccentContainer,
    onSecondaryContainer = CyanAccentText,
    tertiary = SageAccent,
    onTertiary = Slate950,
    tertiaryContainer = SageAccentContainer,
    onTertiaryContainer = SageAccentText,
    background = Slate950,
    onBackground = Slate100,
    surface = Slate900,
    onSurface = Slate100,
    surfaceVariant = Slate850,
    onSurfaceVariant = Slate400,
    outline = DarkBorder,
    outlineVariant = Slate800,
    error = TerracottaAccent,
    errorContainer = TerracottaAccentContainer
)

private val SubtleLightColorScheme = lightColorScheme(
    primary = AmberAccentDark,
    onPrimary = Slate50,
    primaryContainer = LightKeyActionBg,
    onPrimaryContainer = AmberAccentDark,
    secondary = CyanAccent,
    onSecondary = Slate50,
    secondaryContainer = Slate50,
    onSecondaryContainer = Slate850,
    tertiary = SageAccent,
    onTertiary = Slate50,
    tertiaryContainer = Slate50,
    onTertiaryContainer = SageAccent,
    background = Slate50,
    onBackground = Slate900,
    surface = LightKeyNumBg,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = LightBorder,
    outlineVariant = Slate200,
    error = TerracottaAccent,
    errorContainer = Slate50
)

@Composable
fun OmniCalcTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SubtleDarkColorScheme else SubtleLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
