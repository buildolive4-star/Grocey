package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalQuickKartExtras
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Live 4D Spatial State combining real Android hardware gravity/accelerometer tilt
 * with a gentle 4th-dimension harmonic time wave so every depth layer and holographic
 * light reflection stays fluid and alive on both phones and emulators.
 */
@Immutable
data class Spatial4DState(
    val tiltX: Float = 0f, // -1f..1f left-right
    val tiltY: Float = 0f, // -1f..1f up-down
    val timePhase: Float = 0f // 0..2*PI continuous 4th-dimension wave
)

val LocalSpatial4D = staticCompositionLocalOf { Spatial4DState() }

@Composable
fun ProvideSpatial4D(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var rawSensorX by remember { mutableFloatStateOf(0f) }
    var rawSensorY by remember { mutableFloatStateOf(0f) }

    // Real Android Gravity / Accelerometer Sensor (requires zero dangerous permissions)
    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.values.size >= 2) {
                    val normX = (-event.values[0] / 5.5f).coerceIn(-1f, 1f)
                    val normY = ((event.values[1] - 4.0f) / 5.5f).coerceIn(-1f, 1f)
                    // Smooth low-pass filter for buttery motion
                    rawSensorX = rawSensorX * 0.84f + normX * 0.16f
                    rawSensorY = rawSensorY * 0.84f + normY * 0.16f
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (sensor != null) {
            sensorManager?.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    // Continuous 4th-dimension ambient harmonic time wave
    val infinite = rememberInfiniteTransition(label = "spatial_4d_time")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "4d_phase"
    )

    val ambientX = sin(phase) * 0.34f
    val ambientY = cos(phase * 0.85f) * 0.26f

    val fusedX = (rawSensorX * 0.82f + ambientX).coerceIn(-1f, 1f)
    val fusedY = (rawSensorY * 0.82f + ambientY).coerceIn(-1f, 1f)

    val state = Spatial4DState(
        tiltX = fusedX,
        tiltY = fusedY,
        timePhase = phase
    )

    CompositionLocalProvider(LocalSpatial4D provides state, content = content)
}

/**
 * 4D Holographic Tactile Card:
 * - Tilts subtly in real-time with device gravity + 4D ambient motion
 * - Projects a dynamic moving pearl-emerald holographic specular reflection across the glass surface
 * - Springs deeper in 3D perspective on press
 */
@Composable
fun Holographic4DCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    elevation: Dp = 9.dp,
    borderColor: Color = LocalQuickKartExtras.current.cardBorder,
    tiltIntensity: Float = 1f,
    shimmerIntensity: Float = 0.22f,
    content: @Composable BoxScope.() -> Unit
) {
    val extras = LocalQuickKartExtras.current
    val spatial = LocalSpatial4D.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.962f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "h4d_scale"
    )
    val pressRotX by animateFloatAsState(
        targetValue = if (isPressed) 6f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "h4d_press_rotx"
    )
    val animatedElevation by animateDpAsState(
        targetValue = if (isPressed) 2.dp else elevation,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "h4d_elev"
    )

    val liveRotY = spatial.tiltX * 5.2f * tiltIntensity
    val liveRotX = (-spatial.tiltY * 4.0f * tiltIntensity) + pressRotX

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
                rotationX = liveRotX
                rotationY = liveRotY
                cameraDistance = 16f * density
            }
            .shadow(
                elevation = animatedElevation,
                shape = shape,
                ambientColor = extras.cardShadowAmbient,
                spotColor = extras.cardShadowSpot
            )
            .clip(shape)
            .background(containerColor)
            .drawWithContent {
                drawContent()
                // Live 4D Specular Holographic Light Sheen shifting with tilt + time
                val lightCenterX = size.width * (0.5f + spatial.tiltX * 0.55f)
                val lightCenterY = size.height * (0.28f + spatial.tiltY * 0.45f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = shimmerIntensity),
                            Color(0xFF9DF7B8).copy(alpha = shimmerIntensity * 0.35f),
                            Color.Transparent
                        ),
                        center = Offset(lightCenterX, lightCenterY),
                        radius = size.maxDimension * 0.72f
                    )
                )
            }
            .border(
                width = 1.25.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        extras.glossyRimTop,
                        borderColor,
                        Color(0xFF8EF0AE).copy(alpha = 0.45f)
                    ),
                    start = Offset(spatial.tiltX * 140f, 0f),
                    end = Offset(300f - spatial.tiltX * 120f, 320f)
                ),
                shape = shape
            )
            .then(clickMod),
        content = content
    )
}

