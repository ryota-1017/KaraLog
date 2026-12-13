package com.karalog.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

data class AppColors(
    val bgPrimary: Color,
    val bgSecondary: Color,
    val borderLight: Color,
    val textMain: Color,
    val textSub: Color,
    val iconInactive: Color,
    val iconActive: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val surfaceElevated: Color,
    val shadowColor: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentSoft: Color,
    val accentGold: Color,
    val accentRose: Color,
    val accentEmerald: Color,
    val isDark: Boolean
)

/**
 * 落ち着いた白・グレー・黒基調のクワイエット・モノトーンパレット（Light）
 */
val LightColors = AppColors(
    bgPrimary = Color(0xFFF5F5F7),        // Soft gallery off-white
    bgSecondary = Color(0xFFEBECEF),      // Refined light warm-gray
    borderLight = Color(0xFFDFDFE4),      // Subtle hair-line gray
    textMain = Color(0xFF141517),         // Deep ink charcoal
    textSub = Color(0xFF6B6E75),          // Calm neutral gray
    iconInactive = Color(0xFF8E9199),
    iconActive = Color(0xFF141517),
    cardBg = Color(0xFFFFFFFF),           // Pure crisp white card
    cardBorder = Color(0x14000000),       // Whisper-thin outline
    surfaceElevated = Color(0xFFFFFFFF),
    shadowColor = Color(0x12000000),      // Gentle ambient shadow
    accentPrimary = Color(0xFF1C1E22),    // Deep Graphite (Primary Monochrome)
    accentSecondary = Color(0xFF4B4F58),  // Cool Slate Gray
    accentSoft = Color(0x121C1E22),       // Soft Graphite tint
    accentGold = Color(0xFF4A4D55),       // Muted Pewter (restrained highlight)
    accentRose = Color(0xFF2B2D33),       // Deep Charcoal (restrained keep/action)
    accentEmerald = Color(0xFF3A3D45),    // Slate Charcoal
    isDark = false
)

/**
 * 落ち着いた漆黒・チャコール・シルバー基調のクワイエット・モノトーンパレット（Dark）
 */
val DarkColors = AppColors(
    bgPrimary = Color(0xFF0A0A0C),        // Deep matte obsidian
    bgSecondary = Color(0xFF16171B),      // Rich dark charcoal
    borderLight = Color(0xFF26282E),      // Sleek dark gray line
    textMain = Color(0xFFF4F5F7),         // Crisp off-white
    textSub = Color(0xFF9498A2),          // Calm metallic gray
    iconInactive = Color(0xFF6E727C),
    iconActive = Color(0xFFF4F5F7),
    cardBg = Color(0xFF131418),           // Elevated matte dark card
    cardBorder = Color(0x1CFFFFFF),       // Subtle rim light
    surfaceElevated = Color(0xFF1D1F25),  // Elevated modal surface
    shadowColor = Color(0x7A000000),      // Deep studio shadow
    accentPrimary = Color(0xFFF2F3F5),    // Crisp Silver-White (Primary Monochrome)
    accentSecondary = Color(0xFFB4B8C2),  // Brushed Silver
    accentSoft = Color(0x1FFFFFFF),       // Translucent white tint
    accentGold = Color(0xFFD4D7DF),       // Brushed Platinum
    accentRose = Color(0xFFE4E6EC),       // Soft Ivory
    accentEmerald = Color(0xFFC8CCD4),    // Cool Silver
    isDark = true
)

val LocalAppColors = staticCompositionLocalOf { LightColors }

// Dynamic properties that automatically switch between Light and Dark
val BgPrimary: Color @Composable get() = LocalAppColors.current.bgPrimary
val BgSecondary: Color @Composable get() = LocalAppColors.current.bgSecondary
val BorderLight: Color @Composable get() = LocalAppColors.current.borderLight
val TextMain: Color @Composable get() = LocalAppColors.current.textMain
val TextSub: Color @Composable get() = LocalAppColors.current.textSub
val IconInactive: Color @Composable get() = LocalAppColors.current.iconInactive
val IconActive: Color @Composable get() = LocalAppColors.current.iconActive
val CardBg: Color @Composable get() = LocalAppColors.current.cardBg
val CardBorder: Color @Composable get() = LocalAppColors.current.cardBorder
val SurfaceElevated: Color @Composable get() = LocalAppColors.current.surfaceElevated
val ShadowColor: Color @Composable get() = LocalAppColors.current.shadowColor
val AccentPrimary: Color @Composable get() = LocalAppColors.current.accentPrimary
val AccentSecondary: Color @Composable get() = LocalAppColors.current.accentSecondary
val AccentSoft: Color @Composable get() = LocalAppColors.current.accentSoft
val AccentGold: Color @Composable get() = LocalAppColors.current.accentGold
val AccentRose: Color @Composable get() = LocalAppColors.current.accentRose
val AccentEmerald: Color @Composable get() = LocalAppColors.current.accentEmerald
val IsDarkTheme: Boolean @Composable get() = LocalAppColors.current.isDark

