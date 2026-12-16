package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ProductArtKey {
    ONION, CURRY_LEAVES, TOMATO, POTATO, BROCCOLI, GREEN_CHILI,
    APPLE, MANGO, BANANA, POMEGRANATE,
    DAHI, MILK, PANEER, EGGS,
    BASMATI_RICE, TOOR_DAL, ATTA, MUSTARD_OIL,
    BIRYANI, PIZZA, CHAAT, CAKE,
    COLD_COFFEE, COCONUT_WATER, WELLNESS_KIT, PAIN_BALM
}

@Composable
fun ProductStudioArtwork(
    artKey: ProductArtKey,
    modifier: Modifier = Modifier,
    isAnimated: Boolean = false
) {
    val bgPair = artBackgroundFor(artKey)
    val spatial = LocalSpatial4D.current
    val floatOffset = if (isAnimated) {
        val infinite = rememberInfiniteTransition(label = "prod_float_${artKey.name}")
        val phase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
        sin(phase)
    } else {
        sin(spatial.timePhase) * 0.25f
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color.White, bgPair.first, bgPair.second)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.92f), bgPair.second)
                ),
                shape = RoundedCornerShape(16.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp)
        ) {
            val parallaxX = spatial.tiltX * size.width * 0.055f
            val parallaxY = spatial.tiltY * size.height * 0.045f

            // Top-left luminous 4D specular studio dome reflection (moves opposite to tilt)
            val domeCenter = Offset(
                size.width * 0.28f - parallaxX * 1.8f,
                size.height * 0.18f - parallaxY * 1.6f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.78f), Color.Transparent),
                    center = domeCenter,
                    radius = size.width * 0.54f
                ),
                radius = size.width * 0.54f,
                center = domeCenter
            )

            // 3D floating ceramic pedestal base (mid-back plane)
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.88f),
                        Color(0xFFCCE2D0).copy(alpha = 0.52f)
                    )
                ),
                topLeft = Offset(size.width * 0.14f - parallaxX * 0.35f, size.height * 0.73f),
                size = Size(size.width * 0.72f, size.height * 0.20f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.92f),
                topLeft = Offset(size.width * 0.16f - parallaxX * 0.35f, size.height * 0.74f),
                size = Size(size.width * 0.68f, size.height * 0.15f),
                style = Stroke(width = 1.6f)
            )

            // Dynamic 4D directional contact shadow
            val shadowScale = 1f - (floatOffset * 0.08f)
            val shadowW = size.width * 0.52f * shadowScale
            drawOval(
                color = Color(0xFF0A4D18).copy(alpha = 0.14f * shadowScale),
                topLeft = Offset((size.width - shadowW) / 2f - parallaxX * 0.8f, size.height * 0.77f),
                size = Size(shadowW, size.height * 0.11f)
            )

            // Foreground 4D Subject (shifts forward with tilt + breathes vertically)
            val dy = if (isAnimated) floatOffset * size.height * 0.055f else floatOffset * size.height * 0.02f
            translate(left = parallaxX * 0.75f, top = dy + parallaxY * 0.55f - size.height * 0.03f) {
                when (artKey) {
                    ProductArtKey.ONION -> drawOnions()
                    ProductArtKey.CURRY_LEAVES -> drawCurryLeaves()
                    ProductArtKey.TOMATO -> drawTomatoes()
                    ProductArtKey.POTATO -> drawPotatoes()
                    ProductArtKey.BROCCOLI -> drawBroccoli()
                    ProductArtKey.GREEN_CHILI -> drawGreenChili()
                    ProductArtKey.APPLE -> drawApples()
                    ProductArtKey.MANGO -> drawMangoes()
                    ProductArtKey.BANANA -> drawBananas()
                    ProductArtKey.POMEGRANATE -> drawPomegranate()
                    ProductArtKey.DAHI -> drawDahiPouch()
                    ProductArtKey.MILK -> drawMilkBottle()
                    ProductArtKey.PANEER -> drawPaneerBlocks()
                    ProductArtKey.EGGS -> drawEggs()
                    ProductArtKey.BASMATI_RICE -> drawGrainBag(Color(0xFF1B5E20), Color(0xFFFDF8EC), Color(0xFFD9A32A))
                    ProductArtKey.TOOR_DAL -> drawBowlOfLentils(Color(0xFFF5A623), Color(0xFFFFD166))
                    ProductArtKey.ATTA -> drawGrainBag(Color(0xFF9C4212), Color(0xFFFFF3E0), Color(0xFFE68A2E))
                    ProductArtKey.MUSTARD_OIL -> drawOilBottle()
                    ProductArtKey.BIRYANI -> drawBiryaniHandi()
                    ProductArtKey.PIZZA -> drawPizza()
                    ProductArtKey.CHAAT -> drawChaatPlate()
                    ProductArtKey.CAKE -> drawChocolateCake()
                    ProductArtKey.COLD_COFFEE -> drawColdCoffee()
                    ProductArtKey.COCONUT_WATER -> drawCoconut()
                    ProductArtKey.WELLNESS_KIT -> drawWellnessBox()
                    ProductArtKey.PAIN_BALM -> drawHerbalJar()
                }
            }
        }
    }
}

