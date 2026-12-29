package com.xx.wishyouwere.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ParchmentBg = Color(0xFFF6EFE2)
val CardPaper = Color(0xFFFBF6EC)
val CardBorder = Color(0xFFD9CBB2)
val InkDark = Color(0xFF231E1A)
val InkMuted = Color(0xFF6B6054)
val StampTerracotta = Color(0xFFB94B38)
val ForestGreen = Color(0xFF2D5A52)
val AmberGold = Color(0xFFC58A2B)
val OceanSlate = Color(0xFF4F7A8A)
val SoftErrorBg = Color(0xFFF4DFDA)

enum class AppThemeStyle(val key: String, val label: String, val bgHex: Long) {
    PARCHMENT("parchment", "📜 Parchment", 0xFFF6EFE2),
    MIDNIGHT("midnight", "🌙 Midnight", 0xFF121721),
    OCEAN("ocean", "🌊 Ocean", 0xFF0D2534),
    TERRACOTTA("terracotta", "🏜️ Terracotta", 0xFF2D1C1B);

    companion object {
        fun fromKey(key: String?): AppThemeStyle = entries.firstOrNull { it.key == key } ?: PARCHMENT
    }
}

private val VintageColorScheme = lightColorScheme(
    primary = StampTerracotta,
    onPrimary = Color(0xFFFFFBF4),
    secondary = ForestGreen,
    onSecondary = Color(0xFFFFFBF4),
    tertiary = AmberGold,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = CardPaper,
    onSurface = InkDark,
    surfaceVariant = Color(0xFFEDE2CE),
    onSurfaceVariant = InkMuted,
    outline = CardBorder,
)

private val VintageTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 0.2.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.6.sp,
    ),
)

@Composable
fun WishYouWereTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VintageColorScheme,
        typography = VintageTypography,
        content = content,
    )
}
