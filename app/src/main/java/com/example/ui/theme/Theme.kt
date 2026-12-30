package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AlorPothLightColorScheme = lightColorScheme(
    primary = IslamicGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = IslamicGreenContainer,
    onPrimaryContainer = OnIslamicGreenContainer,
    secondary = ChampagneGold,
    onSecondary = Color.White,
    secondaryContainer = ChampagneGoldContainer,
    onSecondaryContainer = OnChampagneGoldContainer,
    tertiary = TealAccent,
    onTertiary = Color.White,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = OnTealContainer,
    background = IvoryBackground,
    onBackground = InkOnLight,
    surface = IvorySurface,
    onSurface = InkOnLight,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = InkMutedOnLight,
    surfaceContainerLowest = IvorySurface,
    surfaceContainerLow = IvorySurfaceContainerLow,
    surfaceContainer = IvorySurfaceVariant,
    surfaceContainerHigh = IvorySurfaceContainerHigh,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF410002)
)

private val AlorPothDarkColorScheme = darkColorScheme(
    primary = EmeraldOnDark,
    onPrimary = Color(0xFF003922),
    primaryContainer = DarkGreenContainer,
    onPrimaryContainer = IslamicGreenContainer,
    secondary = ChampagneGoldBright,
    onSecondary = Color(0xFF3E2E00),
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = ChampagneGoldContainer,
    tertiary = Color(0xFF7AD7CB),
    onTertiary = Color(0xFF003732),
    tertiaryContainer = Color(0xFF0A4E46),
    onTertiaryContainer = TealContainer,
    background = NightBackground,
    onBackground = IvoryOnDark,
    surface = NightSurface,
    onSurface = IvoryOnDark,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = MutedOnDark,
    surfaceContainerLowest = Color(0xFF06100C),
    surfaceContainerLow = NightSurfaceContainerLow,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceContainerHigh,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorDark,
    onError = Color(0xFF690005),
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorContainerLight
)

val AlorPothShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AlorPothTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AlorPothDarkColorScheme else AlorPothLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AlorPothTypography,
        shapes = AlorPothShapes,
        content = content
    )
}
