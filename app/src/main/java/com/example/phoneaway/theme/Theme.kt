package com.example.phoneaway.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = OceanBlue,
    onPrimary = TextOnPrimary,
    primaryContainer = MistBlue,
    onPrimaryContainer = OceanBlueDark,
    secondary = FreshMint,
    onSecondary = Ink,
    secondaryContainer = FreshMintSoft,
    onSecondaryContainer = Ink,
    tertiary = HappyYellow,
    onTertiary = Ink,
    tertiaryContainer = HappyYellowSoft,
    onTertiaryContainer = Ink,
    background = SkyBackground,
    onBackground = TextPrimary,
    surface = CloudWhite,
    onSurface = TextPrimary,
    surfaceVariant = SoftBlue,
    onSurfaceVariant = TextSecondary,
    outline = BorderSoft,
    error = RubyRed,
    onError = TextOnPrimary,
)

@Composable
fun PhoneAwayTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
