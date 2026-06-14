package com.example.phoneaway.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ── Light colour scheme ──────────────────────────────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary              = OceanBlue,
    onPrimary            = TextOnPrimary,
    primaryContainer     = MistBlue,
    onPrimaryContainer   = OceanBlueDark,
    secondary            = FreshMint,
    onSecondary          = Ink,
    secondaryContainer   = FreshMintSoft,
    onSecondaryContainer = Ink,
    tertiary             = HappyYellow,
    onTertiary           = Ink,
    tertiaryContainer    = HappyYellowSoft,
    onTertiaryContainer  = Ink,
    background           = SkyBackground,
    onBackground         = TextPrimary,
    surface              = CloudWhite,
    onSurface            = TextPrimary,
    surfaceVariant       = SoftBlue,
    onSurfaceVariant     = TextSecondary,
    outline              = BorderSoft,
    error                = RubyRed,
    onError              = TextOnPrimary,
)

// ── Dark colour scheme ───────────────────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    primary              = DarkOceanBlue,
    onPrimary            = DarkBackground,
    primaryContainer     = DarkOceanBlueDark,
    onPrimaryContainer   = DarkInk,
    secondary            = DarkMintGreen,
    onSecondary          = DarkBackground,
    secondaryContainer   = Color(0xFF1A3B37),
    onSecondaryContainer = DarkMintGreen,
    tertiary             = DarkYellow,
    onTertiary           = DarkBackground,
    tertiaryContainer    = Color(0xFF3A2E10),
    onTertiaryContainer  = DarkYellow,
    background           = DarkBackground,
    onBackground         = DarkInk,
    surface              = DarkSurface,
    onSurface            = DarkInk,
    surfaceVariant       = DarkSurfaceRaised,
    onSurfaceVariant     = DarkInkSoft,
    outline              = DarkBorder,
    error                = DarkCoral,
    onError              = DarkBackground,
)

// ── Per-component colour tokens accessible outside MaterialTheme ─────────────
// Useful for Canvas-based drawing (TimerDisplay, Oasis), which cannot use
// MaterialTheme.colorScheme through Compose's slot API.
data class AppColors(
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val border: Color,
    val primary: Color,
    val mint: Color,
    val yellow: Color,
    val ink: Color,
    val inkSoft: Color,
    val inkMuted: Color,
    val mistBlue: Color,
    val isDark: Boolean,
)

val LocalAppColors = staticCompositionLocalOf {
    AppColors(
        background    = SkyBackground,
        surface       = CloudWhite,
        surfaceRaised = SoftBlue,
        border        = BorderSoft,
        primary       = OceanBlue,
        mint          = FreshMint,
        yellow        = HappyYellow,
        ink           = Ink,
        inkSoft       = InkSoft,
        inkMuted      = InkMuted,
        mistBlue      = MistBlue,
        isDark        = false,
    )
}

@Composable
fun PhoneAwayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val appColors = if (darkTheme) {
        AppColors(
            background    = DarkBackground,
            surface       = DarkSurface,
            surfaceRaised = DarkSurfaceRaised,
            border        = DarkBorder,
            primary       = DarkOceanBlue,
            mint          = DarkMintGreen,
            yellow        = DarkYellow,
            ink           = DarkInk,
            inkSoft       = DarkInkSoft,
            inkMuted      = DarkInkMuted,
            mistBlue      = DarkMistBlue,
            isDark        = true,
        )
    } else {
        AppColors(
            background    = SkyBackground,
            surface       = CloudWhite,
            surfaceRaised = SoftBlue,
            border        = BorderSoft,
            primary       = OceanBlue,
            mint          = FreshMint,
            yellow        = HappyYellow,
            ink           = Ink,
            inkSoft       = InkSoft,
            inkMuted      = InkMuted,
            mistBlue      = MistBlue,
            isDark        = false,
        )
    }

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography  = Typography,
            content     = content,
        )
    }
}
