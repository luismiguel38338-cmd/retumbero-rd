package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/**
 * Screen 12 (PDF page 13): PANTALLA DE BIENVENIDA.
 * Flame + musical note logo, RETUMBERO RD, "Que tu música retumbe", and animated orange bars.
 * Zero version/footer text.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    durationMs: Long = 1750L,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current

    LaunchedEffect(Unit) {
        delay(durationMs)
        onFinished()
    }

    val transition = rememberInfiniteTransition(label = "splash")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF28120B),
                        colors.background,
                        Color(0xFF08080A),
                    ),
                    radius = 900f,
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Flame + Musical Note Canvas Logo matching PDF page 13
            Canvas(modifier = Modifier.size(168.dp)) {
                val w = size.width
                val h = size.height

                // Soft orange radial aura behind emblem
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.accent.copy(alpha = 0.28f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.5f, h * 0.54f),
                        radius = w * 0.56f,
                    )
                )

                // Left Flame silhouette
                val flamePath = Path().apply {
                    moveTo(w * 0.44f, h * 0.10f)
                    cubicTo(w * 0.38f, h * 0.26f, w * 0.56f, h * 0.32f, w * 0.52f, h * 0.48f)
                    cubicTo(w * 0.50f, h * 0.62f, w * 0.54f, h * 0.78f, w * 0.46f, h * 0.88f)
                    cubicTo(w * 0.24f, h * 0.84f, w * 0.16f, h * 0.62f, w * 0.26f, h * 0.42f)
                    cubicTo(w * 0.32f, h * 0.30f, w * 0.36f, h * 0.20f, w * 0.44f, h * 0.10f)
                    close()
                }
                drawPath(
                    path = flamePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(colors.accentBright, colors.accent, colors.accentDeep)
                    ),
                )
                drawPath(
                    path = flamePath,
                    color = Color(0xFFFFB28A).copy(alpha = 0.6f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )

                // Musical Note overlapping Flame on the right
                val stemX = w * 0.64f
                val headCenter = Offset(w * 0.52f, h * 0.73f)

                // Flag from stem top
                val flagPath = Path().apply {
                    moveTo(stemX, h * 0.18f)
                    cubicTo(w * 0.82f, h * 0.26f, w * 0.86f, h * 0.42f, w * 0.74f, h * 0.56f)
                    cubicTo(w * 0.77f, h * 0.42f, w * 0.72f, h * 0.34f, stemX, h * 0.30f)
                    close()
                }
                drawPath(
                    path = flagPath,
                    brush = Brush.verticalGradient(listOf(colors.accentBright, colors.accent)),
                )

                // Stem
                drawLine(
                    brush = Brush.verticalGradient(listOf(colors.accentBright, colors.accent)),
                    start = Offset(stemX, h * 0.18f),
                    end = Offset(stemX, h * 0.73f),
                    strokeWidth = w * 0.068f,
                    cap = StrokeCap.Round,
                )

                // Note Head
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFB07A), colors.accent, colors.accentDeep),
                        center = Offset(headCenter.x - w * 0.03f, headCenter.y - h * 0.02f),
                        radius = w * 0.22f,
                    ),
                    topLeft = Offset(headCenter.x - w * 0.16f, headCenter.y - h * 0.11f),
                    size = Size(w * 0.29f, h * 0.22f),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) { append("RETUMBERO ") }
                    withStyle(SpanStyle(color = colors.accent)) { append("RD") }
                },
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                letterSpacing = 1.4.sp,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Que tu música retumbe",
                color = colors.textSecondary,
                fontSize = 15.5.sp,
            )

            Spacer(modifier = Modifier.height(34.dp))

            // 5 Animated Orange Bars matching PDF page 13
            val baseHeights = listOf(0.42f, 0.70f, 1.00f, 0.70f, 0.42f)
            Canvas(modifier = Modifier.size(width = 144.dp, height = 66.dp)) {
                val barCount = 5
                val gap = 10.dp.toPx()
                val barWidth = (size.width - gap * (barCount - 1)) / barCount
                for (i in 0 until barCount) {
                    val anim = 0.72f + 0.28f * sin(pulse + i * 0.9f)
                    val h = (size.height * baseHeights[i] * anim).coerceIn(10f, size.height)
                    val left = i * (barWidth + gap)
                    val top = size.height - h
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFF9854), colors.accent, colors.accentDeep)
                        ),
                        topLeft = Offset(left, top),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3 glowing indicator dots below bars
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (i in 0 until 3) {
                    val alpha = (0.45f + 0.55f * ((sin(pulse + i * 1.4f) + 1f) / 2f)).coerceIn(0.3f, 1f)
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.accentBright.copy(alpha = alpha)),
                    )
                }
            }
        }
    }
}
