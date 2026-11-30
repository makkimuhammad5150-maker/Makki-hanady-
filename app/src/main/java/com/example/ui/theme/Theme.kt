package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class AtelierStyleTokens(
    val cardRadius: Dp = 18.dp,
    val pillRadius: Dp = 24.dp,
    val isDark: Boolean = true
)

val LocalAtelierStyle = staticCompositionLocalOf { AtelierStyleTokens() }

fun shapesForCornerStyle(cornerStyle: String): Shapes {
    return when (cornerStyle) {
        "SHARP" -> Shapes(
            extraSmall = RoundedCornerShape(4.dp),
            small = RoundedCornerShape(6.dp),
            medium = RoundedCornerShape(8.dp),
            large = RoundedCornerShape(10.dp),
            extraLarge = RoundedCornerShape(12.dp)
        )
        "PILL" -> Shapes(
            extraSmall = RoundedCornerShape(12.dp),
            small = RoundedCornerShape(18.dp),
            medium = RoundedCornerShape(24.dp),
            large = RoundedCornerShape(28.dp),
            extraLarge = RoundedCornerShape(32.dp)
        )
        else -> Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(22.dp),
            extraLarge = RoundedCornerShape(28.dp)
        )
    }
}

fun cardCornerDpForStyle(cornerStyle: String): Dp = when (cornerStyle) {
    "SHARP" -> 8.dp
    "PILL" -> 26.dp
    else -> 18.dp
}

@Composable
fun AuraAtelierTheme(
    themePresetId: String = LuxuryThemes.ObsidianSilk.id,
    darkModePreference: String = "DARK",
    customAccentHex: String = "",
    fontStyleId: String = LuxuryFonts.EditorialSerif.id,
    cardCornerStyle: String = "EDITORIAL_SOFT",
    content: @Composable () -> Unit
) {
    val preset = LuxuryThemes.byId(themePresetId)
    val systemDark = isSystemInDarkTheme()
    val useDark = when (darkModePreference) {
        "DARK" -> true
        "LIGHT" -> false
        "SYSTEM" -> systemDark
        else -> preset.defaultDark
    }

    val colorScheme = preset.toColorScheme(isDark = useDark, customAccentHex = customAccentHex)
    val typography = typographyForPreset(fontStyleId)
    val shapes = shapesForCornerStyle(cardCornerStyle)
    val tokens = AtelierStyleTokens(
        cardRadius = cardCornerDpForStyle(cardCornerStyle),
        isDark = useDark
    )

    CompositionLocalProvider(LocalAtelierStyle provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