private fun artBackgroundFor(key: ProductArtKey): Pair<Color, Color> = when (key) {
    ProductArtKey.ONION -> Color(0xFFFDF2F8) to Color(0xFFF3E2ED)
    ProductArtKey.CURRY_LEAVES, ProductArtKey.BROCCOLI, ProductArtKey.GREEN_CHILI, ProductArtKey.COCONUT_WATER ->
        Color(0xFFF1FAF2) to Color(0xFFDFF3E2)
    ProductArtKey.TOMATO, ProductArtKey.APPLE, ProductArtKey.POMEGRANATE ->
        Color(0xFFFFF4F2) to Color(0xFFFCE2DE)
    ProductArtKey.POTATO, ProductArtKey.ATTA, ProductArtKey.TOOR_DAL, ProductArtKey.MUSTARD_OIL, ProductArtKey.MANGO, ProductArtKey.BANANA ->
        Color(0xFFFFFBF0) to Color(0xFFF9EED2)
    ProductArtKey.DAHI, ProductArtKey.MILK, ProductArtKey.PANEER, ProductArtKey.EGGS ->
        Color(0xFFF3F9FF) to Color(0xFFE2EFFA)
    ProductArtKey.BIRYANI, ProductArtKey.PIZZA, ProductArtKey.CHAAT ->
        Color(0xFFFFF6EE) to Color(0xFFFBE3CE)
    ProductArtKey.CAKE, ProductArtKey.COLD_COFFEE ->
        Color(0xFFFAF3EE) to Color(0xFFEFE0D5)
    ProductArtKey.WELLNESS_KIT, ProductArtKey.PAIN_BALM, ProductArtKey.BASMATI_RICE ->
        Color(0xFFF0FAF6) to Color(0xFFD9F2E8)
}

private fun DrawScope.drawSingleOnion(cx: Float, cy: Float, r: Float) {
    val bulb = Path().apply {
        moveTo(cx, cy - r * 1.15f)
        cubicTo(cx + r * 0.45f, cy - r * 0.75f, cx + r * 1.1f, cy - r * 0.1f, cx + r * 0.95f, cy + r * 0.55f)
        cubicTo(cx + r * 0.75f, cy + r * 1.05f, cx - r * 0.75f, cy + r * 1.05f, cx - r * 0.95f, cy + r * 0.55f)
        cubicTo(cx - r * 1.1f, cy - r * 0.1f, cx - r * 0.45f, cy - r * 0.75f, cx, cy - r * 1.15f)
        close()
    }
    drawPath(
        path = bulb,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFD86B9D), Color(0xFF9C295F), Color(0xFF6B143D)),
            center = Offset(cx - r * 0.25f, cy - r * 0.1f),
            radius = r * 1.4f
        )
    )
    // Gloss highlight
    drawOval(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(cx - r * 0.48f, cy - r * 0.25f),
        size = Size(r * 0.34f, r * 0.6f)
    )
}

private fun DrawScope.drawOnions() {
    val w = size.width
    val h = size.height
    val r = minOf(w, h) * 0.22f
    drawSingleOnion(w * 0.50f, h * 0.38f, r * 0.95f)
    drawSingleOnion(w * 0.34f, h * 0.60f, r)
    drawSingleOnion(w * 0.66f, h * 0.60f, r)
}

