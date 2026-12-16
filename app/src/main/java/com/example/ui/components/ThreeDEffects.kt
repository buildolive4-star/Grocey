package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * GPU-accelerated 3D beveled card with bottom depth extrusion ledge,
 * specular top highlight, and spring-physics press tilt (60fps smooth).
 */
@Composable
fun ThreeDCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    surfaceColor: Color = MaterialTheme.colorScheme.surface,
    ledgeColor: Color = MaterialTheme.colorScheme.outlineVariant,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
    depthDp: Dp = 5.dp,
    tiltDegrees: Float = 4.5f,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.968f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "3d_card_scale"
    )
    val pressTiltX by animateFloatAsState(
        targetValue = if (pressed) tiltDegrees else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "3d_card_tilt_x"
    )
    val pressTranslateY by animateFloatAsState(
        targetValue = if (pressed) 2.5f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "3d_card_press_y"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                rotationX = pressTiltX
                cameraDistance = 14f * density
            }
            .clip(shape)
            .background(ledgeColor)
            .padding(bottom = depthDp)
    ) {
        Surface(
            shape = shape,
            color = surfaceColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = if (pressed) 1.dp else 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = pressTranslateY * density
                }
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onClick
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            Box(
                modifier = Modifier.drawWithContent {
                    drawContent()
                    // Crisp top glass specular highlight for genuine 3D bevel feel
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.16f
                        )
                    )
                },
                content = content
            )
        }
    }
}

/**
 * Zero-recomposition GPU-only floating 3D sticker with smooth vertical levitation
 * and subtle 3D perspective Y/Z sway.
 */
@Composable
fun Floating3DSticker(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    floatAmplitudeDp: Float = 6f,
    swayDegrees: Float = 7f,
    durationMs: Int = 2600
) {
    val infiniteTransition = rememberInfiniteTransition(label = "floating_3d_sticker")
    val phase by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_phase"
    )

    Image(
        painter = painterResource(drawableRes),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier.graphicsLayer {
            translationY = phase * floatAmplitudeDp * density
            rotationY = phase * swayDegrees
            rotationZ = phase * (swayDegrees * 0.35f)
            cameraDistance = 12f * density
        }
    )
}

/**
 * Lightweight animated diagonal glass sheen sweep for hero cards and banners.
 */
@Composable
fun ShimmerGlassOverlay(
    modifier: Modifier = Modifier,
    shimmerAlpha: Float = 0.16f,
    durationMs: Int = 3400
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glass_shimmer")
    val progress by infiniteTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    Box(
        modifier = modifier.drawWithContent {
            drawContent()
            val bandWidth = size.width * 0.42f
            val startX = progress * size.width - bandWidth
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = shimmerAlpha),
                        Color.Transparent
                    ),
                    start = Offset(startX, 0f),
                    end = Offset(startX + bandWidth, size.height)
                )
            )
        }
    )
}

/**
 * Subtle pulsing scale modifier for live badges ("12 MIN EXPRESS", "LIVE").
 */
@Composable
fun rememberPulseScale(minScale: Float = 0.96f, maxScale: Float = 1.04f, durationMs: Int = 1300): Float {
    val transition = rememberInfiniteTransition(label = "pulse_badge")
    val scale by transition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    return scale
}
