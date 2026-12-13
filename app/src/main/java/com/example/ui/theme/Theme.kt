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

private val LightColorScheme = lightColorScheme(
    primary = SkyBluePrimary,
    onPrimary = Color.White,
    primaryContainer = SkyBlueLight,
    onPrimaryContainer = SkyBlueDark,
    secondary = CoralSecondary,
    onSecondary = Color.White,
    secondaryContainer = CoralLight,
    onSecondaryContainer = CoralDark,
    tertiary = MintTertiary,
    onTertiary = Color.White,
    tertiaryContainer = MintLight,
    onTertiaryContainer = MintDark,
    background = CreamBackground,
    onBackground = InkDarkText,
    surface = PureWhiteSurface,
    onSurface = InkDarkText,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = MutedSlateText,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkSkyPrimary,
    onPrimary = Color(0xFF082F49),
    primaryContainer = DarkSkyContainer,
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = DarkCoralSecondary,
    onSecondary = Color(0xFF431407),
    secondaryContainer = DarkCoralContainer,
    onSecondaryContainer = Color(0xFFFFEDD5),
    tertiary = DarkMintTertiary,
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = DarkMintContainer,
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCBD5E1),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val EnglishAiShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun EnglishAiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EnglishAiTypography,
        shapes = EnglishAiShapes,
        content = content
    )
}
