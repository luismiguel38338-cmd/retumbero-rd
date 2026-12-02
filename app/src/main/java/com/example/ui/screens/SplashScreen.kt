package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R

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
 * Pantalla 12: BIENVENIDA — Emblema de bocina con flama, RETUMBERO RD,
 * "Que tu música retumbe" y barras naranjas animadas. Sin texto de versión al pie.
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
            // Emblema oficial: bocina con flama naranja-rojo sobre fondo carbón
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .shadow(
                        elevation = 28.dp,
                        shape = RoundedCornerShape(36.dp),
                        ambientColor = colors.accent.copy(alpha = 0.45f),
                        spotColor = colors.accentBright.copy(alpha = 0.55f),
                    )
                    .clip(RoundedCornerShape(36.dp))
                    .background(Color(0xFF161618))
                    .border(1.5.dp, colors.accent.copy(alpha = 0.45f), RoundedCornerShape(36.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_retumbero_emblem),
                    contentDescription = "Emblema Retumbero RD",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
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
