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

val LightColors = AppColors(
    bgPrimary = Color(0xFFF4F6FB),        // Crisp cool-tinted studio canvas
    bgSecondary = Color(0xFFE9EDF6),      // Soft elevated chip surface
    borderLight = Color(0xFFDDE3EF),      // Subtle contour border
    textMain = Color(0xFF121521),         // Deep obsidian slate
    textSub = Color(0xFF646E82),          // Refined muted slate
    iconInactive = Color(0xFF8A94A8),
    iconActive = Color(0xFF121521),
    cardBg = Color(0xFFFFFFFF),           // Pure crisp white card
    cardBorder = Color(0x140E1528),       // Ultra-clean subtle rim
    surfaceElevated = Color(0xFFFFFFFF),
    shadowColor = Color(0x1412182B),      // Soft ambient shadow
    accentPrimary = Color(0xFF5558F5),    // Studio Indigo
    accentSecondary = Color(0xFF8B5CF6),  // Electric Violet
    accentSoft = Color(0x175558F5),       // Soft Indigo tint
    accentGold = Color(0xFFD97706),       // Rich Score Gold
    accentRose = Color(0xFFE11D48),       // Vibrant Keep Rose
    accentEmerald = Color(0xFF059669),    // Fresh Active Emerald
    isDark = false
)

val DarkColors = AppColors(
    bgPrimary = Color(0xFF08090D),        // Deep studio obsidian black
    bgSecondary = Color(0xFF151822),      // Rich deep slate surface
    borderLight = Color(0xFF252A3A),      // Sleek border line
    textMain = Color(0xFFF8FAFC),         // Crisp bright white
    textSub = Color(0xFF94A0B8),          // Metallic cool silver
    iconInactive = Color(0xFF6B7489),
    iconActive = Color(0xFFFFFFFF),
    cardBg = Color(0xFF12151E),           // Elevated 3D dark studio card
    cardBorder = Color(0x1FFFFFFF),       // Subtle rim light border
    surfaceElevated = Color(0xFF1B202E),  // Top pop surface
    shadowColor = Color(0x80000000),      // Deep rich shadow
    accentPrimary = Color(0xFF818CF8),    // Luminous Indigo
    accentSecondary = Color(0xFFA78BFA),  // Soft Neon Violet
    accentSoft = Color(0x26818CF8),       // Translucent Indigo glow
    accentGold = Color(0xFFFBBF24),       // Glowing Score Gold
    accentRose = Color(0xFFFB7185),       // Luminous Rose
    accentEmerald = Color(0xFF34D399),    // Glowing Emerald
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
 * ジャンルに応じた美しいグラデーションペア（ジャケット風アートワーク用）を返す。
 */
fun genreGradientColors(genre: String): Pair<Color, Color> {
    return when {
        genre.contains("J-POP", ignoreCase = true) -> Color(0xFF4F46E5) to Color(0xFF7C3AED)
        genre.contains("ロック") -> Color(0xFFDC2626) to Color(0xFFEA580C)
        genre.contains("バラード") -> Color(0xFF2563EB) to Color(0xFF06B6D4)
        genre.contains("アニソン") || genre.contains("特撮") -> Color(0xFF7C3AED) to Color(0xFFEC4899)
        genre.contains("ボカロ") -> Color(0xFF0891B2) to Color(0xFF10B981)
        genre.contains("K-POP", ignoreCase = true) -> Color(0xFFEC4899) to Color(0xFFF43F5E)
        genre.contains("洋楽") -> Color(0xFFD97706) to Color(0xFFF59E0B)
        genre.contains("ヒップホップ") || genre.contains("レゲエ") -> Color(0xFFEA580C) to Color(0xFFEAB308)
        genre.contains("アイドル") -> Color(0xFFDB2777) to Color(0xFFA855F7)
        genre.contains("VTuber", ignoreCase = true) -> Color(0xFF0284C7) to Color(0xFF6366F1)
        genre.contains("シティポップ") -> Color(0xFF9333EA) to Color(0xFF3B82F6)
        genre.contains("ディズニー") || genre.contains("ジブリ") -> Color(0xFF059669) to Color(0xFF0EA5E9)
        genre.contains("昭和") || genre.contains("演歌") -> Color(0xFFB45309) to Color(0xFFD97706)
        genre.contains("デュエット") -> Color(0xFFE11D48) to Color(0xFF8B5CF6)
        else -> Color(0xFF334155) to Color(0xFF475569)
    }
}

@Composable
fun accentGradientBrush(): Brush {
    return Brush.linearGradient(
        colors = listOf(AccentPrimary, AccentSecondary)
    )
}

// 3D Dimensional Gradient Helpers
@Composable
fun card3dGradient(isDark: Boolean): Brush {
    return if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1A1F2E),
                Color(0xFF11141E)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFF7F9FD)
            )
        )
    }
}

@Composable
fun button3dGradient(isDark: Boolean): Brush {
    return if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF818CF8),
                Color(0xFF6366F1)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF5558F5),
                Color(0xFF4338CA)
            )
        )
    }
}

// Backward compatibility mappings
val MidnightBlack: Color @Composable get() = BgPrimary
val SurfaceDark: Color @Composable get() = CardBg
val SurfaceVariantDark: Color @Composable get() = BgSecondary
val OutlineDark: Color @Composable get() = BorderLight
val NeonCyan: Color @Composable get() = AccentPrimary
val NeonCyanDark: Color @Composable get() = AccentPrimary
val VibrantBlue: Color @Composable get() = AccentPrimary
val VibrantPurple: Color @Composable get() = AccentSecondary
val SuccessGreen: Color @Composable get() = AccentEmerald
val AmberStar: Color @Composable get() = AccentGold
val CoralRed: Color @Composable get() = AccentRose

@Composable
fun KaraLogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.accentPrimary,
            onPrimary = Color.White,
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
            primary = colors.accentPrimary,
            onPrimary = Color.White,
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
