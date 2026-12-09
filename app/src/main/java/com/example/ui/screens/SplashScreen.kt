package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.RetumbonLogo
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay

/**
 * Pantalla 1: BIENVENIDA con LOGO ANIMADO (v1.3.1) — cabeza del flujo de
 * entrada. El logo entra con escala y desvanecido, un anillo pulsa suave
 * detrás y un barrido de luz cruza el emblema una vez; dura ~1,5 s y se puede
 * saltar con un toque. Mientras tanto la biblioteca carga por detrás, fuera
 * de la ruta crítica: el primer fotograma nunca es una pantalla negra porque
 * el tema de la ventana ya trae el fondo oscuro con el logo (windowBackground).
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    durationMs: Long = 1500L,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    var visible by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    fun finishOnce() {
        if (!finished) {
            finished = true
            onFinished()
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "splash_alpha",
    )
    val logoScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.82f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "splash_logo_scale",
    )

    // Pulso suave del anillo tras el logo (escala + desvanecido en bucle)
    val pulseTransition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "splash_pulse_scale",
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "splash_pulse_alpha",
    )

    // Barrido de luz único cruzando el logo de izquierda a derecha
    val sweep = remember { Animatable(-1.4f) }
    LaunchedEffect(Unit) {
        visible = true
        sweep.animateTo(
            targetValue = 1.4f,
            animationSpec = tween(durationMillis = 1100, delayMillis = 250, easing = FastOutSlowInEasing),
        )
    }

    LaunchedEffect(Unit) {
        delay(durationMs)
        finishOnce()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { finishOnce() },
            )
            .testTag("splash_screen"),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(alpha)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.size(132.dp),
                contentAlignment = Alignment.Center,
            ) {
                // Anillo pulsante
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .alpha(pulseAlpha)
                        .border(2.dp, colors.accent, CircleShape),
                )
                // Logo con escala de entrada
                Box(
                    modifier = Modifier.graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                    },
                ) {
                    RetumbonLogo(size = 112.dp)
                }
                // Barrido de luz (banda diagonal translúcida que cruza una vez)
                Box(
                    modifier = Modifier
                        .size(132.dp)
                        .clip(CircleShape)
                        .graphicsLayer {
                            translationX = sweep.value * 132.dp.toPx()
                            rotationZ = 18f
                        }
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.16f),
                                    Color.Transparent,
                                ),
                            )
                        ),
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) { append("RETUMBÓN ") }
                    withStyle(SpanStyle(color = colors.accentBright)) { append("RD") }
                },
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                letterSpacing = 1.2.sp,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "POTENCIA PARA TU MÚSICA",
                color = colors.textSecondary,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                letterSpacing = 1.4.sp,
            )
        }

        Text(
            text = "Tecnología de reconstrucción de bajos",
            color = colors.textMuted,
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .alpha(alpha)
                .padding(bottom = 28.dp),
        )
    }
}
