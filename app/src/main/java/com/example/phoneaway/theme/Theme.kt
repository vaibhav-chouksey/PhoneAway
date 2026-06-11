package com.example.phoneaway.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = TextOnPrimary,
    primaryContainer = ElectricVioletDark,
    onPrimaryContainer = ElectricVioletLight,
    secondary = NeonCyan,
    onSecondary = SpaceBlack,
    secondaryContainer = NeonCyanDark,
    onSecondaryContainer = NeonCyanLight,
    tertiary = WarmCoral,
    onTertiary = TextOnPrimary,
    tertiaryContainer = WarmCoralDark,
    onTertiaryContainer = WarmCoralLight,
    background = SpaceBlack,
    onBackground = TextPrimary,
    surface = CardDark,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    error = RubyRed,
    onError = TextOnPrimary,
)

// Always use dark theme for this app
@Composable
fun PhoneAwayTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
