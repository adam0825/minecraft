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

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldCore,
    onPrimary = Color(0xFF032114),
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = EmeraldTint,
    secondary = DiamondCyan,
    onSecondary = Color(0xFF042029),
    secondaryContainer = DiamondDeep,
    onSecondaryContainer = DiamondTint,
    tertiary = GoldAmber,
    onTertiary = Color(0xFF281902),
    tertiaryContainer = GoldDeep,
    onTertiaryContainer = Color(0xFFFEF3C7),
    error = RedstoneCoral,
    onError = Color(0xFF33060E),
    errorContainer = RedstoneDeep,
    onErrorContainer = Color(0xFFFFD9DF),
    background = ObsidianBg,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = ObsidianTextSecondary,
    surfaceContainerLowest = Color(0xFF080E0B),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = Color(0xFF2D4339),
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldVibrant,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = DiamondLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF164E63),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    background = BirchBg,
    onBackground = BirchTextPrimary,
    surface = BirchSurface,
    onSurface = BirchTextPrimary,
    surfaceVariant = BirchSurfaceHigh,
    onSurfaceVariant = BirchTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = BirchSurface,
    surfaceContainer = BirchSurfaceHigh,
    surfaceContainerHigh = BirchSurfaceHighest,
    surfaceContainerHighest = Color(0xFFCAE0D5),
    outline = BirchOutline,
    outlineVariant = BirchOutlineSubtle
)

val CraftVaultShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CraftVaultTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CraftVaultTypography,
        shapes = CraftVaultShapes,
        content = content
    )
}
