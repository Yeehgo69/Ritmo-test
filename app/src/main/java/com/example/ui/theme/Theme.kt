package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val RitmoShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

data class RitmoThemeOption(
    val id: String,
    val name: String,
    val description: String,
    val costCoins: Int,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewBg: Color,
    val isLight: Boolean = false
)

val AvailableThemes = listOf(
    RitmoThemeOption("aurora", "Aurora", "Menta y coral nocturno", 0, AuroraPrimary, AuroraSecondary, AuroraBg),
    RitmoThemeOption("obsidiana", "Obsidiana", "AMOLED puro y ámbar", 40, ObsPrimary, ObsSecondary, ObsBg),
    RitmoThemeOption("bosque", "Bosque", "Musgo profundo y terracota", 60, BosquePrimary, BosqueSecondary, BosqueBg),
    RitmoThemeOption("atardecer", "Atardecer", "Índigo y melocotón dorado", 80, AtardecerPrimary, AtardecerSecondary, AtardecerBg),
    RitmoThemeOption("cielo", "Cielo Claro", "Papel suave y océano", 50, CieloPrimary, CieloSecondary, CieloBg, isLight = true)
)

fun colorSchemeForId(themeId: String): ColorScheme = when (themeId) {
    "obsidiana" -> darkColorScheme(
        primary = ObsPrimary,
        onPrimary = ObsOnPrimary,
        primaryContainer = ObsPrimaryContainer,
        onPrimaryContainer = ObsPrimary,
        secondary = ObsSecondary,
        onSecondary = ObsOnSecondary,
        secondaryContainer = ObsSecondaryContainer,
        onSecondaryContainer = ObsSecondary,
        tertiary = ObsTertiary,
        background = ObsBg,
        onBackground = AuroraText,
        surface = ObsSurface,
        onSurface = AuroraText,
        surfaceVariant = ObsSurfaceHigh,
        onSurfaceVariant = AuroraTextMuted,
        surfaceContainerLowest = ObsBg,
        surfaceContainerLow = ObsSurface,
        surfaceContainer = ObsSurfaceHigh,
        surfaceContainerHigh = ObsSurfaceHighest,
        surfaceContainerHighest = ObsSurfaceHighest,
        outline = ObsOutline,
        error = AccentError
    )
    "bosque" -> darkColorScheme(
        primary = BosquePrimary,
        onPrimary = BosqueOnPrimary,
        primaryContainer = BosquePrimaryContainer,
        onPrimaryContainer = BosquePrimary,
        secondary = BosqueSecondary,
        onSecondary = BosqueOnSecondary,
        secondaryContainer = BosqueSecondaryContainer,
        onSecondaryContainer = BosqueSecondary,
        tertiary = BosqueTertiary,
        background = BosqueBg,
        onBackground = AuroraText,
        surface = BosqueSurface,
        onSurface = AuroraText,
        surfaceVariant = BosqueSurfaceHigh,
        onSurfaceVariant = AuroraTextMuted,
        surfaceContainerLowest = BosqueBg,
        surfaceContainerLow = BosqueSurface,
        surfaceContainer = BosqueSurfaceHigh,
        surfaceContainerHigh = BosqueSurfaceHighest,
        surfaceContainerHighest = BosqueSurfaceHighest,
        outline = BosqueOutline,
        error = AccentError
    )
    "atardecer" -> darkColorScheme(
        primary = AtardecerPrimary,
        onPrimary = AtardecerOnPrimary,
        primaryContainer = AtardecerPrimaryContainer,
        onPrimaryContainer = AtardecerPrimary,
        secondary = AtardecerSecondary,
        onSecondary = AtardecerOnSecondary,
        secondaryContainer = AtardecerSecondaryContainer,
        onSecondaryContainer = AtardecerSecondary,
        tertiary = AtardecerTertiary,
        background = AtardecerBg,
        onBackground = AuroraText,
        surface = AtardecerSurface,
        onSurface = AuroraText,
        surfaceVariant = AtardecerSurfaceHigh,
        onSurfaceVariant = AuroraTextMuted,
        surfaceContainerLowest = AtardecerBg,
        surfaceContainerLow = AtardecerSurface,
        surfaceContainer = AtardecerSurfaceHigh,
        surfaceContainerHigh = AtardecerSurfaceHighest,
        surfaceContainerHighest = AtardecerSurfaceHighest,
        outline = AtardecerOutline,
        error = AccentError
    )
    "cielo" -> lightColorScheme(
        primary = CieloPrimary,
        onPrimary = CieloOnPrimary,
        primaryContainer = CieloPrimaryContainer,
        onPrimaryContainer = CieloPrimary,
        secondary = CieloSecondary,
        onSecondary = CieloOnSecondary,
        secondaryContainer = CieloSecondaryContainer,
        onSecondaryContainer = CieloSecondary,
        tertiary = CieloTertiary,
        background = CieloBg,
        onBackground = CieloText,
        surface = CieloSurface,
        onSurface = CieloText,
        surfaceVariant = CieloSurfaceHigh,
        onSurfaceVariant = CieloTextMuted,
        surfaceContainerLowest = CieloSurface,
        surfaceContainerLow = CieloSurface,
        surfaceContainer = CieloSurfaceHigh,
        surfaceContainerHigh = CieloSurfaceHighest,
        surfaceContainerHighest = CieloSurfaceHighest,
        outline = CieloOutline,
        error = AccentError
    )
    else -> darkColorScheme(
        primary = AuroraPrimary,
        onPrimary = AuroraOnPrimary,
        primaryContainer = AuroraPrimaryContainer,
        onPrimaryContainer = AuroraPrimary,
        secondary = AuroraSecondary,
        onSecondary = AuroraOnSecondary,
        secondaryContainer = AuroraSecondaryContainer,
        onSecondaryContainer = AuroraSecondary,
        tertiary = AuroraTertiary,
        onTertiary = AuroraOnTertiary,
        tertiaryContainer = AuroraTertiaryContainer,
        onTertiaryContainer = AuroraTertiary,
        background = AuroraBg,
        onBackground = AuroraText,
        surface = AuroraSurface,
        onSurface = AuroraText,
        surfaceVariant = AuroraSurfaceHigh,
        onSurfaceVariant = AuroraTextMuted,
        surfaceContainerLowest = AuroraBg,
        surfaceContainerLow = AuroraSurface,
        surfaceContainer = AuroraSurfaceHigh,
        surfaceContainerHigh = AuroraSurfaceHighest,
        surfaceContainerHighest = AuroraSurfaceHighest,
        outline = AuroraOutline,
        error = AccentError
    )
}

@Composable
fun RitmoTheme(
    themeId: String = "aurora",
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = colorSchemeForId(themeId),
        typography = RitmoTypography,
        shapes = RitmoShapes,
        content = content
    )
}
