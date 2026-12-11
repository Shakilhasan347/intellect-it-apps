package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IntellectLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = NavyContainer,
    onPrimaryContainer = NavyDeep,
    secondary = RoyalBlue,
    onSecondary = PureWhite,
    secondaryContainer = RoyalBlueContainer,
    onSecondaryContainer = NavyPrimary,
    tertiary = BrandGold,
    onTertiary = NavyDeep,
    tertiaryContainer = BrandGoldContainer,
    onTertiaryContainer = BrandGoldDarkText,
    background = SoftBackground,
    onBackground = TextPrimaryLight,
    surface = CardSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    error = CrimsonError,
    onError = PureWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonError
)

private val IntellectDarkColorScheme = darkColorScheme(
    primary = RoyalBlueBright,
    onPrimary = PureWhite,
    primaryContainer = NavyPrimary,
    onPrimaryContainer = NavyContainer,
    secondary = BrandGoldBright,
    onSecondary = NavyDeep,
    secondaryContainer = BrandGoldDarkText,
    onSecondaryContainer = BrandGoldContainer,
    tertiary = BrandGold,
    onTertiary = NavyDeep,
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = DarkOutline,
    error = CrimsonError,
    onError = PureWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonError
)

val IntellectShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IntellectItTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) IntellectDarkColorScheme else IntellectLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = IntellectShapes,
        content = content
    )
}
