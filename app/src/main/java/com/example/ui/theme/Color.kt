package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

data class LuxuryThemePreset(
    val id: String,
    val displayName: String,
    val vibeSubtitle: String,
    val defaultDark: Boolean,
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightSecondary: Color,
    val lightTertiary: Color,
    val lightBackground: Color,
    val lightSurface: Color,
    val lightSurfaceVariant: Color,
    val lightOnSurface: Color,
    val lightOnSurfaceVariant: Color,
    val lightOutline: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkSecondary: Color,
    val darkTertiary: Color,
    val darkBackground: Color,
    val darkSurface: Color,
    val darkSurfaceVariant: Color,
    val darkOnSurface: Color,
    val darkOnSurfaceVariant: Color,
    val darkOutline: Color
)

object LuxuryThemes {
    val ObsidianSilk = LuxuryThemePreset(
        id = "OBSIDIAN_SILK",
        displayName = "Obsidian Silk",
        vibeSubtitle = "Champagne gold & velvet noir",
        defaultDark = true,
        lightPrimary = Color(0xFF9C722D),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFF6E6C9),
        lightSecondary = Color(0xFFB75077),
        lightTertiary = Color(0xFF6B5B7B),
        lightBackground = Color(0xFFFAF7F2),
        lightSurface = Color(0xFFFFFDF9),
        lightSurfaceVariant = Color(0xFFF0EAE0),
        lightOnSurface = Color(0xFF19161D),
        lightOnSurfaceVariant = Color(0xFF635C68),
        lightOutline = Color(0xFFDAD0C1),
        darkPrimary = Color(0xFFE6C280),
        darkOnPrimary = Color(0xFF1B1407),
        darkPrimaryContainer = Color(0xFF3A2D17),
        darkSecondary = Color(0xFFFF5C93),
        darkTertiary = Color(0xFFCBB7E8),
        darkBackground = Color(0xFF0D0C10),
        darkSurface = Color(0xFF16141C),
        darkSurfaceVariant = Color(0xFF231F2B),
        darkOnSurface = Color(0xFFF7F2EA),
        darkOnSurfaceVariant = Color(0xFFB5ACB9),
        darkOutline = Color(0xFF393244)
    )

    val ChampagneAtelier = LuxuryThemePreset(
        id = "CHAMPAGNE_ATELIER",
        displayName = "Champagne Atelier",
        vibeSubtitle = "Warm travertine & espresso",
        defaultDark = false,
        lightPrimary = Color(0xFFB4813A),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFF3E4CE),
        lightSecondary = Color(0xFFA85B68),
        lightTertiary = Color(0xFF5D534B),
        lightBackground = Color(0xFFFAF5EE),
        lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFEFE7DB),
        lightOnSurface = Color(0xFF1D1814),
        lightOnSurfaceVariant = Color(0xFF6A5F55),
        lightOutline = Color(0xFFD9CEBE),
        darkPrimary = Color(0xFFDFB87C),
        darkOnPrimary = Color(0xFF201608),
        darkPrimaryContainer = Color(0xFF3E301D),
        darkSecondary = Color(0xFFE394A0),
        darkTertiary = Color(0xFFC8BAAF),
        darkBackground = Color(0xFF14110E),
        darkSurface = Color(0xFF1D1814),
        darkSurfaceVariant = Color(0xFF2A231D),
        darkOnSurface = Color(0xFFF7EFE5),
        darkOnSurfaceVariant = Color(0xFFBCAE9F),
        darkOutline = Color(0xFF42382F)
    )

    val Y2KChromeRose = LuxuryThemePreset(
        id = "Y2K_CHROME_ROSE",
        displayName = "Chrome Rose",
        vibeSubtitle = "Hyper-blush & liquid silver",
        defaultDark = false,
        lightPrimary = Color(0xFFD92B76),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFFD9E7),
        lightSecondary = Color(0xFF6A5AE0),
        lightTertiary = Color(0xFF5D667A),
        lightBackground = Color(0xFFFFF7FA),
        lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFF4EBF0),
        lightOnSurface = Color(0xFF1E1522),
        lightOnSurfaceVariant = Color(0xFF6A5A70),
        lightOutline = Color(0xFFE4D3DF),
        darkPrimary = Color(0xFFFF66A8),
        darkOnPrimary = Color(0xFF280616),
        darkPrimaryContainer = Color(0xFF4B1630),
        darkSecondary = Color(0xFFA69BFF),
        darkTertiary = Color(0xFFC5CCD9),
        darkBackground = Color(0xFF120C16),
        darkSurface = Color(0xFF1B1321),
        darkSurfaceVariant = Color(0xFF291D31),
        darkOnSurface = Color(0xFFFBF2F8),
        darkOnSurfaceVariant = Color(0xFFC2B2CA),
        darkOutline = Color(0xFF41304C)
    )

    val CyberJadeNoir = LuxuryThemePreset(
        id = "CYBER_JADE_NOIR",
        displayName = "Cyber Jade",
        vibeSubtitle = "Matcha glow & emerald night",
        defaultDark = true,
        lightPrimary = Color(0xFF137A56),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFD2F5E6),
        lightSecondary = Color(0xFFB38637),
        lightTertiary = Color(0xFF3E6359),
        lightBackground = Color(0xFFF4FAF7),
        lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFE3F0EA),
        lightOnSurface = Color(0xFF0E1B16),
        lightOnSurfaceVariant = Color(0xFF4E665C),
        lightOutline = Color(0xFFC4DBD0),
        darkPrimary = Color(0xFF5AE4AE),
        darkOnPrimary = Color(0xFF062116),
        darkPrimaryContainer = Color(0xFF133B2C),
        darkSecondary = Color(0xFFE4C073),
        darkTertiary = Color(0xFF9AD5C0),
        darkBackground = Color(0xFF08100D),
        darkSurface = Color(0xFF101B17),
        darkSurfaceVariant = Color(0xFF1A2A24),
        darkOnSurface = Color(0xFFEAF7F1),
        darkOnSurfaceVariant = Color(0xFF9CB8AC),
        darkOutline = Color(0xFF2B4239)
    )

    val EspressoCashmere = LuxuryThemePreset(
        id = "ESPRESSO_CASHMERE",
        displayName = "Cashmere Suede",
        vibeSubtitle = "Terracotta, oat & roasted cocoa",
        defaultDark = false,
        lightPrimary = Color(0xFF8C4E32),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFF3DDD2),
        lightSecondary = Color(0xFFC49252),
        lightTertiary = Color(0xFF5A463B),
        lightBackground = Color(0xFFF6EFE8),
        lightSurface = Color(0xFFFFFBF7),
        lightSurfaceVariant = Color(0xFFEBE0D6),
        lightOnSurface = Color(0xFF241712),
        lightOnSurfaceVariant = Color(0xFF6B584E),
        lightOutline = Color(0xFFD8C9BC),
        darkPrimary = Color(0xFFE09F7E),
        darkOnPrimary = Color(0xFF291309),
        darkPrimaryContainer = Color(0xFF4A2A1C),
        darkSecondary = Color(0xFFE3B97B),
        darkTertiary = Color(0xFFC8B2A6),
        darkBackground = Color(0xFF17110E),
        darkSurface = Color(0xFF221915),
        darkSurfaceVariant = Color(0xFF31241E),
        darkOnSurface = Color(0xFFF6EDE6),
        darkOnSurfaceVariant = Color(0xFFBFAEA4),
        darkOutline = Color(0xFF4A3830)
    )

    val MidnightCobalt = LuxuryThemePreset(
        id = "MIDNIGHT_COBALT",
        displayName = "Midnight Cobalt",
        vibeSubtitle = "Runway electric blue & ice",
        defaultDark = true,
        lightPrimary = Color(0xFF2A52D4),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFDCE4FF),
        lightSecondary = Color(0xFFD8487E),
        lightTertiary = Color(0xFF4B5B82),
        lightBackground = Color(0xFFF5F7FF),
        lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFE6EBFA),
        lightOnSurface = Color(0xFF0E1324),
        lightOnSurfaceVariant = Color(0xFF535D7A),
        lightOutline = Color(0xFFCCD5EE),
        darkPrimary = Color(0xFF7B9EFF),
        darkOnPrimary = Color(0xFF08143B),
        darkPrimaryContainer = Color(0xFF1B2B5E),
        darkSecondary = Color(0xFFFF6CA2),
        darkTertiary = Color(0xFFB5C4F2),
        darkBackground = Color(0xFF090D19),
        darkSurface = Color(0xFF111729),
        darkSurfaceVariant = Color(0xFF1C253F),
        darkOnSurface = Color(0xFFEEF2FF),
        darkOnSurfaceVariant = Color(0xFFA2AECB),
        darkOutline = Color(0xFF2D395D)
    )

    val all: List<LuxuryThemePreset> = listOf(
        ObsidianSilk,
        ChampagneAtelier,
        Y2KChromeRose,
        CyberJadeNoir,
        EspressoCashmere,
        MidnightCobalt
    )

    val accentSwatches: List<Pair<String, String>> = listOf(
        "Preset Default" to "",
        "Champagne Gold" to "#E6C280",
        "Hyper Rose" to "#FF4D8D",
        "Electric Cobalt" to "#5C85FF",
        "Cyber Jade" to "#4ADEA8",
        "Crimson Velvet" to "#D9385A",
        "Lavender Chrome" to "#B49BFF",
        "Terracotta Silk" to "#C96E4B",
        "Pearl Ivory" to "#EADCC4"
    )

    fun byId(id: String): LuxuryThemePreset = all.firstOrNull { it.id == id } ?: ObsidianSilk
}

