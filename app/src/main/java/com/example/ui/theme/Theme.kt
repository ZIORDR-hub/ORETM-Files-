package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AppThemeMode(val id: String, val previewBg: Color, val previewCard: Color) {
    GRAPHITE("graphite", GraphiteBg, GraphiteSurface),
    XIAOMI_DARK("xiaomi_dark", XiaomiBg, XiaomiSurface),
    PROTON_PURPLE("proton_purple", ProtonBg, ProtonSurface),
    OBSIDIAN("obsidian", DarkBackground, DarkSurface),
    MIDNIGHT_BLUE("midnight_blue", MidnightBg, MidnightSurface),
    PETRONAS("petronas", PetronasBg, PetronasSurface),
    LIGHT("light", LightBackground, LightSurface),
    PAPER_WHITE("paper_white", PaperBg, PaperSurface),
    CUSTOM("custom", Color(0xFF1E222B), Color(0xFF282D38)),
}

enum class FolderIconStyle(val id: String) {
    CLASSIC_YELLOW("classic_yellow"),
    NEON_ORETM("neon_oretm"),
    MINIMAL("minimal"),
}

enum class AccentColorOption(val id: String, val color: Color) {
    CORNFLOWER("cornflower", GraphiteCornflower),
    PROTON_PURPLE("purple", Color(0xFF7C65FF)),
    ORETM_COBALT("cobalt", Color(0xFF2B7BFF)),
    PETRONAS_TEAL("teal", Color(0xFF00D2BE)),
    EMERALD("emerald", Color(0xFF10B981)),
    XIAOMI_AMBER("amber", Color(0xFFF5B82E)),
    SUNSET_ORANGE("orange", Color(0xFFFF6B35)),
    CORAL_ROSE("rose", Color(0xFFF04452)),
    NEON_PINK("pink", Color(0xFFEC4899)),
    CYAN_PULSE("cyan", Color(0xFF06B6D4)),
    ROYAL_INDIGO("indigo", Color(0xFF6366F1)),
}

enum class FontScaleOption(val id: String, val scale: Float) {
    COMPACT("compact", 0.92f),
    NORMAL("normal", 1.0f),
    LARGE("large", 1.12f),
}

// Smooth 60 FPS cubic-bezier motion curves inspired by Proton & HyperOS
val OretmMotionEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
val OretmBouncyEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

data class OretmExtendedColors(
    val subtleBorder: Color,
    val cardElevated: Color,
    val sectionHeaderPurple: Color,
    val folderIconStyle: FolderIconStyle,
    val floatingPillBg: Color,
    val isDark: Boolean,
    val textPrimary: Color,
    val textSecondary: Color,
)

val LocalOretmColors = staticCompositionLocalOf {
    OretmExtendedColors(
        subtleBorder = GraphiteOutline,
        cardElevated = GraphiteSurfaceVariant,
        sectionHeaderPurple = GraphiteSky,
        folderIconStyle = FolderIconStyle.CLASSIC_YELLOW,
        floatingPillBg = Color(0xF2282D38),
        isDark = true,
        textPrimary = Color.White,
        textSecondary = Color(0xFFCBD5E1),
    )
}

val OretmShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

private fun scaledTypography(scale: Float): Typography {
    if (scale == 1.0f) return OretmTypography
    return Typography(
        displayLarge = OretmTypography.displayLarge.copy(fontSize = OretmTypography.displayLarge.fontSize * scale),
        displaySmall = OretmTypography.displaySmall.copy(fontSize = OretmTypography.displaySmall.fontSize * scale),
        headlineMedium = OretmTypography.headlineMedium.copy(fontSize = OretmTypography.headlineMedium.fontSize * scale),
        headlineSmall = OretmTypography.headlineSmall.copy(fontSize = OretmTypography.headlineSmall.fontSize * scale),
        titleLarge = OretmTypography.titleLarge.copy(fontSize = OretmTypography.titleLarge.fontSize * scale),
        titleMedium = OretmTypography.titleMedium.copy(fontSize = OretmTypography.titleMedium.fontSize * scale),
        titleSmall = OretmTypography.titleSmall.copy(fontSize = OretmTypography.titleSmall.fontSize * scale),
        bodyLarge = OretmTypography.bodyLarge.copy(fontSize = OretmTypography.bodyLarge.fontSize * scale),
        bodyMedium = OretmTypography.bodyMedium.copy(fontSize = OretmTypography.bodyMedium.fontSize * scale),
        bodySmall = OretmTypography.bodySmall.copy(fontSize = OretmTypography.bodySmall.fontSize * scale),
        labelLarge = OretmTypography.labelLarge.copy(fontSize = OretmTypography.labelLarge.fontSize * scale),
        labelMedium = OretmTypography.labelMedium.copy(fontSize = OretmTypography.labelMedium.fontSize * scale),
        labelSmall = OretmTypography.labelSmall.copy(fontSize = OretmTypography.labelSmall.fontSize * scale),
    )
}

