package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// 0. ORETM Graphite Matte (New Default Ecosystem Theme)
val GraphiteBg = Color(0xFF1E222B)
val GraphiteSurface = Color(0xFF282D38)
val GraphiteSurfaceVariant = Color(0xFF313744)
val GraphiteOutline = Color(0x1FFFFFFF) // border-white/12
val GraphiteOnSurface = Color(0xFFFFFFFF)
val GraphiteOnSurfaceVariant = Color(0xFFCBD5E1)
val GraphiteCornflower = Color(0xFF5B8DEF)
val GraphiteSky = Color(0xFF7DD3FC)

// 1. Xiaomi Pure Black (AMOLED)
val XiaomiBg = Color(0xFF000000)
val XiaomiSurface = Color(0xFF141518)
val XiaomiSurfaceVariant = Color(0xFF1F2127)
val XiaomiOutline = Color(0xFF2C2F38)
val XiaomiOnSurface = Color(0xFFFFFFFF)
val XiaomiOnSurfaceVariant = Color(0xFFCBD5E1)

// 2. Proton Deep Purple
val ProtonBg = Color(0xFF13101B)
val ProtonSurface = Color(0xFF1E192A)
val ProtonSurfaceVariant = Color(0xFF2A233A)
val ProtonOutline = Color(0xFF3E3556)
val ProtonPurplePrimary = Color(0xFF7C65FF)
val ProtonPurpleHeading = Color(0xFFA78BFA)
val ProtonGreenLock = Color(0xFF19D39D)

// 3. Obsidian Slate
val DarkBackground = Color(0xFF0D1117)
val DarkSurface = Color(0xFF161B24)
val DarkSurfaceVariant = Color(0xFF1F2734)
val DarkSurfaceContainerHigh = Color(0xFF283244)
val DarkOutline = Color(0xFF313D52)
val DarkOutlineSubtle = Color(0xFF1F2837)
val DarkOnSurface = Color(0xFFFFFFFF)
val DarkOnSurfaceVariant = Color(0xFFCBD5E1)

// 4. Midnight Blue
val MidnightBg = Color(0xFF060E1F)
val MidnightSurface = Color(0xFF0F1B33)
val MidnightSurfaceVariant = Color(0xFF172747)
val MidnightOutline = Color(0xFF253B66)
val MidnightOnSurface = Color(0xFFFFFFFF)
val MidnightOnSurfaceVariant = Color(0xFFCBD5E1)

// 5. Emerald Malaysia (Petronas Edition)
val PetronasBg = Color(0xFF040E0F)
val PetronasSurface = Color(0xFF0A1D1F)
val PetronasSurfaceVariant = Color(0xFF112C2F)
val PetronasOutline = Color(0xFF1B4549)
val PetronasPrimary = Color(0xFF00D2BE)
val PetronasOnSurface = Color(0xFFFFFFFF)
val PetronasOnSurfaceVariant = Color(0xFFB6E3DE)

// 6. Nordic Light
val LightBackground = Color(0xFFF1F5F9)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE2E8F0)
val LightOutline = Color(0xFFCBD5E1)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)

// 7. Paper White
val PaperBg = Color(0xFFFFFFFF)
val PaperSurface = Color(0xFFF8FAFC)
val PaperSurfaceVariant = Color(0xFFF1F5F9)
val PaperOutline = Color(0xFFE2E8F0)
val PaperOnSurface = Color(0xFF0B0F19)
val PaperOnSurfaceVariant = Color(0xFF475569)

// Xiaomi Files Category Capsule Badge Colors
val BadgeDocsYellow = Color(0xFFF7C314)
val BadgeImagesIndigo = Color(0xFF7C63FF)
val BadgeVideoViolet = Color(0xFF6B53F5)
val BadgeMusicRed = Color(0xFFF04452)
val BadgeArchivesBlue = Color(0xFF2481FF)
val BadgeApkGreen = Color(0xFF21C55D)
val BadgeCameraGray = Color(0xFF8E9AA8)
val BadgeScreenPurple = Color(0xFF7C65FF)
val BadgeRecorderDark = Color(0xFF23252A)

// Classic Xiaomi Golden Folder Yellow
val XiaomiFolderYellow = Color(0xFFF7B928)

// Semantic Colors
val CatImageColor = BadgeImagesIndigo
val CatVideoColor = BadgeVideoViolet
val CatAudioColor = BadgeMusicRed
val CatDocColor = BadgeDocsYellow
val CatApkColor = BadgeApkGreen
val CatArchiveColor = BadgeArchivesBlue
val CatDownloadColor = Color(0xFF06B6D4)
val CatRecentColor = Color(0xFFEC4899)
val CatFolderColor = XiaomiFolderYellow
val DangerColor = Color(0xFFEF4444)
val SuccessColor = Color(0xFF19D39D)
val WarningColor = Color(0xFFF59E0B)

/** Computes crisp, accessible text color against any background/accent color. */
fun autoContrastOn(background: Color): Color {
    return if (background.luminance() > 0.42f) Color(0xFF0B0F19) else Color(0xFFFFFFFF)
}

fun blendColors(base: Color, overlay: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
        red = base.red + (overlay.red - base.red) * t,
        green = base.green + (overlay.green - base.green) * t,
        blue = base.blue + (overlay.blue - base.blue) * t,
        alpha = 1f,
    )
}
