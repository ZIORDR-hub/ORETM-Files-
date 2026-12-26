package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Volumetric 3D digital shield with padlock and animated neon purple-emerald glow
 * rendered cleanly on a fully transparent background so it blends seamlessly with ALL 8 themes.
 */
@Composable
fun VaultShield3D(
    modifier: Modifier = Modifier,
    size: Dp = 152.dp,
) {
    val infinite = rememberInfiniteTransition(label = "vault_shield_glow")
    val pulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_pulse",
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        val purpleNeon = Color(0xFF8B5CF6)
        val emeraldNeon = Color(0xFF10B981)
        val cyanRim = Color(0xFF34D399)

        // Ambient transparent purple-emerald neon halo (no white box!)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    purpleNeon.copy(alpha = 0.42f * pulse),
                    emeraldNeon.copy(alpha = 0.18f * pulse),
                    Color.Transparent,
                ),
                center = Offset(cx - w * 0.08f, cy - h * 0.04f),
                radius = w * 0.56f,
            ),
            radius = w * 0.56f,
            center = Offset(cx, cy),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    emeraldNeon.copy(alpha = 0.34f * pulse),
                    Color.Transparent,
                ),
                center = Offset(cx + w * 0.14f, cy + h * 0.14f),
                radius = w * 0.42f,
            ),
            radius = w * 0.42f,
            center = Offset(cx + w * 0.10f, cy + h * 0.10f),
        )

        // Outer volumetric orbital ring
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    purpleNeon.copy(alpha = 0.65f),
                    emeraldNeon.copy(alpha = 0.75f),
                    Color.Transparent,
                    purpleNeon.copy(alpha = 0.65f),
                )
            ),
            radius = w * 0.41f,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.012f, cap = StrokeCap.Round),
        )

        // Build Shield silhouette path
        fun buildShield(insetFactor: Float): Path {
            val topY = h * (0.14f + insetFactor)
            val shoulderY = h * (0.24f + insetFactor * 0.8f)
            val sideX = w * (0.21f + insetFactor)
            val midY = h * 0.53f
            val tipY = h * (0.87f - insetFactor * 1.1f)
            return Path().apply {
                moveTo(cx, topY)
                quadraticTo(cx + w * 0.16f, topY + h * 0.05f, w - sideX, shoulderY)
                lineTo(w - sideX, midY)
                cubicTo(w - sideX, h * 0.70f, cx + w * 0.12f, tipY - h * 0.05f, cx, tipY)
                cubicTo(cx - w * 0.12f, tipY - h * 0.05f, sideX, h * 0.70f, sideX, midY)
                lineTo(sideX, shoulderY)
                quadraticTo(cx - w * 0.16f, topY + h * 0.05f, cx, topY)
                close()
            }
        }

        val outerShield = buildShield(0f)
        val innerShield = buildShield(0.038f)

        // 3D metallic dark glass fill
        drawPath(
            path = outerShield,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF4C1D95),
                    Color(0xFF1E1B4B),
                    Color(0xFF064E3B),
                ),
                start = Offset(w * 0.18f, h * 0.12f),
                end = Offset(w * 0.84f, h * 0.86f),
            ),
        )

        // Glossy specular bevel highlight on left half
        val leftHalf = Path().apply {
            moveTo(cx, h * 0.15f)
            lineTo(cx, h * 0.86f)
            cubicTo(cx - w * 0.11f, h * 0.81f, w * 0.22f, h * 0.69f, w * 0.22f, h * 0.53f)
            lineTo(w * 0.22f, h * 0.25f)
            quadraticTo(cx - w * 0.14f, h * 0.20f, cx, h * 0.15f)
            close()
        }
        drawPath(
            path = leftHalf,
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                start = Offset(w * 0.2f, h * 0.15f),
                end = Offset(cx, h * 0.75f),
            ),
        )

        // Outer neon edge rim
        drawPath(
            path = outerShield,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFC4B5FD), purpleNeon, cyanRim, emeraldNeon),
                start = Offset(w * 0.2f, h * 0.14f),
                end = Offset(w * 0.8f, h * 0.86f),
            ),
            style = Stroke(width = w * 0.022f),
        )

        // Subtle recessed inner rim
        drawPath(
            path = innerShield,
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.22f), emeraldNeon.copy(alpha = 0.35f)),
                start = Offset(cx, h * 0.18f),
                end = Offset(cx, h * 0.82f),
            ),
            style = Stroke(width = w * 0.008f),
        )

        // 3D Padlock Shackle
        val shackleW = w * 0.19f
        val shackleH = h * 0.17f
        val shackleLeft = cx - shackleW / 2f
        val shackleTop = h * 0.33f
        drawArc(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFE9D5FF), cyanRim),
                start = Offset(shackleLeft, shackleTop),
                end = Offset(shackleLeft + shackleW, shackleTop + shackleH),
            ),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(shackleLeft, shackleTop),
            size = Size(shackleW, shackleH),
            style = Stroke(width = w * 0.036f, cap = StrokeCap.Round),
        )
        drawLine(
            color = Color(0xFFD8B4FE),
            start = Offset(shackleLeft, shackleTop + shackleH / 2f),
            end = Offset(shackleLeft, h * 0.49f),
            strokeWidth = w * 0.036f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = cyanRim,
            start = Offset(shackleLeft + shackleW, shackleTop + shackleH / 2f),
            end = Offset(shackleLeft + shackleW, h * 0.49f),
            strokeWidth = w * 0.036f,
            cap = StrokeCap.Round,
        )

        // 3D Padlock Body
        val lockW = w * 0.31f
        val lockH = h * 0.23f
        val lockLeft = cx - lockW / 2f
        val lockTop = h * 0.46f
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF5F3FF), Color(0xFFC4B5FD), Color(0xFF6EE7B7)),
                start = Offset(lockLeft, lockTop),
                end = Offset(lockLeft + lockW, lockTop + lockH),
            ),
            topLeft = Offset(lockLeft, lockTop),
            size = Size(lockW, lockH),
            cornerRadius = CornerRadius(w * 0.048f, w * 0.048f),
        )
        // Subtle bevel highlight inside padlock
        drawRoundRect(
            color = Color.White.copy(alpha = 0.4f),
            topLeft = Offset(lockLeft + w * 0.015f, lockTop + h * 0.012f),
            size = Size(lockW - w * 0.03f, lockH * 0.42f),
            cornerRadius = CornerRadius(w * 0.034f, w * 0.034f),
        )

        // Glowing keyhole
        drawCircle(
            color = Color(0xFF1E1B4B),
            radius = w * 0.032f,
            center = Offset(cx, lockTop + lockH * 0.42f),
        )
        drawRoundRect(
            color = Color(0xFF1E1B4B),
            topLeft = Offset(cx - w * 0.016f, lockTop + lockH * 0.42f),
            size = Size(w * 0.032f, lockH * 0.30f),
            cornerRadius = CornerRadius(w * 0.014f, w * 0.014f),
        )
    }
}