fun parseHexColorOrNull(hex: String): Color? {
    val clean = hex.trim().removePrefix("#")
    if (clean.length != 6 && clean.length != 8) return null
    return try {
        val parsed = clean.toLong(16)
        if (clean.length == 6) Color(0xFF000000L or parsed) else Color(parsed)
    } catch (_: Exception) {
        null
    }
}

fun LuxuryThemePreset.toColorScheme(isDark: Boolean, customAccentHex: String): ColorScheme {
    val customAccent = parseHexColorOrNull(customAccentHex)
    return if (isDark) {
        val primaryColor = customAccent ?: darkPrimary
        val onPrimaryColor = if (customAccent != null) {
            if (customAccent.luminance() > 0.45f) Color(0xFF121014) else Color(0xFFFFFFFF)
        } else {
            darkOnPrimary
        }
        darkColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            primaryContainer = customAccent?.copy(alpha = 0.22f) ?: darkPrimaryContainer,
            onPrimaryContainer = darkOnSurface,
            secondary = darkSecondary,
            onSecondary = Color(0xFF140910),
            secondaryContainer = darkSecondary.copy(alpha = 0.18f),
            onSecondaryContainer = darkOnSurface,
            tertiary = darkTertiary,
            background = darkBackground,
            onBackground = darkOnSurface,
            surface = darkSurface,
            onSurface = darkOnSurface,
            surfaceVariant = darkSurfaceVariant,
            onSurfaceVariant = darkOnSurfaceVariant,
            outline = darkOutline,
            outlineVariant = darkOutline.copy(alpha = 0.55f),
            error = Color(0xFFFF6B7A),
            onError = Color(0xFF2B070C)
        )
    } else {
        val primaryColor = customAccent ?: lightPrimary
        val onPrimaryColor = if (customAccent != null) {
            if (customAccent.luminance() > 0.55f) Color(0xFF18141C) else Color(0xFFFFFFFF)
        } else {
            lightOnPrimary
        }
        lightColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            primaryContainer = customAccent?.copy(alpha = 0.16f) ?: lightPrimaryContainer,
            onPrimaryContainer = lightOnSurface,
            secondary = lightSecondary,
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = lightSecondary.copy(alpha = 0.14f),
            onSecondaryContainer = lightOnSurface,
            tertiary = lightTertiary,
            background = lightBackground,
            onBackground = lightOnSurface,
            surface = lightSurface,
            onSurface = lightOnSurface,
            surfaceVariant = lightSurfaceVariant,
            onSurfaceVariant = lightOnSurfaceVariant,
            outline = lightOutline,
            outlineVariant = lightOutline.copy(alpha = 0.6f),
            error = Color(0xFFBA1A32),
            onError = Color(0xFFFFFFFF)
        )
    }
}