/**
 * 4D Multi-Layer Parallax Atmosphere for the Emerald Header:
 * Translucent depth spheres, caustic emerald light waves, and floating golden particles
 * that shift across 3 distinct Z-planes as the device tilts and time flows.
 */
@Composable
fun Header4DAtmosphere(modifier: Modifier = Modifier) {
    val spatial = LocalSpatial4D.current

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val tx = spatial.tiltX
        val ty = spatial.tiltY
        val p = spatial.timePhase

        // Far plane (slow opposite parallax)
        val orb1X = w * 0.84f - tx * 34f + cos(p) * 18f
        val orb1Y = h * 0.18f - ty * 20f + sin(p) * 14f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x668CFFAE), Color.Transparent),
                center = Offset(orb1X, orb1Y),
                radius = w * 0.44f
            ),
            radius = w * 0.44f,
            center = Offset(orb1X, orb1Y)
        )

        // Mid plane (warm golden sunlight caustic)
        val orb2X = w * 0.16f + tx * 28f + sin(p * 1.2f) * 20f
        val orb2Y = h * 0.76f + ty * 18f + cos(p) * 12f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x52FFE066), Color.Transparent),
                center = Offset(orb2X, orb2Y),
                radius = w * 0.36f
            ),
            radius = w * 0.36f,
            center = Offset(orb2X, orb2Y)
        )

        // Near plane (floating crisp 4D holographic bokeh droplets)
        val particles = listOf(
            Triple(0.28f, 0.24f, 10f),
            Triple(0.68f, 0.62f, 13f),
            Triple(0.50f, 0.14f, 8f),
            Triple(0.88f, 0.74f, 11f)
        )
        particles.forEachIndexed { idx, (fx, fy, r) ->
            val px = w * fx + tx * (24f + idx * 8f) + sin(p + idx * 1.5f) * 12f
            val py = h * fy + ty * (16f + idx * 5f) + cos(p + idx) * 10f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.04f)),
                    center = Offset(px - r * 0.3f, py - r * 0.3f),
                    radius = r * 1.6f
                ),
                radius = r,
                center = Offset(px, py)
            )
        }
    }
}

/**
 * Interactive Touch-Drag + Tilt 4D Inspection Stage for the Product Detail Sheet.
 * Users can drag their finger horizontally/vertically to rotate the product stage in 4D!
 */
@Composable
fun Interactive4DProductStage(
    artKey: ProductArtKey,
    modifier: Modifier = Modifier
) {
    val spatial = LocalSpatial4D.current
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    val smoothDragX by animateFloatAsState(
        targetValue = dragX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "stage_drag_x"
    )
    val smoothDragY by animateFloatAsState(
        targetValue = dragY,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "stage_drag_y"
    )

    val combinedRotY = (spatial.tiltX * 10f + smoothDragX).coerceIn(-22f, 22f)
    val combinedRotX = (-spatial.tiltY * 8f - smoothDragY).coerceIn(-18f, 18f)

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        dragX = 0f
                        dragY = 0f
                    },
                    onDragCancel = {
                        dragX = 0f
                        dragY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragX = (dragX + dragAmount.x * 0.14f).coerceIn(-20f, 20f)
                        dragY = (dragY + dragAmount.y * 0.12f).coerceIn(-16f, 16f)
                    }
                )
            }
            .graphicsLayer {
                rotationY = combinedRotY
                rotationX = combinedRotX
                cameraDistance = 14f * density
            }
    ) {
        ProductStudioArtwork(
            artKey = artKey,
            modifier = Modifier.fillMaxSize(),
            isAnimated = true
        )
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(10.dp),
            color = Color.Black.copy(alpha = 0.45f)
        ) {
            Text(
                text = "4D Interactive · Drag or Tilt to Inspect",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
    }
}