private fun DrawScope.drawCurryLeaves() {
    val w = size.width
    val h = size.height
    drawLine(
        color = Color(0xFF2E7D32),
        start = Offset(w * 0.18f, h * 0.78f),
        end = Offset(w * 0.82f, h * 0.22f),
        strokeWidth = w * 0.032f,
        cap = StrokeCap.Round
    )
    val pairs = listOf(0.28f, 0.42f, 0.56f, 0.70f)
    pairs.forEachIndexed { idx, t ->
        val bx = w * (0.18f + 0.64f * t)
        val by = h * (0.78f - 0.56f * t)
        val leafLen = minOf(w, h) * (0.24f - idx * 0.02f)
        rotate(degrees = -52f, pivot = Offset(bx, by)) {
            drawOval(
                color = if (idx % 2 == 0) Color(0xFF2E8B32) else Color(0xFF3DA340),
                topLeft = Offset(bx - leafLen * 0.25f, by - leafLen),
                size = Size(leafLen * 0.52f, leafLen)
            )
        }
        rotate(degrees = 42f, pivot = Offset(bx, by)) {
            drawOval(
                color = if (idx % 2 == 0) Color(0xFF1F6E24) else Color(0xFF2B8430),
                topLeft = Offset(bx - leafLen * 0.15f, by - leafLen * 0.12f),
                size = Size(leafLen * 0.52f, leafLen)
            )
        }
    }
    // Tip leaf
    rotate(degrees = -42f, pivot = Offset(w * 0.82f, h * 0.22f)) {
        drawOval(
            color = Color(0xFF43B047),
            topLeft = Offset(w * 0.76f, h * 0.10f),
            size = Size(w * 0.13f, h * 0.22f)
        )
    }
}

private fun DrawScope.drawSingleTomato(cx: Float, cy: Float, r: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF6B52), Color(0xFFE53924), Color(0xFFB71C1C)),
            center = Offset(cx - r * 0.3f, cy - r * 0.3f),
            radius = r * 1.4f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    // Glossy highlight
    drawOval(
        color = Color.White.copy(alpha = 0.35f),
        topLeft = Offset(cx - r * 0.55f, cy - r * 0.5f),
        size = Size(r * 0.35f, r * 0.22f)
    )
    // Green calyx star
    for (angle in listOf(-60f, 0f, 60f, 120f, 180f)) {
        val rad = angle * PI / 180.0
        drawLine(
            color = Color(0xFF2E7D32),
            start = Offset(cx, cy - r * 0.78f),
            end = Offset(cx + (cos(rad) * r * 0.38f).toFloat(), cy - r * 0.78f + (sin(rad) * r * 0.22f).toFloat()),
            strokeWidth = r * 0.14f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawTomatoes() {
    val w = size.width
    val h = size.height
    val r = minOf(w, h) * 0.24f
    drawSingleTomato(w * 0.62f, h * 0.44f, r * 0.92f)
    drawSingleTomato(w * 0.38f, h * 0.58f, r)
}

private fun DrawScope.drawPotatoes() {
    val w = size.width
    val h = size.height
    rotate(-18f, pivot = Offset(w * 0.42f, h * 0.56f)) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFE4BC84), Color(0xFFC08E51), Color(0xFF8C6231)),
                center = Offset(w * 0.36f, h * 0.48f),
                radius = w * 0.42f
            ),
            topLeft = Offset(w * 0.18f, h * 0.40f),
            size = Size(w * 0.48f, h * 0.34f)
        )
    }
    rotate(22f, pivot = Offset(w * 0.65f, h * 0.46f)) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFECC692), Color(0xFFC8985D), Color(0xFF946936)),
                center = Offset(w * 0.58f, h * 0.40f),
                radius = w * 0.38f
            ),
            topLeft = Offset(w * 0.42f, h * 0.30f),
            size = Size(w * 0.44f, h * 0.30f)
        )
    }
}

