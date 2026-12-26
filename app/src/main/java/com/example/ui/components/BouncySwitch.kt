package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.OretmBouncyEasing

/**
 * Physical HyperOS-inspired Switch with cubic-bezier(0.34, 1.56, 0.64, 1) overshoot thumb slide,
 * elastic horizontal stretch on press, and crisp haptic feedback.
 */
@Composable
fun OretmBouncySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptic = LocalHapticFeedback.current
    val extColors = LocalOretmColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            checked -> MaterialTheme.colorScheme.primary
            extColors.isDark -> Color(0xFF393B44)
            else -> Color(0xFFCBD5E1)
        },
        animationSpec = tween(220),
        label = "switch_track",
    )

    val thumbOffsetX by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        animationSpec = tween(durationMillis = 250, easing = OretmBouncyEasing),
        label = "switch_offset",
    )

    val thumbWidth by animateDpAsState(
        targetValue = if (pressed) 28.dp else 24.dp,
        animationSpec = tween(durationMillis = 160, easing = OretmBouncyEasing),
        label = "switch_width",
    )

    val thumbScaleY by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "switch_scale_y",
    )

    val trackBorder = if (checked) Color.Transparent else extColors.subtleBorder.copy(alpha = 0.5f)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .width(52.dp)
            .height(30.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(trackColor)
            .border(1.dp, trackBorder, RoundedCornerShape(15.dp))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val adjustedOffset = if (checked && pressed) thumbOffsetX - 4.dp else thumbOffsetX
        Box(
            modifier = Modifier
                .offset(x = adjustedOffset)
                .size(width = thumbWidth, height = 24.dp)
                .graphicsLayer { scaleY = thumbScaleY }
                .shadow(
                    elevation = if (checked) 4.dp else 2.dp,
                    shape = CircleShape,
                    ambientColor = if (checked) MaterialTheme.colorScheme.primary else Color.Black,
                    spotColor = if (checked) MaterialTheme.colorScheme.primary else Color.Black,
                )
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}
