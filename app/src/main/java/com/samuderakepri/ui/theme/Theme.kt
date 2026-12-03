package com.samuderakepri.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SamuderaColors.BrandNavy,
    onPrimary = Color.White,
    primaryContainer = SamuderaColors.LightNavPill,
    onPrimaryContainer = SamuderaColors.BrandNavy,
    secondary = SamuderaColors.BrandTeal,
    onSecondary = Color.White,
    secondaryContainer = SamuderaColors.LightBlueChipBg,
    onSecondaryContainer = SamuderaColors.BrandNavy,
    error = SamuderaColors.InvestigativeRed,
    onError = Color.White,
    errorContainer = SamuderaColors.LightRedChipBg,
    onErrorContainer = SamuderaColors.InvestigativeRed,
    background = SamuderaColors.LightBackground,
    onBackground = SamuderaColors.LightTextPrimary,
    surface = SamuderaColors.LightSurface,
    onSurface = SamuderaColors.LightTextPrimary,
    surfaceVariant = SamuderaColors.LightSurfaceVariant,
    onSurfaceVariant = SamuderaColors.LightTextSecondary,
    outline = SamuderaColors.LightBorder,
)

private val DarkColorScheme = darkColorScheme(
    primary = SamuderaColors.BrandTealBright,
    onPrimary = Color(0xFF041423),
    primaryContainer = SamuderaColors.BrandNavy,
    onPrimaryContainer = SamuderaColors.BrandTealBright,
    secondary = SamuderaColors.BrandTealBright,
    onSecondary = Color(0xFF041423),
    secondaryContainer = SamuderaColors.DarkSurfaceElevated,
    onSecondaryContainer = SamuderaColors.BrandTealBright,
    error = SamuderaColors.InvestigativeRedAlt,
    onError = Color.White,
    errorContainer = SamuderaColors.CoralBg,
    onErrorContainer = SamuderaColors.CoralText,
    background = SamuderaColors.DarkBackground,
    onBackground = SamuderaColors.DarkTextPrimary,
    surface = SamuderaColors.DarkSurface,
    onSurface = SamuderaColors.DarkTextPrimary,
    surfaceVariant = SamuderaColors.DarkSurfaceElevated,
    onSurfaceVariant = SamuderaColors.DarkTextSecondary,
    outline = SamuderaColors.DarkBorder,
)

private val SamuderaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Immutable
data class SamuderaExtendedPalette(
    val isDark: Boolean,
    val brandAccent: Color,
    val cardBorder: Color,
    val chipBg: Color,
    val chipText: Color,
    val investigativeChipBg: Color,
    val investigativeChipText: Color,
    val bottomBarBg: Color,
)

val LocalSamuderaPalette = staticCompositionLocalOf {
    SamuderaExtendedPalette(
        isDark = false,
        brandAccent = SamuderaColors.BrandNavy,
        cardBorder = SamuderaColors.LightBorder,
        chipBg = SamuderaColors.LightBlueChipBg,
        chipText = SamuderaColors.BrandNavy,
        investigativeChipBg = SamuderaColors.LightRedChipBg,
        investigativeChipText = SamuderaColors.InvestigativeRed,
        bottomBarBg = SamuderaColors.LightSurfaceVariant,
    )
}

@Composable
fun SamuderaKepriTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extended = if (darkTheme) {
        SamuderaExtendedPalette(
            isDark = true,
            brandAccent = SamuderaColors.BrandTealBright,
            cardBorder = SamuderaColors.DarkBorder,
            chipBg = SamuderaColors.DarkSurfaceElevated,
            chipText = SamuderaColors.BrandTealBright,
            investigativeChipBg = SamuderaColors.CoralBg,
            investigativeChipText = SamuderaColors.CoralText,
            bottomBarBg = SamuderaColors.DarkSurface,
        )
    } else {
        SamuderaExtendedPalette(
            isDark = false,
            brandAccent = SamuderaColors.BrandNavy,
            cardBorder = SamuderaColors.LightBorder,
            chipBg = SamuderaColors.LightBlueChipBg,
            chipText = SamuderaColors.BrandNavy,
            investigativeChipBg = SamuderaColors.LightRedChipBg,
            investigativeChipText = SamuderaColors.InvestigativeRed,
            bottomBarBg = SamuderaColors.LightSurfaceVariant,
        )
    }

    CompositionLocalProvider(LocalSamuderaPalette provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SamuderaTypography,
            shapes = SamuderaShapes,
            content = content,
        )
    }
}
