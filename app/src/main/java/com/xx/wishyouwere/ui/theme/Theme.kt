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

enum class AppThemeStyle(
    val key: String,
    val label: String,
    val iconEmoji: String,
    val bgColor: Color,
    val cardColor: Color,
    val cardBorderColor: Color,
    val inkDarkColor: Color,
    val inkMutedColor: Color,
) {
    PARCHMENT(
        key = "parchment",
        label = "Parchment Light",
        iconEmoji = "📜",
        bgColor = Color(0xFFF6EFE2),
        cardColor = Color(0xFFFBF6EC),
        cardBorderColor = Color(0xFFD9CBB2),
        inkDarkColor = Color(0xFF231E1A),
        inkMutedColor = Color(0xFF6B6054),
    ),
    MIDNIGHT(
        key = "midnight",
        label = "Midnight Dark",
        iconEmoji = "🌙",
        bgColor = Color(0xFF121721),
        cardColor = Color(0xFF1D2433),
        cardBorderColor = Color(0xFF2E384D),
        inkDarkColor = Color(0xFFF4F6F8),
        inkMutedColor = Color(0xFFA0AEC0),
    ),
    OCEAN(
        key = "ocean",
        label = "Ocean Lagoon",
        iconEmoji = "🌊",
        bgColor = Color(0xFF0D2534),
        cardColor = Color(0xFF17374A),
        cardBorderColor = Color(0xFF2B566D),
        inkDarkColor = Color(0xFFEBF5FA),
        inkMutedColor = Color(0xFF8FB3C5),
    ),
    TERRACOTTA(
        key = "terracotta",
        label = "Warm Desert",
        iconEmoji = "🏜️",
        bgColor = Color(0xFF2D1C1B),
        cardColor = Color(0xFF422A29),
        cardBorderColor = Color(0xFF684442),
        inkDarkColor = Color(0xFFFDF6F5),
        inkMutedColor = Color(0xFFD3A8A2),
    );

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
fun WishYouWereTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.PARCHMENT,
    content: @Composable () -> Unit,
) {
    val dynamicColorScheme = lightColorScheme(
        primary = StampTerracotta,
        onPrimary = Color(0xFFFFFBF4),
        secondary = ForestGreen,
        onSecondary = Color(0xFFFFFBF4),
        tertiary = AmberGold,
        background = themeStyle.bgColor,
        onBackground = themeStyle.inkDarkColor,
        surface = themeStyle.cardColor,
        onSurface = themeStyle.inkDarkColor,
        surfaceVariant = themeStyle.cardColor,
        onSurfaceVariant = themeStyle.inkMutedColor,
        outline = themeStyle.cardBorderColor,
    )
    MaterialTheme(
        colorScheme = dynamicColorScheme,
        typography = VintageTypography,
        content = content,
    )
}
