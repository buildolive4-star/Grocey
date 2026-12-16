package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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

@Immutable
data class QuickKartExtras(
    val headerTop: Color,
    val headerMid: Color,
    val headerBottom: Color,
    val saffron: Color,
    val saffronSoft: Color,
    val onSaffronSoft: Color,
    val discountBadgeBg: Color,
    val discountBadgeText: Color,
    val spiceAccent: Color,
    val spiceAccentDark: Color,
    val cardBorder: Color,
    val cardShadowSpot: Color,
    val cardShadowAmbient: Color,
    val glossyRimTop: Color,
    val savingsGreenBg: Color,
    val savingsGreenText: Color,
    val starAmber: Color,
    val coralBadge: Color
)

private val LightExtras = QuickKartExtras(
    headerTop = EmeraldHeaderTop,
    headerMid = EmeraldHeaderMid,
    headerBottom = EmeraldHeaderBottom,
    saffron = SaffronGold,
    saffronSoft = SaffronContainerLight,
    onSaffronSoft = OnSaffronContainerLight,
    discountBadgeBg = EmeraldContainerLight,
    discountBadgeText = EmeraldPrimary,
    spiceAccent = SpiceOrange,
    spiceAccentDark = SpiceOrangeDark,
    cardBorder = OutlineBotanical,
    cardShadowSpot = ShadowEmeraldTint.copy(alpha = 0.22f),
    cardShadowAmbient = ShadowEmeraldTint.copy(alpha = 0.12f),
    glossyRimTop = GlossyHighlightTop,
    savingsGreenBg = EmeraldContainerLight,
    savingsGreenText = EmeraldDeep,
    starAmber = SaffronBright,
    coralBadge = CoralRed
)

private val DarkExtras = QuickKartExtras(
    headerTop = Color(0xFF0A3A13),
    headerMid = Color(0xFF0E4D19),
    headerBottom = Color(0xFF146622),
    saffron = Color(0xFFFFCA28),
    saffronSoft = Color(0xFF3A2B05),
    onSaffronSoft = Color(0xFFFFE082),
    discountBadgeBg = EmeraldDarkContainer,
    discountBadgeText = EmeraldDarkPrimary,
    spiceAccent = Color(0xFFFF7A45),
    spiceAccentDark = Color(0xFF6B2207),
    cardBorder = DarkOutline,
    cardShadowSpot = Color.Black.copy(alpha = 0.45f),
    cardShadowAmbient = Color.Black.copy(alpha = 0.30f),
    glossyRimTop = Color.White.copy(alpha = 0.14f),
    savingsGreenBg = EmeraldDarkContainer,
    savingsGreenText = OnEmeraldDarkContainer,
    starAmber = Color(0xFFFFD54F),
    coralBadge = Color(0xFFFF5252)
)

val LocalQuickKartExtras = staticCompositionLocalOf { LightExtras }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = SaffronGold,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainerLight,
    onSecondaryContainer = OnSaffronContainerLight,
    tertiary = SpiceOrange,
    onTertiary = Color.White,
    background = AlabasterBg,
    onBackground = InkDark,
    surface = PureWhiteSurface,
    onSurface = InkDark,
    surfaceVariant = SoftMintSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = OutlineBotanical,
    outlineVariant = Color(0xFFE4F2E7),
    error = CoralRed,
    onError = Color.White,
    errorContainer = CoralContainerLight,
    onErrorContainer = Color(0xFF7A0D18)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = OnEmeraldDark,
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = OnEmeraldDarkContainer,
    secondary = Color(0xFFFFCA28),
    onSecondary = Color(0xFF3E2900),
    secondaryContainer = Color(0xFF3A2B05),
    onSecondaryContainer = Color(0xFFFFE082),
    tertiary = Color(0xFFFF8A5B),
    onTertiary = Color(0xFF421400),
    background = DarkForestBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    outlineVariant = Color(0xFF223026),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF4F0000),
    errorContainer = Color(0xFF531212),
    onErrorContainer = Color(0xFFFFDAD6)
)

val QuickKartShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun QuickKartTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = if (darkTheme) DarkExtras else LightExtras

    CompositionLocalProvider(LocalQuickKartExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = QuickKartShapes,
            content = content
        )
    }
}
