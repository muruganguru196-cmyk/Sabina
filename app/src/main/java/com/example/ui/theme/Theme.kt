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

private val SabinaLightColorScheme = lightColorScheme(
    primary = DustyPurple,
    onPrimary = Color.White,
    primaryContainer = DustyPurpleContainer,
    onPrimaryContainer = OnDustyPurpleContainer,
    secondary = Charcoal,
    onSecondary = Color.White,
    secondaryContainer = SurfaceVariantPlum,
    onSecondaryContainer = Charcoal,
    tertiary = AntiqueGold,
    onTertiary = Charcoal,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = OnGoldContainer,
    background = AlabasterCanvas,
    onBackground = Charcoal,
    surface = WarmWhiteSurface,
    onSurface = Charcoal,
    surfaceVariant = SurfaceVariantPlum,
    onSurfaceVariant = CharcoalMuted,
    outline = SoftPlumBorder,
    outlineVariant = Color(0xFFECE6EF),
    error = RoseDiscount,
    onError = Color.White,
    errorContainer = RoseDiscountContainer,
    onErrorContainer = RoseDiscount
)

private val SabinaDarkColorScheme = darkColorScheme(
    primary = DustyPurpleLight,
    onPrimary = Charcoal,
    primaryContainer = DustyPurpleDeep,
    onPrimaryContainer = DustyPurpleContainer,
    secondary = ChampagneGold,
    onSecondary = Charcoal,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = Color(0xFFF4EFF5),
    tertiary = AntiqueGold,
    onTertiary = Charcoal,
    tertiaryContainer = Color(0xFF473716),
    onTertiaryContainer = ChampagneGold,
    background = DarkCanvas,
    onBackground = Color(0xFFF4EFF5),
    surface = DarkSurface,
    onSurface = Color(0xFFF4EFF5),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCBBFD0),
    outline = DarkBorder,
    outlineVariant = Color(0xFF332E3A),
    error = Color(0xFFEF9AAB),
    onError = Charcoal,
    errorContainer = Color(0xFF531E29),
    onErrorContainer = Color(0xFFFFD8DF)
)

val SabinaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SabinaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Keep dynamicColor disabled so Sabina's dusty purple, charcoal, and gold brand palette is always preserved.
    val colorScheme = if (darkTheme) SabinaDarkColorScheme else SabinaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SabinaTypography,
        shapes = SabinaShapes,
        content = content
    )
}