private fun DrawScope.drawBroccoli() {
    val w = size.width
    val h = size.height
    // Stalk
    drawRoundRect(
        color = Color(0xFF66BB6A),
        topLeft = Offset(w * 0.41f, h * 0.46f),
        size = Size(w * 0.18f, h * 0.35f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    val florets = listOf(
        Triple(0.32f, 0.44f, 0.17f),
        Triple(0.68f, 0.44f, 0.17f),
        Triple(0.50f, 0.30f, 0.21f),
        Triple(0.38f, 0.35f, 0.16f),
        Triple(0.62f, 0.35f, 0.16f),
        Triple(0.50f, 0.44f, 0.16f)
    )
    florets.forEachIndexed { idx, (fx, fy, fr) ->
        drawCircle(
            color = if (idx % 2 == 0) Color(0xFF1B5E20) else Color(0xFF2E7D32),
            radius = minOf(w, h) * fr,
            center = Offset(w * fx, h * fy)
        )
    }
    drawCircle(Color(0xFF43A047), radius = minOf(w, h) * 0.08f, center = Offset(w * 0.46f, h * 0.26f))
}

private fun DrawScope.drawGreenChili() {
    val w = size.width
    val h = size.height
    listOf(0f to -14f, w * 0.16f to 8f, -w * 0.14f to -30f).forEachIndexed { i, (dx, deg) ->
        rotate(deg, pivot = Offset(w * 0.5f + dx, h * 0.52f)) {
            val p = Path().apply {
                moveTo(w * 0.48f + dx, h * 0.22f)
                quadraticTo(w * 0.62f + dx, h * 0.50f, w * 0.44f + dx, h * 0.80f)
                quadraticTo(w * 0.40f + dx, h * 0.52f, w * 0.48f + dx, h * 0.22f)
                close()
            }
            drawPath(p, color = if (i == 0) Color(0xFF2E7D32) else Color(0xFF43A047))
        }
    }
}

private fun DrawScope.drawApples() {
    val w = size.width
    val h = size.height
    val r = minOf(w, h) * 0.26f
    val cx = w * 0.50f
    val cy = h * 0.54f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF6E6B), Color(0xFFD32F2F), Color(0xFF8E0000)),
            center = Offset(cx - r * 0.3f, cy - r * 0.28f),
            radius = r * 1.45f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    drawOval(
        color = Color.White.copy(alpha = 0.30f),
        topLeft = Offset(cx - r * 0.55f, cy - r * 0.45f),
        size = Size(r * 0.30f, r * 0.52f)
    )
    drawLine(
        color = Color(0xFF5D4037),
        start = Offset(cx, cy - r * 0.82f),
        end = Offset(cx + r * 0.12f, cy - r * 1.25f),
        strokeWidth = r * 0.14f,
        cap = StrokeCap.Round
    )
    rotate(28f, pivot = Offset(cx + r * 0.12f, cy - r * 1.05f)) {
        drawOval(
            color = Color(0xFF2E7D32),
            topLeft = Offset(cx + r * 0.08f, cy - r * 1.28f),
            size = Size(r * 0.62f, r * 0.30f)
        )
    }
}

private fun DrawScope.drawMangoes() {
    val w = size.width
    val h = size.height
    rotate(-26f, pivot = Offset(w * 0.52f, h * 0.52f)) {
        drawOval(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF5722), Color(0xFFFFB300), Color(0xFFFFE066)),
                start = Offset(w * 0.25f, h * 0.25f),
                end = Offset(w * 0.75f, h * 0.78f)
            ),
            topLeft = Offset(w * 0.25f, h * 0.26f),
            size = Size(w * 0.50f, h * 0.56f)
        )
    }
    rotate(24f, pivot = Offset(w * 0.58f, h * 0.24f)) {
        drawOval(
            color = Color(0xFF2E7D32),
            topLeft = Offset(w * 0.54f, h * 0.18f),
            size = Size(w * 0.24f, h * 0.10f)
        )
    }
}

