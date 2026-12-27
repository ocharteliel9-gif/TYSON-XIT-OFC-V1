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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.core.model.ColorStyleMode
import com.example.core.model.FloatingButtonConfig
import com.example.core.model.FloatingIconType
import com.example.core.model.FloatingShape
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTurquoise
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.NeonMagenta
import kotlin.math.cos
import kotlin.math.sin

fun floatingIconVector(type: FloatingIconType): ImageVector = when (type) {
    FloatingIconType.FREEZE -> Icons.Rounded.AcUnit
    FloatingIconType.GHOST -> Icons.Rounded.Waves
    FloatingIconType.TELEPORT -> Icons.Rounded.AutoAwesome
    FloatingIconType.BOLT -> Icons.Rounded.Bolt
    FloatingIconType.SHIELD -> Icons.Rounded.Shield
    FloatingIconType.TARGET -> Icons.Rounded.GpsFixed
    FloatingIconType.TIMER -> Icons.Rounded.Timer
    FloatingIconType.EYE -> Icons.Rounded.Visibility
}

@Composable
fun FloatingBubblePreview(
    config: FloatingButtonConfig,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val angle = if (animationsEnabled && config.colorMode == ColorStyleMode.ANIMATED_RGB) {
        val transition = rememberInfiniteTransition(label = "previewRgb")
        val a by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rgbAngle"
        )
        a
    } else {
        0f
    }

    val customColor = Color(
        red = ((config.colorRgb shr 16) and 0xFF) / 255f,
        green = ((config.colorRgb shr 8) and 0xFF) / 255f,
        blue = (config.colorRgb and 0xFF) / 255f
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        customColor.copy(alpha = 0.16f),
                        Color(0x66060918)
                    )
                )
            )
            .border(1.dp, palette.borderSubtle, RoundedCornerShape(18.dp))
    ) {
        // Horizontal crosshair ticks matching premium lab feel
        Canvas(modifier = Modifier.fillMaxWidth().height(176.dp)) {
            val midY = size.height / 2f
            drawLine(
                color = palette.borderSubtle,
                start = Offset(size.width * 0.14f, midY),
                end = Offset(size.width * 0.34f, midY),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = palette.borderSubtle,
                start = Offset(size.width * 0.66f, midY),
                end = Offset(size.width * 0.86f, midY),
                strokeWidth = 1.dp.toPx()
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(config.opacity.coerceIn(0.25f, 1f))
        ) {
            val previewDp = config.sizeDp.coerceIn(48f, 108f).dp
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(previewDp + 18.dp)
            ) {
                Canvas(modifier = Modifier.size(previewDp + 18.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerRadius = size.minDimension / 2f - 4.dp.toPx()
                    val innerRadius = outerRadius - 6.dp.toPx()

                    val borderBrush = if (config.colorMode == ColorStyleMode.ANIMATED_RGB) {
                        Brush.sweepGradient(
                            colors = listOf(CyberCyan, EmeraldTurquoise, ElectricViolet, NeonMagenta, CyberCyan),
                            center = Offset(cx, cy)
                        )
                    } else {
                        Brush.linearGradient(listOf(customColor, ElectricViolet))
                    }

                    val fillBrush = Brush.linearGradient(
                        colors = listOf(Color(0xE8101C36), Color(0xE81B1239))
                    )

                    fun drawStyledShape(r: Float, isStroke: Boolean) {
                        val stroke = Stroke(width = if (isStroke) 3.dp.toPx() else 0f)
                        when (config.shape) {
                            FloatingShape.CIRCLE -> {
                                if (isStroke) {
                                    rotate(angle, pivot = Offset(cx, cy)) {
                                        drawCircle(brush = borderBrush, radius = r, center = Offset(cx, cy), style = stroke)
                                    }
                                } else {
                                    drawCircle(brush = fillBrush, radius = r, center = Offset(cx, cy))
                                }
                            }
                            FloatingShape.SQUARE -> {
                                val topLeft = Offset(cx - r, cy - r)
                                val rectSize = Size(r * 2f, r * 2f)
                                val cr = CornerRadius(r * 0.34f, r * 0.34f)
                                if (isStroke) {
                                    rotate(if (config.colorMode == ColorStyleMode.ANIMATED_RGB) 0f else 0f) {
                                        drawRoundRect(
                                            brush = if (config.colorMode == ColorStyleMode.ANIMATED_RGB)
                                                Brush.linearGradient(listOf(CyberCyan, EmeraldTurquoise, ElectricViolet, NeonMagenta))
                                            else borderBrush,
                                            topLeft = topLeft,
                                            size = rectSize,
                                            cornerRadius = cr,
                                            style = stroke
                                        )
                                    }
                                } else {
                                    drawRoundRect(brush = fillBrush, topLeft = topLeft, size = rectSize, cornerRadius = cr)
                                }
                            }
                            FloatingShape.CUSTOM -> {
                                val hex = Path()
                                for (i in 0 until 6) {
                                    val rad = Math.toRadians((i * 60 - 30).toDouble())
                                    val px = cx + (r * cos(rad)).toFloat()
                                    val py = cy + (r * sin(rad)).toFloat()
                                    if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
                                }
                                hex.close()
                                if (isStroke) {
                                    drawPath(path = hex, brush = borderBrush, style = stroke)
                                } else {
                                    drawPath(path = hex, brush = fillBrush)
                                }
                            }
                        }
                    }

                    // Subtle outer halo
                    drawStyledShape(outerRadius, isStroke = true)
                    drawStyledShape(innerRadius, isStroke = false)
                }

                Icon(
                    imageVector = floatingIconVector(config.icon),
                    contentDescription = config.label,
                    tint = if (config.isActive) EmeraldTurquoise else Color.White,
                    modifier = Modifier.size((previewDp.value * 0.45f).dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xCC0D132B))
                    .border(1.dp, customColor.copy(alpha = 0.65f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = config.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
    }
}