/**
 * ジャンルごとに微妙にニュアンスを変えた落ち着いたモノトーン・スレートグラデーション。
 * 派手な原色を使わず、白・グレー・黒の階調で洗練された統一感を保つ。
 */
fun genreGradientColors(genre: String): Pair<Color, Color> {
    return when {
        genre.contains("J-POP", ignoreCase = true) -> Color(0xFF26282E) to Color(0xFF3E414A)
        genre.contains("ロック") -> Color(0xFF1A1B1F) to Color(0xFF34363D)
        genre.contains("バラード") -> Color(0xFF32363F) to Color(0xFF4F5461)
        genre.contains("アニソン") || genre.contains("特撮") -> Color(0xFF2C2D36) to Color(0xFF474957)
        genre.contains("ボカロ") -> Color(0xFF252A2E) to Color(0xFF414950)
        genre.contains("K-POP", ignoreCase = true) -> Color(0xFF2E2A2E) to Color(0xFF4C464C)
        genre.contains("洋楽") -> Color(0xFF2D2B28) to Color(0xFF4A4741)
        genre.contains("ヒップホップ") || genre.contains("レゲエ") -> Color(0xFF18181B) to Color(0xFF323238)
        genre.contains("アイドル") -> Color(0xFF36343A) to Color(0xFF54515B)
        genre.contains("VTuber", ignoreCase = true) -> Color(0xFF272B33) to Color(0xFF444A57)
        genre.contains("シティポップ") -> Color(0xFF2A2E35) to Color(0xFF494F5B)
        genre.contains("ディズニー") || genre.contains("ジブリ") -> Color(0xFF282F2D) to Color(0xFF444F4C)
        genre.contains("昭和") || genre.contains("演歌") -> Color(0xFF2E2B27) to Color(0xFF4A453F)
        genre.contains("デュエット") -> Color(0xFF332F32) to Color(0xFF524C50)
        else -> Color(0xFF2B2D33) to Color(0xFF464952)
    }
}

@Composable
fun accentGradientBrush(): Brush {
    val isDark = IsDarkTheme
    return Brush.linearGradient(
        colors = if (isDark) {
            listOf(Color(0xFFF4F5F7), Color(0xFFC5C9D2))
        } else {
            listOf(Color(0xFF22242A), Color(0xFF111216))
        }
    )
}

@Composable
fun card3dGradient(isDark: Boolean): Brush {
    return if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF1A1C22), Color(0xFF121317))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF6F6F9))
        )
    }
}

@Composable
fun button3dGradient(isDark: Boolean): Brush {
    return if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFF4F5F7), Color(0xFFD8DBE2))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF23252B), Color(0xFF111216))
        )
    }
}

// Backward compatibility mappings
val MidnightBlack: Color @Composable get() = BgPrimary
val SurfaceDark: Color @Composable get() = CardBg
val SurfaceVariantDark: Color @Composable get() = BgSecondary
val OutlineDark: Color @Composable get() = BorderLight
val NeonCyan: Color @Composable get() = TextMain
val NeonCyanDark: Color @Composable get() = TextMain
val VibrantBlue: Color @Composable get() = TextMain
val VibrantPurple: Color @Composable get() = TextMain
val SuccessGreen: Color @Composable get() = TextMain
val AmberStar: Color @Composable get() = TextMain
val CoralRed: Color @Composable get() = TextSub

@Composable
fun KaraLogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.textMain,
            onPrimary = colors.bgPrimary,
            secondary = colors.accentSecondary,
            background = colors.bgPrimary,
            onBackground = colors.textMain,
            surface = colors.cardBg,
            onSurface = colors.textMain,
            surfaceVariant = colors.bgSecondary,
            onSurfaceVariant = colors.textSub,
            outline = colors.borderLight
        )
    } else {
        lightColorScheme(
            primary = colors.textMain,
            onPrimary = colors.bgPrimary,
            secondary = colors.accentSecondary,
            background = colors.bgPrimary,
            onBackground = colors.textMain,
            surface = colors.cardBg,
            onSurface = colors.textMain,
            surfaceVariant = colors.bgSecondary,
            onSurfaceVariant = colors.textSub,
            outline = colors.borderLight
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.bgPrimary.toArgb()
            window.navigationBarColor = colors.bgPrimary.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalAppColors provides colors) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