private fun DrawScope.drawBananas() {
    val w = size.width
    val h = size.height
    listOf(-12f to Color(0xFFFFD54F), 4f to Color(0xFFFFCA28), 18f to Color(0xFFFBC02D)).forEach { (shift, color) ->
        val p = Path().apply {
            moveTo(w * 0.30f, h * 0.26f + shift * 0.4f)
            quadraticTo(w * 0.78f, h * 0.44f + shift, w * 0.64f, h * 0.76f)
            quadraticTo(w * 0.58f, h * 0.50f + shift, w * 0.26f, h * 0.34f + shift * 0.4f)
            close()
        }
        drawPath(p, color = color)
    }
    drawRoundRect(
        color = Color(0xFF6D4C41),
        topLeft = Offset(w * 0.24f, h * 0.22f),
        size = Size(w * 0.12f, h * 0.12f),
        cornerRadius = CornerRadius(6f, 6f)
    )
}

private fun DrawScope.drawPomegranate() {
    val w = size.width
    val h = size.height
    val r = minOf(w, h) * 0.28f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFEF5350), Color(0xFFC62828), Color(0xFF7B1020)),
            center = Offset(w * 0.42f, h * 0.44f),
            radius = r * 1.4f
        ),
        radius = r,
        center = Offset(w * 0.50f, h * 0.54f)
    )
    // Crown
    val crown = Path().apply {
        moveTo(w * 0.42f, h * 0.28f)
        lineTo(w * 0.45f, h * 0.18f)
        lineTo(w * 0.50f, h * 0.24f)
        lineTo(w * 0.55f, h * 0.18f)
        lineTo(w * 0.58f, h * 0.28f)
        close()
    }
    drawPath(crown, color = Color(0xFFB71C1C))
}

private fun DrawScope.drawDahiPouch() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = Color(0xFFFFFFFF),
        topLeft = Offset(w * 0.22f, h * 0.22f),
        size = Size(w * 0.56f, h * 0.58f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawRoundRect(
        color = Color(0xFFD32F2F),
        topLeft = Offset(w * 0.22f, h * 0.22f),
        size = Size(w * 0.56f, h * 0.22f),
        cornerRadius = CornerRadius(16f, 16f)
    )
    drawCircle(
        color = Color(0xFF0C831F),
        radius = w * 0.045f,
        center = Offset(w * 0.32f, h * 0.54f)
    )
    drawRoundRect(
        color = Color(0xFF1565C0),
        topLeft = Offset(w * 0.34f, h * 0.62f),
        size = Size(w * 0.32f, h * 0.08f),
        cornerRadius = CornerRadius(8f, 8f)
    )
}

private fun DrawScope.drawMilkBottle() {
    val w = size.width
    val h = size.height
    // Bottle neck
    drawRoundRect(
        color = Color(0xFF1E88E5),
        topLeft = Offset(w * 0.39f, h * 0.15f),
        size = Size(w * 0.22f, h * 0.08f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = Color(0xFFFFFFFF),
        topLeft = Offset(w * 0.34f, h * 0.22f),
        size = Size(w * 0.32f, h * 0.60f),
        cornerRadius = CornerRadius(24f, 24f)
    )
    drawRoundRect(
        color = Color(0xFFE3F2FD),
        topLeft = Offset(w * 0.34f, h * 0.44f),
        size = Size(w * 0.32f, h * 0.20f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFF0C831F),
        topLeft = Offset(w * 0.40f, h * 0.50f),
        size = Size(w * 0.20f, h * 0.08f),
        cornerRadius = CornerRadius(6f, 6f)
    )
}

private fun DrawScope.drawPaneerBlocks() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = Color(0xFFFFFDF7),
        topLeft = Offset(w * 0.22f, h * 0.36f),
        size = Size(w * 0.36f, h * 0.36f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = Color(0xFFF6F2E4),
        topLeft = Offset(w * 0.44f, h * 0.44f),
        size = Size(w * 0.34f, h * 0.34f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = Color(0xFFDCE5DC),
        topLeft = Offset(w * 0.44f, h * 0.44f),
        size = Size(w * 0.34f, h * 0.34f),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(width = 2.5f)
    )
}

private fun DrawScope.drawEggs() {
    val w = size.width
    val h = size.height
    val positions = listOf(
        Offset(w * 0.34f, h * 0.50f),
        Offset(w * 0.66f, h * 0.50f),
        Offset(w * 0.50f, h * 0.56f)
    )
    positions.forEach { p ->
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF8EE), Color(0xFFEDD6B8)),
                center = Offset(p.x - w * 0.04f, p.y - h * 0.06f),
                radius = w * 0.22f
            ),
            topLeft = Offset(p.x - w * 0.13f, p.y - h * 0.18f),
            size = Size(w * 0.26f, h * 0.34f)
        )
    }
}

