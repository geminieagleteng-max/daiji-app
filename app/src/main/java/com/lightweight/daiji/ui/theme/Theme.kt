package com.lightweight.daiji.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lightweight.daiji.model.DisplayThemeMode
import com.lightweight.daiji.model.FontSizeScale

enum class SeriesAccent(
    val primary: Color,
    val soft: Color,
    val darkPrimary: Color,
    val darkSoft: Color
) {
    /** 陶土棕（題集預設） */
    TERRACOTTA(
        primary = Color(0xFF8B4A2F),
        soft = Color(0xFFF5EDE9),
        darkPrimary = Color(0xFFD08A6B),
        darkSoft = Color(0xFF33251E)
    ),
    /** 無印臙脂紅 */
    MUJI_CRIMSON(
        primary = Color(0xFF7F0019),
        soft = Color(0xFFF5EAEB),
        darkPrimary = Color(0xFFD96B7A),
        darkSoft = Color(0xFF331E22)
    ),
    /** 藍染青 */
    INDIGO(
        primary = Color(0xFF1F3A52),
        soft = Color(0xFFEAF0F5),
        darkPrimary = Color(0xFF7CA4C7),
        darkSoft = Color(0xFF1E2A35)
    ),
    /** 抹茶綠 */
    MATCHA(
        primary = Color(0xFF3B5249),
        soft = Color(0xFFEDF2EF),
        darkPrimary = Color(0xFF86B09F),
        darkSoft = Color(0xFF1E2C26)
    ),
    /** 墨灰 */
    SUMI(
        primary = Color(0xFF3A3A3A),
        soft = Color(0xFFEFEFEF),
        darkPrimary = Color(0xFFB8B4AC),
        darkSoft = Color(0xFF2C2A27)
    )
}

@Immutable
data class SeriesColorTokens(
    val paperBg: Color = Color(0xFFF8F7F4),
    val cardBg: Color = Color(0xFFFFFFFF),
    val softSurface: Color = Color(0xFFF1EFE9),
    val accent: Color = SeriesAccent.TERRACOTTA.primary,
    val accentSoft: Color = SeriesAccent.TERRACOTTA.soft,
    val correct: Color = Color(0xFF2E6B4E),
    val correctSoft: Color = Color(0xFFEAF3EE),
    val wrong: Color = Color(0xFF8F1D2C),
    val wrongSoft: Color = Color(0xFFF7ECEE),
    val inkPrimary: Color = Color(0xFF2B2B2B),
    val inkSecondary: Color = Color(0xFF6B6B6B),
    val inkMuted: Color = Color(0xFF9A9A9A),
    val hairline: Color = Color(0xFFE3DFD7)
)

object SeriesShapes {
    val TabContainer = RoundedCornerShape(2.dp)
    val MicroTag = RoundedCornerShape(2.dp)
    val Badge = RoundedCornerShape(3.dp)
    val CompactButton = RoundedCornerShape(3.dp)
    val Card = RoundedCornerShape(4.dp)
    val Button = RoundedCornerShape(4.dp)
    val HeaderStamp = RoundedCornerShape(6.dp)
}

object SeriesDimens {
    val ScreenHorizontalPadding = 18.dp
    val CardPadding = 14.dp
    val CompactCardPadding = 12.dp
    val ButtonHeight = 46.dp
    val TabHeight = 40.dp
    val HairlineWidth = 1.dp
}

val LocalSeriesColors = staticCompositionLocalOf { SeriesColorTokens() }
val LocalFontScale = staticCompositionLocalOf { 1.0f }

object SeriesTheme {
    val colors: SeriesColorTokens
        @Composable get() = LocalSeriesColors.current

    val fontScale: Float
        @Composable get() = LocalFontScale.current
}

@Composable
fun LightweightSeriesTheme(
    accent: SeriesAccent = BrandConfig.ACCENT,
    themeMode: DisplayThemeMode = DisplayThemeMode.LIGHT,
    fontSizeScale: FontSizeScale = FontSizeScale.STANDARD,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        DisplayThemeMode.SYSTEM -> isSystemInDarkTheme()
        DisplayThemeMode.LIGHT -> false
        DisplayThemeMode.DARK -> true
    }

    val tokens = if (useDark) {
        SeriesColorTokens(
            paperBg = Color(0xFF171614),
            cardBg = Color(0xFF211F1C),
            softSurface = Color(0xFF2B2824),
            accent = accent.darkPrimary,
            accentSoft = accent.darkSoft,
            correct = Color(0xFF6BB58E),
            correctSoft = Color(0xFF1D2E25),
            wrong = Color(0xFFE07A86),
            wrongSoft = Color(0xFF331F22),
            inkPrimary = Color(0xFFEBE8E1),
            inkSecondary = Color(0xFFB5B0A6),
            inkMuted = Color(0xFF847E75),
            hairline = Color(0xFF36322C)
        )
    } else {
        SeriesColorTokens(
            accent = accent.primary,
            accentSoft = accent.soft
        )
    }

    val materialScheme = if (useDark) {
        darkColorScheme(
            primary = tokens.accent,
            onPrimary = Color(0xFF171614),
            background = tokens.paperBg,
            onBackground = tokens.inkPrimary,
            surface = tokens.cardBg,
            onSurface = tokens.inkPrimary,
            surfaceVariant = tokens.softSurface,
            onSurfaceVariant = tokens.inkSecondary,
            outline = tokens.hairline
        )
    } else {
        lightColorScheme(
            primary = tokens.accent,
            onPrimary = Color.White,
            background = tokens.paperBg,
            onBackground = tokens.inkPrimary,
            surface = tokens.cardBg,
            onSurface = tokens.inkPrimary,
            surfaceVariant = tokens.softSurface,
            onSurfaceVariant = tokens.inkSecondary,
            outline = tokens.hairline
        )
    }

    CompositionLocalProvider(
        LocalSeriesColors provides tokens,
        LocalFontScale provides fontSizeScale.multiplier
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            content = content
        )
    }
}
