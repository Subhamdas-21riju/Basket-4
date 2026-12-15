package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.model.AccentColor
import com.example.data.model.ThemeMode

val LocalBasketPalette = staticCompositionLocalOf { DarkBasketPalette }

object BasketThemeTokens {
    val palette: BasketGlassPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalBasketPalette.current
}

@Composable
fun BasketTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentColor: AccentColor = AccentColor.MINT,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val palette = remember(useDark, accentColor) {
        basketPaletteFor(isDark = useDark, accent = accentColor)
    }

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = palette.accentMint,
            onPrimary = palette.onAccent,
            secondary = palette.accentMintStrong,
            background = palette.bgTop,
            onBackground = palette.textPrimary,
            surface = palette.glassCard,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassSubCard,
            onSurfaceVariant = palette.textSecondary,
            error = palette.accentRed,
            onError = Color.White,
            outline = palette.glassBorder
        )
    } else {
        lightColorScheme(
            primary = palette.accentMint,
            onPrimary = palette.onAccent,
            secondary = palette.accentMintStrong,
            background = palette.bgTop,
            onBackground = palette.textPrimary,
            surface = palette.glassCard,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassSubCard,
            onSurfaceVariant = palette.textSecondary,
            error = palette.accentRed,
            onError = Color.White,
            outline = palette.glassBorder
        )
    }

    CompositionLocalProvider(LocalBasketPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BasketTypography,
            content = content
        )
    }
}
