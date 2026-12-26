package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FolderIconStyle

/**
 * Crisp 24x24-proportioned volumetric gradient folder icon supporting:
 * - CLASSIC_YELLOW (Xiaomi HyperOS golden layered folder with glossy sheen)
 * - NEON_ORETM (luminous electric cobalt/purple gradient glass folder)
 * - MINIMAL (sleek precision outlined geometric folder)
 */
@Composable
fun VolumetricFolderIcon(
    style: FolderIconStyle,
    accentColor: Color,
    isTrash: Boolean = false,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val backTop: Color
        val backBottom: Color
        val frontTop: Color
        val frontBottom: Color
        val highlight: Color

        when (style) {
            FolderIconStyle.CLASSIC_YELLOW -> {
                if (isTrash) {
                    backTop = Color(0xFFB488F7); backBottom = Color(0xFF7B4CE2)
                    frontTop = Color(0xFFCEADFF); frontBottom = Color(0xFF8C5CF5)
                    highlight = Color.White.copy(alpha = 0.45f)
                } else {
                    backTop = Color(0xFFE0920E); backBottom = Color(0xFFC57900)
                    frontTop = Color(0xFFFFD659); frontBottom = Color(0xFFF5A717)
                    highlight = Color.White.copy(alpha = 0.48f)
                }
            }
            FolderIconStyle.NEON_ORETM -> {
                backTop = accentColor.copy(alpha = 0.9f)
                backBottom = Color(0xFF2B2168)
                frontTop = accentColor
                frontBottom = accentColor.copy(alpha = 0.68f)
                highlight = Color.White.copy(alpha = 0.55f)
            }
            FolderIconStyle.MINIMAL -> {
                val stroke = w * 0.07f
                val path = Path().apply {
                    moveTo(w * 0.12f, h * 0.25f)
                    lineTo(w * 0.40f, h * 0.25f)
                    lineTo(w * 0.50f, h * 0.36f)
                    lineTo(w * 0.88f, h * 0.36f)
                    lineTo(w * 0.88f, h * 0.82f)
                    lineTo(w * 0.12f, h * 0.82f)
                    close()
                }
                drawPath(
                    path = path,
                    color = accentColor.copy(alpha = 0.8f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                return@Canvas
            }
        }

        // Back tab layer
        val backPath = Path().apply {
            moveTo(w * 0.08f, h * 0.24f)
            cubicTo(w * 0.08f, h * 0.18f, w * 0.12f, h * 0.16f, w * 0.17f, h * 0.16f)
            lineTo(w * 0.38f, h * 0.16f)
            cubicTo(w * 0.43f, h * 0.16f, w * 0.46f, h * 0.24f, w * 0.52f, h * 0.24f)
            lineTo(w * 0.84f, h * 0.24f)
            cubicTo(w * 0.89f, h * 0.24f, w * 0.92f, h * 0.28f, w * 0.92f, h * 0.34f)
            lineTo(w * 0.92f, h * 0.78f)
            cubicTo(w * 0.92f, h * 0.84f, w * 0.88f, h * 0.88f, w * 0.82f, h * 0.88f)
            lineTo(w * 0.18f, h * 0.88f)
            cubicTo(w * 0.12f, h * 0.88f, w * 0.08f, h * 0.84f, w * 0.08f, h * 0.78f)
            close()
        }
        drawPath(
            path = backPath,
            brush = Brush.verticalGradient(listOf(backTop, backBottom), startY = h * 0.16f, endY = h * 0.88f),
        )

        // Subtle inner paper sheet peeking out
        drawRoundRect(
            color = Color.White.copy(alpha = 0.78f),
            topLeft = Offset(w * 0.15f, h * 0.27f),
            size = Size(w * 0.70f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )

        // Front volumetric body with diagonal sheen
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(frontTop, frontBottom),
                start = Offset(0f, h * 0.32f),
                end = Offset(w, h * 0.88f),
            ),
            topLeft = Offset(w * 0.06f, h * 0.33f),
            size = Size(w * 0.88f, h * 0.55f),
            cornerRadius = CornerRadius(w * 0.13f, w * 0.13f),
        )

        // Soft glossy rim highlight along top edge of front flap
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(highlight, Color.Transparent)),
            topLeft = Offset(w * 0.11f, h * 0.35f),
            size = Size(w * 0.78f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
    }
}

/**
 * Volumetric gradient category icon badge on a clean 24x24 optical grid with top highlight sheen.
 */
@Composable
fun VolumetricCategoryBadge(
    icon: ImageVector,
    baseColor: Color,
    size: Dp = 36.dp,
    iconSize: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    val topColor = Color(
        red = (baseColor.red + 0.16f).coerceAtMost(1f),
        green = (baseColor.green + 0.16f).coerceAtMost(1f),
        blue = (baseColor.blue + 0.16f).coerceAtMost(1f),
        alpha = 1f,
    )
    val bottomColor = Color(
        red = (baseColor.red * 0.78f).coerceAtLeast(0f),
        green = (baseColor.green * 0.78f).coerceAtLeast(0f),
        blue = (baseColor.blue * 0.78f).coerceAtLeast(0f),
        alpha = 1f,
    )

    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, RoundedCornerShape(size * 0.30f), ambientColor = baseColor.copy(alpha = 0.4f))
            .clip(RoundedCornerShape(size * 0.30f))
            .background(Brush.linearGradient(listOf(topColor, bottomColor))),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle glossy sheen top half
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(width = size, height = size * 0.48f)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)
                    )
                ),
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(iconSize),
        )
    }
}