private fun DrawScope.drawGrainBag(band: Color, body: Color, accent: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = body,
        topLeft = Offset(w * 0.24f, h * 0.20f),
        size = Size(w * 0.52f, h * 0.62f),
        cornerRadius = CornerRadius(20f, 20f)
    )
    drawRoundRect(
        color = band,
        topLeft = Offset(w * 0.24f, h * 0.34f),
        size = Size(w * 0.52f, h * 0.22f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawCircle(
        color = accent,
        radius = w * 0.09f,
        center = Offset(w * 0.50f, h * 0.45f)
    )
}

private fun DrawScope.drawBowlOfLentils(primary: Color, highlight: Color) {
    val w = size.width
    val h = size.height
    drawOval(
        color = primary,
        topLeft = Offset(w * 0.20f, h * 0.34f),
        size = Size(w * 0.60f, h * 0.28f)
    )
    drawOval(
        color = highlight,
        topLeft = Offset(w * 0.28f, h * 0.38f),
        size = Size(w * 0.44f, h * 0.14f)
    )
    drawArc(
        color = Color(0xFF5D4037),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.18f, h * 0.32f),
        size = Size(w * 0.64f, h * 0.46f)
    )
}

private fun DrawScope.drawOilBottle() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = Color(0xFFD84315),
        topLeft = Offset(w * 0.42f, h * 0.15f),
        size = Size(w * 0.16f, h * 0.09f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFF59E0B))),
        topLeft = Offset(w * 0.32f, h * 0.24f),
        size = Size(w * 0.36f, h * 0.58f),
        cornerRadius = CornerRadius(24f, 24f)
    )
    drawRoundRect(
        color = Color(0xFFFFFFFF),
        topLeft = Offset(w * 0.35f, h * 0.44f),
        size = Size(w * 0.30f, h * 0.20f),
        cornerRadius = CornerRadius(8f, 8f)
    )
}

private fun DrawScope.drawBiryaniHandi() {
    val w = size.width
    val h = size.height
    // Rice mound
    drawOval(
        color = Color(0xFFFFB74D),
        topLeft = Offset(w * 0.22f, h * 0.30f),
        size = Size(w * 0.56f, h * 0.26f)
    )
    // Garnish mint leaves
    drawCircle(Color(0xFF2E7D32), radius = w * 0.055f, center = Offset(w * 0.46f, h * 0.36f))
    drawCircle(Color(0xFF43A047), radius = w * 0.045f, center = Offset(w * 0.54f, h * 0.38f))
    // Copper Handi
    drawArc(
        brush = Brush.horizontalGradient(listOf(Color(0xFF8D3B1A), Color(0xFFD86C34), Color(0xFF7B2E12))),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.18f, h * 0.26f),
        size = Size(w * 0.64f, h * 0.56f)
    )
}

private fun DrawScope.drawPizza() {
    val w = size.width
    val h = size.height
    val r = minOf(w, h) * 0.34f
    drawCircle(Color(0xFFD4883B), radius = r, center = Offset(w * 0.5f, h * 0.5f))
    drawCircle(Color(0xFFFFD166), radius = r * 0.84f, center = Offset(w * 0.5f, h * 0.5f))
    val toppings = listOf(
        Offset(w * 0.38f, h * 0.40f) to Color(0xFFD32F2F),
        Offset(w * 0.60f, h * 0.42f) to Color(0xFFD32F2F),
        Offset(w * 0.46f, h * 0.60f) to Color(0xFFD32F2F),
        Offset(w * 0.58f, h * 0.58f) to Color(0xFF2E7D32),
        Offset(w * 0.38f, h * 0.55f) to Color(0xFF2E7D32)
    )
    toppings.forEach { (pt, col) ->
        drawCircle(col, radius = r * 0.14f, center = pt)
    }
}