@Composable
fun OretmTheme(
    themeMode: AppThemeMode = AppThemeMode.GRAPHITE,
    accentOption: AccentColorOption = AccentColorOption.CORNFLOWER,
    customAccentArgb: Long? = null,
    customBgArgb: Long? = null,
    folderIconStyle: FolderIconStyle = FolderIconStyle.CLASSIC_YELLOW,
    fontScale: FontScaleOption = FontScaleOption.NORMAL,
    content: @Composable () -> Unit,
) {
    val accent = customAccentArgb?.let { Color(it.toInt()) } ?: accentOption.color
    val onAccent = autoContrastOn(accent)

    val customBg = customBgArgb?.let { Color(it.toInt()) } ?: Color(0xFF101928)
    val customIsDark = customBg.luminance() < 0.45f
    val customSurface = if (customIsDark) blendColors(customBg, Color.White, 0.08f) else blendColors(customBg, Color(0xFF0F172A), 0.03f)
    val customSurfaceVariant = if (customIsDark) blendColors(customBg, Color.White, 0.14f) else blendColors(customBg, Color(0xFF0F172A), 0.07f)
    val customOutline = if (customIsDark) blendColors(customBg, Color.White, 0.22f) else blendColors(customBg, Color(0xFF0F172A), 0.14f)
    val customOnText = if (customIsDark) Color.White else Color(0xFF0F172A)
    val customOnTextSub = if (customIsDark) Color(0xFFCBD5E1) else Color(0xFF475569)

    val isDark = when (themeMode) {
        AppThemeMode.LIGHT, AppThemeMode.PAPER_WHITE -> false
        AppThemeMode.CUSTOM -> customIsDark
        else -> true
    }

    val colorScheme = when (themeMode) {
        AppThemeMode.GRAPHITE -> darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.24f),
            onPrimaryContainer = Color.White,
            secondary = GraphiteSky,
            onSecondary = Color(0xFF0B192C),
            secondaryContainer = Color(0xFF1F3654),
            onSecondaryContainer = Color(0xFFE0F2FE),
            tertiary = ProtonGreenLock,
            background = GraphiteBg,
            onBackground = GraphiteOnSurface,
            surface = GraphiteSurface,
            onSurface = GraphiteOnSurface,
            surfaceVariant = GraphiteSurfaceVariant,
            onSurfaceVariant = GraphiteOnSurfaceVariant,
            outline = GraphiteOutline,
            error = DangerColor,
        )
        AppThemeMode.XIAOMI_DARK -> darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.22f),
            onPrimaryContainer = Color.White,
            secondary = ProtonGreenLock,
            onSecondary = Color(0xFF00281C),
            secondaryContainer = Color(0xFF0E2F26),
            onSecondaryContainer = Color(0xFF9AFCD9),
            background = XiaomiBg,
            onBackground = XiaomiOnSurface,
            surface = XiaomiSurface,
            onSurface = XiaomiOnSurface,
            surfaceVariant = XiaomiSurfaceVariant,
            onSurfaceVariant = XiaomiOnSurfaceVariant,
            outline = XiaomiOutline,
            error = DangerColor,
        )
        AppThemeMode.PROTON_PURPLE -> darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.25f),
            onPrimaryContainer = Color.White,
            secondary = ProtonGreenLock,
            onSecondary = Color(0xFF00261A),
            secondaryContainer = Color(0xFF0B3027),
            onSecondaryContainer = Color(0xFFA0FCDF),
            background = ProtonBg,
            onBackground = Color.White,
            surface = ProtonSurface,
            onSurface = Color.White,
            surfaceVariant = ProtonSurfaceVariant,
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = ProtonOutline,
            error = DangerColor,
        )
        AppThemeMode.OBSIDIAN -> darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.22f),
            onPrimaryContainer = Color.White,
            secondary = ProtonGreenLock,
            onSecondary = Color(0xFF00261A),
            secondaryContainer = Color(0xFF0A332A),
            onSecondaryContainer = Color(0xFFB3FCE5),
            background = DarkBackground,
            onBackground = DarkOnSurface,
            surface = DarkSurface,
            onSurface = DarkOnSurface,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkOnSurfaceVariant,
            outline = DarkOutline,
            error = DangerColor,
        )
        AppThemeMode.MIDNIGHT_BLUE -> darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.24f),
            onPrimaryContainer = Color.White,
            secondary = ProtonGreenLock,
            onSecondary = Color(0xFF00261A),
            secondaryContainer = Color(0xFF0A2E2B),
            onSecondaryContainer = Color(0xFFA6FCE4),
            background = MidnightBg,
            onBackground = MidnightOnSurface,
            surface = MidnightSurface,
            onSurface = MidnightOnSurface,
            surfaceVariant = MidnightSurfaceVariant,
            onSurfaceVariant = MidnightOnSurfaceVariant,
            outline = MidnightOutline,
            error = DangerColor,
        )
        AppThemeMode.PETRONAS -> darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.22f),
            onPrimaryContainer = Color.White,
            secondary = PetronasPrimary,
            onSecondary = Color(0xFF00261A),
            secondaryContainer = Color(0xFF0D2E2B),
            onSecondaryContainer = Color(0xFFB4FDE9),
            background = PetronasBg,
            onBackground = PetronasOnSurface,
            surface = PetronasSurface,
            onSurface = PetronasOnSurface,
            surfaceVariant = PetronasSurfaceVariant,
            onSurfaceVariant = PetronasOnSurfaceVariant,
            outline = PetronasOutline,
            error = DangerColor,
        )
        AppThemeMode.LIGHT -> lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.14f),
            onPrimaryContainer = Color(0xFF0F172A),
            secondary = Color(0xFF0B9E75),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFD2F7EB),
            onSecondaryContainer = Color(0xFF033D2C),
            background = LightBackground,
            onBackground = LightOnSurface,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightOnSurfaceVariant,
            outline = LightOutline,
            error = DangerColor,
        )
        AppThemeMode.PAPER_WHITE -> lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.12f),
            onPrimaryContainer = Color(0xFF0B0F19),
            secondary = Color(0xFF0B9E75),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFD2F7EB),
            onSecondaryContainer = Color(0xFF033D2C),
            background = PaperBg,
            onBackground = PaperOnSurface,
            surface = PaperSurface,
            onSurface = PaperOnSurface,
            surfaceVariant = PaperSurfaceVariant,
            onSurfaceVariant = PaperOnSurfaceVariant,
            outline = PaperOutline,
            error = DangerColor,
        )
        AppThemeMode.CUSTOM -> if (customIsDark) {
            darkColorScheme(
                primary = accent,
                onPrimary = onAccent,
                primaryContainer = accent.copy(alpha = 0.24f),
                onPrimaryContainer = Color.White,
                secondary = ProtonGreenLock,
                onSecondary = Color(0xFF00261A),
                secondaryContainer = Color(0xFF0B3027),
                onSecondaryContainer = Color(0xFFA0FCDF),
                background = customBg,
                onBackground = customOnText,
                surface = customSurface,
                onSurface = customOnText,
                surfaceVariant = customSurfaceVariant,
                onSurfaceVariant = customOnTextSub,
                outline = customOutline,
                error = DangerColor,
            )
        } else {
            lightColorScheme(
                primary = accent,
                onPrimary = onAccent,
                primaryContainer = accent.copy(alpha = 0.14f),
                onPrimaryContainer = Color(0xFF0F172A),
                secondary = Color(0xFF0B9E75),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD2F7EB),
                onSecondaryContainer = Color(0xFF033D2C),
                background = customBg,
                onBackground = customOnText,
                surface = customSurface,
                onSurface = customOnText,
                surfaceVariant = customSurfaceVariant,
                onSurfaceVariant = customOnTextSub,
                outline = customOutline,
                error = DangerColor,
            )
        }
    }

    val extColors = when (themeMode) {
        AppThemeMode.GRAPHITE -> OretmExtendedColors(
            subtleBorder = GraphiteOutline,
            cardElevated = GraphiteSurfaceVariant,
            sectionHeaderPurple = GraphiteSky,
            folderIconStyle = folderIconStyle,
            floatingPillBg = Color(0xF5282D38),
            isDark = true,
            textPrimary = Color.White,
            textSecondary = Color(0xFFCBD5E1),
        )
        AppThemeMode.XIAOMI_DARK -> OretmExtendedColors(
            subtleBorder = XiaomiOutline.copy(alpha = 0.6f),
            cardElevated = XiaomiSurfaceVariant,
            sectionHeaderPurple = accent,
            folderIconStyle = folderIconStyle,
            floatingPillBg = Color(0xF01C1D22),
            isDark = true,
            textPrimary = Color.White,
            textSecondary = Color(0xFFCBD5E1),
        )
        AppThemeMode.PROTON_PURPLE -> OretmExtendedColors(
            subtleBorder = ProtonOutline.copy(alpha = 0.65f),
            cardElevated = ProtonSurfaceVariant,
            sectionHeaderPurple = accent,
            folderIconStyle = folderIconStyle,
            floatingPillBg = Color(0xF0241D34),
            isDark = true,
            textPrimary = Color.White,
            textSecondary = Color(0xFFCBD5E1),
        )
        AppThemeMode.OBSIDIAN -> OretmExtendedColors(
            subtleBorder = DarkOutline.copy(alpha = 0.65f),
            cardElevated = DarkSurfaceContainerHigh,
            sectionHeaderPurple = accent,
            folderIconStyle = folderIconStyle,
            floatingPillBg = Color(0xF019202B),
            isDark = true,
            textPrimary = Color.White,
            textSecondary = Color(0xFFCBD5E1),
        )
        AppThemeMode.MIDNIGHT_BLUE -> OretmExtendedColors(
            subtleBorder = MidnightOutline.copy(alpha = 0.7f),
            cardElevated = MidnightSurfaceVariant,
            sectionHeaderPurple = accent,
            folderIconStyle = folderIconStyle,
            floatingPillBg = Color(0xF0101E3A),
            isDark = true,
            textPrimary = Color.White,
            textSecondary = Color(0xFFCBD5E1),
        )
        AppThemeMode.PETRONAS -> OretmExtendedColors(
            subtleBorder = PetronasOutline,
            cardElevated = PetronasSurfaceVariant,
            sectionHeaderPurple = accent,
            folderIconStyle = folderIconStyle,
            floatingPillBg = Color(0xF00B2224),
            isDark = true,
            textPrimary = Color.White,
            textSecondary = Color(0xFFB6E3DE),
        )
        AppThemeMode.LIGHT -> OretmExtendedColors(
            subtleBorder = LightOutline,
            cardElevated = LightSurfaceVariant,
            sectionHeaderPurple = accent,
            folderIconStyle = folderIconStyle,
            floatingPillBg = Color(0xF6FFFFFF),
            isDark = false,
            textPrimary = LightOnSurface,
            textSecondary = LightOnSurfaceVariant,
        )
        AppThemeMode.PAPER_WHITE -> OretmExtendedColors(
            subtleBorder = PaperOutline,
            cardElevated = PaperSurfaceVariant,
            sectionHeaderPurple = accent,
            folderIconStyle = folderIconStyle,
            floatingPillBg = Color(0xF6FFFFFF),
            isDark = false,
            textPrimary = PaperOnSurface,
            textSecondary = PaperOnSurfaceVariant,
        )
        AppThemeMode.CUSTOM -> OretmExtendedColors(
            subtleBorder = customOutline.copy(alpha = 0.7f),
            cardElevated = customSurfaceVariant,
            sectionHeaderPurple = accent,
            folderIconStyle = folderIconStyle,
            floatingPillBg = customSurface.copy(alpha = 0.94f),
            isDark = customIsDark,
            textPrimary = customOnText,
            textSecondary = customOnTextSub,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(LocalOretmColors provides extColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = scaledTypography(fontScale.scale),
            shapes = OretmShapes,
            content = content,
        )
    }
}
