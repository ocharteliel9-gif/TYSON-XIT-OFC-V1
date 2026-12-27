package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTurquoise
import com.example.ui.theme.LightCanvas
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.VoidBlack
import kotlin.math.PI
import kotlin.math.sin

private data class BubbleSpec(
    val xFraction: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speed: Float,
    val driftAmp: Float,
    val phase: Float,
    val tint: Color
)

@Composable
fun NebulaBackground(
    animationsEnabled: Boolean,
    effectIntensity: Float,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalGlassPalette.current
    val intensity = effectIntensity.coerceIn(0.15f, 1.0f)

    val bubbles = remember {
        listOf(
            BubbleSpec(0.10f, 0.12f, 22f, 0.7f, 0.025f, 0.2f, EmeraldTurquoise),
            BubbleSpec(0.28f, 0.35f, 9f, 1.1f, 0.015f, 1.1f, CyberCyan),
            BubbleSpec(0.76f, 0.08f, 18f, 0.65f, 0.02f, 2.0f, ElectricViolet),
            BubbleSpec(0.88f, 0.44f, 28f, 0.55f, 0.022f, 0.8f, CyberCyan),
            BubbleSpec(0.18f, 0.62f, 14f, 0.9f, 0.018f, 3.1f, ElectricViolet),
            BubbleSpec(0.55f, 0.22f, 11f, 1.0f, 0.02f, 1.9f, EmeraldTurquoise),
            BubbleSpec(0.68f, 0.72f, 24f, 0.6f, 0.024f, 4.0f, CyberCyan),
            BubbleSpec(0.42f, 0.84f, 16f, 0.85f, 0.016f, 2.6f, EmeraldTurquoise),
            BubbleSpec(0.92f, 0.82f, 12f, 1.2f, 0.015f, 0.5f, ElectricViolet),
            BubbleSpec(0.06f, 0.88f, 20f, 0.72f, 0.02f, 3.7f, CyberCyan),
            BubbleSpec(0.48f, 0.50f, 7f, 1.35f, 0.012f, 1.4f, ElectricViolet),
            BubbleSpec(0.82f, 0.28f, 8f, 1.15f, 0.014f, 4.8f, EmeraldTurquoise)
        )
    }

    val progress = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "bubbles")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 22000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bubbleProgress"
        )
        value
    } else {
        0.15f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (palette.isDark) VoidBlack else LightCanvas)
    ) {
        if (palette.isDark) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_nebula_bg)
            } else {
                null
            }
            AsyncImage(
                model = R.drawable.img_nebula_bg,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                alpha = 0.75f * (0.4f + 0.6f * intensity),
                modifier = Modifier.fillMaxSize()
            )
            // Subtle dark vignette overlay to guarantee crisp text contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x88060714),
                                Color(0x55080B1E),
                                Color(0x99060714)
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFE7EFFA),
                                Color(0xFFEFEAF8),
                                Color(0xFFE5F4F2)
                            )
                        )
                    )
            )
        }

        // Animated translucent floating bubbles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val alphaScale = (if (palette.isDark) 0.55f else 0.35f) * intensity

            bubbles.forEach { b ->
                val yNorm = ((b.yOffset - progress * b.speed) % 1.15f + 1.15f) % 1.15f - 0.08f
                val drift = sin((progress * 2 * PI + b.phase)).toFloat() * b.driftAmp
                val center = Offset((b.xFraction + drift) * w, yNorm * h)
                val r = b.radiusDp * density

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            b.tint.copy(alpha = 0.05f * alphaScale),
                            b.tint.copy(alpha = 0.24f * alphaScale)
                        ),
                        center = center,
                        radius = r
                    ),
                    radius = r,
                    center = center
                )
                drawCircle(
                    color = b.tint.copy(alpha = 0.36f * alphaScale),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.1f * density)
                )
                // Glossy bubble specular dot
                drawCircle(
                    color = Color.White.copy(alpha = 0.45f * alphaScale),
                    radius = (r * 0.14f).coerceAtLeast(1.4f),
                    center = Offset(center.x - r * 0.34f, center.y - r * 0.34f)
                )
            }
        }

        content()
    }
}