private fun DrawScope.drawChaatPlate() {
    val w = size.width
    val h = size.height
    drawOval(Color(0xFFE0E0E0), topLeft = Offset(w * 0.14f, h * 0.42f), size = Size(w * 0.72f, h * 0.36f))
    drawOval(Color(0xFFF5B041), topLeft = Offset(w * 0.22f, h * 0.36f), size = Size(w * 0.56f, h * 0.32f))
    drawCircle(Color(0xFFFFFFFF), radius = w * 0.08f, center = Offset(w * 0.45f, h * 0.46f))
    drawCircle(Color(0xFF2E7D32), radius = w * 0.05f, center = Offset(w * 0.56f, h * 0.48f))
    drawCircle(Color(0xFFC62828), radius = w * 0.035f, center = Offset(w * 0.40f, h * 0.52f))
    drawCircle(Color(0xFFC62828), radius = w * 0.035f, center = Offset(w * 0.62f, h * 0.54f))
}

private fun DrawScope.drawChocolateCake() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = Color(0xFF4E2A1A),
        topLeft = Offset(w * 0.20f, h * 0.40f),
        size = Size(w * 0.60f, h * 0.38f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = Color(0xFF361A0E),
        topLeft = Offset(w * 0.18f, h * 0.34f),
        size = Size(w * 0.64f, h * 0.14f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Strawberries on top
    listOf(0.36f, 0.50f, 0.64f).forEach { fx ->
        drawCircle(Color(0xFFE53935), radius = w * 0.065f, center = Offset(w * fx, h * 0.31f))
    }
}

private fun DrawScope.drawColdCoffee() {
    val w = size.width
    val h = size.height
    drawLine(
        color = Color(0xFF0C831F),
        start = Offset(w * 0.56f, h * 0.12f),
        end = Offset(w * 0.50f, h * 0.34f),
        strokeWidth = w * 0.045f,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFD7A97C), Color(0xFF794B2B))),
        topLeft = Offset(w * 0.30f, h * 0.30f),
        size = Size(w * 0.40f, h * 0.52f),
        cornerRadius = CornerRadius(16f, 16f)
    )
    drawRoundRect(
        color = Color(0xFFFFF8F0),
        topLeft = Offset(w * 0.28f, h * 0.26f),
        size = Size(w * 0.44f, h * 0.11f),
        cornerRadius = CornerRadius(14f, 14f)
    )
}

private fun DrawScope.drawCoconut() {
    val w = size.width
    val h = size.height
    val r = minOf(w, h) * 0.28f
    drawCircle(Color(0xFF2E7D32), radius = r, center = Offset(w * 0.50f, h * 0.54f))
    drawOval(Color(0xFF66BB6A), topLeft = Offset(w * 0.32f, h * 0.32f), size = Size(w * 0.36f, h * 0.14f))
    drawLine(
        color = Color(0xFFFFC107),
        start = Offset(w * 0.54f, h * 0.16f),
        end = Offset(w * 0.50f, h * 0.38f),
        strokeWidth = w * 0.045f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawWellnessBox() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = Color(0xFFFFFFFF),
        topLeft = Offset(w * 0.20f, h * 0.28f),
        size = Size(w * 0.60f, h * 0.48f),
        cornerRadius = CornerRadius(16f, 16f)
    )
    drawRoundRect(
        color = Color(0xFFE53935),
        topLeft = Offset(w * 0.44f, h * 0.38f),
        size = Size(w * 0.12f, h * 0.28f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFFE53935),
        topLeft = Offset(w * 0.36f, h * 0.46f),
        size = Size(w * 0.28f, h * 0.12f),
        cornerRadius = CornerRadius(4f, 4f)
    )
}

private fun DrawScope.drawHerbalJar() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = Color(0xFF0C831F),
        topLeft = Offset(w * 0.30f, h * 0.24f),
        size = Size(w * 0.40f, h * 0.13f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = Color(0xFFFFFFFF),
        topLeft = Offset(w * 0.26f, h * 0.36f),
        size = Size(w * 0.48f, h * 0.42f),
        cornerRadius = CornerRadius(16f, 16f)
    )
    drawCircle(Color(0xFF2E7D32), radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.57f))
}
