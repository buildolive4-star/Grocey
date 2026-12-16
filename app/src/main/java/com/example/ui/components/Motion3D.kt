package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalQuickKartExtras
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tactile 3D Perspective Card with emerald-tinted soft shadow, glossy specular top edge,
 * and bouncy spring 3D tilt-and-press physics on tap.
 */
@Composable
fun Tactile3DCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    elevation: Dp = 8.dp,
    borderColor: Color = LocalQuickKartExtras.current.cardBorder,
    content: @Composable BoxScope.() -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.962f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "card_3d_scale"
    )
    val rotX by animateFloatAsState(
        targetValue = if (isPressed) 5.5f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "card_3d_rotx"
    )
    val animatedElevation by animateDpAsState(
        targetValue = if (isPressed) 2.dp else elevation,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_3d_elev"
    )

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationX = rotX
                cameraDistance = 14f * density
            }
            .shadow(
                elevation = animatedElevation,
                shape = shape,
                ambientColor = extras.cardShadowAmbient,
                spotColor = extras.cardShadowSpot
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        containerColor,
                        containerColor.copy(alpha = 0.98f)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(extras.glossyRimTop, borderColor)
                ),
                shape = shape
            )
            .then(clickMod),
        content = content
    )
}

/**
 * 3D Claymorphic Icon Medallion with glossy inner specular dome, bottom depth rim,
 * and tinted floating drop shadow.
 */
@Composable
fun Clay3DIconMedallion(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color,
    topColor: Color,
    bottomColor: Color,
    shadowColor: Color = bottomColor,
    size: Dp = 48.dp,
    iconSize: Dp = 23.dp,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.09f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "clay_scale"
    )
    val liftY by animateFloatAsState(
        targetValue = if (isSelected) -4f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "clay_lift"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = liftY
            }
            .shadow(
                elevation = if (isSelected) 10.dp else 5.dp,
                shape = CircleShape,
                ambientColor = shadowColor.copy(alpha = 0.35f),
                spotColor = shadowColor.copy(alpha = 0.45f)
            )
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(topColor, bottomColor),
                    start = Offset(0f, 0f),
                    end = Offset(140f, 160f)
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color.White.copy(alpha = 0.15f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        // Specular top-left gloss crescent
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawOval(
                color = Color.White.copy(alpha = 0.34f),
                topLeft = Offset(this.size.width * 0.18f, this.size.height * 0.08f),
                size = androidx.compose.ui.geometry.Size(this.size.width * 0.56f, this.size.height * 0.28f)
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Continuous glossy light-sweep shimmer modifier for premium 3D pills & promo banners.
 */
fun Modifier.glossyShimmerSweep(
    durationMillis: Int = 2600,
    shimmerAlpha: Float = 0.28f
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer_sweep")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    drawWithContent {
        drawContent()
        val xStart = size.width * progress
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = shimmerAlpha),
                    Color.Transparent
                ),
                start = Offset(xStart - size.width * 0.28f, 0f),
                end = Offset(xStart + size.width * 0.28f, size.height)
            )
        )
    }
}

/**
 * Gentle continuous 3D floating bobbing wrapper for hero illustrations & empty state 3D badges.
 */
@Composable
fun Floating3DBob(
    amplitudeDp: Float = 6f,
    durationMillis: Int = 2400,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "float_3d")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "float_phase"
    )
    val offsetY = sin(phase) * amplitudeDp
    val tiltZ = cos(phase) * 1.4f

    Box(
        modifier = modifier.graphicsLayer {
            translationY = offsetY * density
            rotationZ = tiltZ
            cameraDistance = 12f * density
        },
        content = content
    )
}

/**
 * Subtle animated luminous orbs inside the Emerald Top Header for depth & atmosphere.
 */
@Composable
fun AnimatedLuminousOrbsBackdrop(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "header_orbs")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_drift"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val x1 = w * 0.82f + cos(drift) * 28f
        val y1 = h * 0.20f + sin(drift) * 18f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x5580FF9E), Color.Transparent),
                center = Offset(x1, y1),
                radius = w * 0.38f
            ),
            radius = w * 0.38f,
            center = Offset(x1, y1)
        )

        val x2 = w * 0.14f + sin(drift * 0.8f) * 24f
        val y2 = h * 0.78f + cos(drift * 0.8f) * 16f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x40FFD54F), Color.Transparent),
                center = Offset(x2, y2),
                radius = w * 0.32f
            ),
            radius = w * 0.32f,
            center = Offset(x2, y2)
        )
    }
}

/**
 * Soft pulsing scale animation for lightning delivery badges & live tracking indicators.
 */
fun Modifier.gentlePulseScale(minScale: Float = 0.96f, maxScale: Float = 1.05f): Modifier = composed {
    val infinite = rememberInfiniteTransition(label = "pulse_scale")
    val s by infinite.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_val"
    )
    graphicsLayer {
        scaleX = s
        scaleY = s
    }
}
