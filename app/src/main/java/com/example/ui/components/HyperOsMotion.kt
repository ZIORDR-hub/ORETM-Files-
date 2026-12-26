package com.example.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/** Exact HyperOS / Xiaomi Files deceleration curve */
val HyperOsDecelEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/** Exact HyperOS / Xiaomi Files overshoot spring curve for sliding pill indicator */
val HyperOsSpringEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

/**
 * Tactile 60 FPS GPU-accelerated press scale (active:scale-[0.96] transition-transform 150ms)
 * without triggering layout re-measurement.
 */
@Composable
fun Modifier.hyperOsPressScale(
    pressedScale: Float = 0.96f,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = tween(durationMillis = 150, easing = HyperOsDecelEasing),
        label = "hyperos_press_scale",
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        )
}

/**
 * Standalone GPU scale modifier driven by an external InteractionSource so Material ripples
 * and tactile scale work together seamlessly.
 */
@Composable
fun Modifier.hyperOsScaleForInteraction(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f,
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = tween(durationMillis = 150, easing = HyperOsDecelEasing),
        label = "hyperos_scale_ext",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
