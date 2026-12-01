package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalRetumberoColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive tactile rotary knob with glowing red-orange ring.
 * Supports circular drag around center OR vertical/horizontal drag to adjust smoothly.
 */
@Composable
fun RotaryKnob(
    value: Float, // 0f..1f
    onValueChange: (Float) -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    ringThickness: Dp = 5.dp,
    showTickDots: Boolean = true,
) {
    val colors = LocalRetumberoColors.current
    val currentValue by rememberUpdatedState(value.coerceIn(0f, 1f))
    val currentCallback by rememberUpdatedState(onValueChange)
    var lastAngle by remember { mutableFloatStateOf(0f) }

    val sizePx = with(LocalDensity.current) { size.toPx() }
    val strokePx = with(LocalDensity.current) { ringThickness.toPx() }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description }
            .pointerInput(sizePx) {
                val center = Offset(sizePx / 2f, sizePx / 2f)
                detectDragGestures(
                    onDragStart = { startOffset ->
                        val dx = startOffset.x - center.x
                        val dy = startOffset.y - center.y
                        lastAngle = atan2(dy, dx)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val dx = change.position.x - center.x
                        val dy = change.position.y - center.y
                        val distSq = dx * dx + dy * dy
                        if (distSq > 64f) {
                            val newAngle = atan2(dy, dx)
                            var delta = newAngle - lastAngle
                            if (delta > PI) delta -= (2 * PI).toFloat()
                            if (delta < -PI) delta += (2 * PI).toFloat()
                            lastAngle = newAngle
                            // 270 degrees (1.5 * PI) full sweep
                            val nextVal = (currentValue + delta / (1.5f * PI.toFloat())).coerceIn(0f, 1f)
                            currentCallback(nextVal)
                        } else {
                            val verticalDelta = (-dragAmount.y + dragAmount.x) / (sizePx * 1.4f)
                            currentCallback((currentValue + verticalDelta).coerceIn(0f, 1f))
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val radius = this.size.minDimension / 2f
            val center = Offset(radius, radius)
            val arcInset = strokePx * 1.3f
            val arcSize = Size(this.size.width - arcInset * 2f, this.size.height - arcInset * 2f)
            val startAngle = 135f
            val totalSweep = 270f
            val activeSweep = totalSweep * currentValue

            // Outer ambient red-orange glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.accent.copy(alpha = 0.28f * (0.35f + 0.65f * currentValue)),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = radius,
                ),
                radius = radius,
                center = center,
            )

            // Background track arc
            drawArc(
                color = Color(0xFF282830),
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = Offset(arcInset, arcInset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Glowing active red-orange arc
            if (activeSweep > 0.5f) {
                drawArc(
                    color = colors.accent.copy(alpha = 0.35f),
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = Offset(arcInset, arcInset),
                    size = arcSize,
                    style = Stroke(width = strokePx * 2.1f, cap = StrokeCap.Round),
                )
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(colors.accentDeep, colors.accent, colors.accentBright),
                        center = center,
                    ),
                    startAngle = startAngle,
                    sweepAngle = activeSweep,
                    useCenter = false,
                    topLeft = Offset(arcInset, arcInset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }

            // Metallic brushed inner dial
            val knobRadius = radius - arcInset - strokePx * 0.9f
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF2B2B32),
                        Color(0xFF141418),
                        Color(0xFF0B0B0E),
                    ),
                    start = Offset(center.x - knobRadius, center.y - knobRadius),
                    end = Offset(center.x + knobRadius, center.y + knobRadius),
                ),
                radius = knobRadius,
                center = center,
            )

            // Metallic rim highlight
            drawCircle(
                color = Color(0xFF3A3A44),
                radius = knobRadius,
                center = center,
                style = Stroke(width = 1.5f),
            )

            // Inner recessed center cap
            drawCircle(
                color = Color(0xFF15151A),
                radius = knobRadius * 0.72f,
                center = center,
            )

            // Rotating position marker line / dot
            val pointerDeg = startAngle + activeSweep
            val pointerRad = pointerDeg * (PI / 180.0)
            val pStart = Offset(
                center.x + (knobRadius * 0.42f) * cos(pointerRad).toFloat(),
                center.y + (knobRadius * 0.42f) * sin(pointerRad).toFloat(),
            )
            val pEnd = Offset(
                center.x + (knobRadius * 0.85f) * cos(pointerRad).toFloat(),
                center.y + (knobRadius * 0.85f) * sin(pointerRad).toFloat(),
            )
            drawLine(
                color = colors.accentBright,
                start = pStart,
                end = pEnd,
                strokeWidth = strokePx * 0.7f,
                cap = StrokeCap.Round,
            )

            // Optional subtle tick dots around dial
            if (showTickDots) {
                val ticks = 9
                val tickR = radius - strokePx * 0.25f
                for (i in 0..ticks) {
                    val frac = i.toFloat() / ticks
                    val deg = startAngle + frac * totalSweep
                    val rad = deg * (PI / 180.0)
                    val pt = Offset(
                        center.x + tickR * cos(rad).toFloat(),
                        center.y + tickR * sin(rad).toFloat(),
                    )
                    drawCircle(
                        color = if (frac <= currentValue + 0.01f) colors.accentBright else Color(0xFF3C3C46),
                        radius = 1.8f,
                        center = pt,
                    )
                }
            }
        }
    }
}
