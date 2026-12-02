package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage

private val JahutaDarkColorScheme = darkColorScheme(
    primary = KandyanGold,
    onPrimary = ObsidianBlack,
    primaryContainer = KandyanGoldSubtle,
    onPrimaryContainer = KandyanGoldBright,
    secondary = CeremonialCrimsonBright,
    onSecondary = IvoryInk,
    secondaryContainer = CeremonialCrimsonContainer,
    onSecondaryContainer = IvoryInk,
    tertiary = AmberLamp,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = IvoryInk,
    surface = ObsidianSurface,
    onSurface = IvoryInk,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = WarmSandInk,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    outline = KandyanGoldMuted,
    outlineVariant = HairlineGold,
    error = CeremonialCrimsonBright,
    onError = IvoryInk
)

val JahutaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JahutaTheme(
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JahutaDarkColorScheme,
        typography = jahutaTypography(language),
        shapes = JahutaShapes,
        content = content
    )
}
