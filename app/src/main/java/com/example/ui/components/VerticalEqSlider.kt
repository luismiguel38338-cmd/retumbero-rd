package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EQ_MAX_DB
import com.example.model.EQ_MIN_DB
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRetumberoColors
import kotlin.math.roundToInt

/**
 * Custom vertical EQ band slider matching PDF page 4:
 * dark recessed groove, glowing orange-red filled level from bottom, horizontal orange pill thumb,
 * and frequency label below ("31", "62", ..., "16K").
 */
@Composable
fun VerticalEqSlider(
    label: String,
    gainDb: Float,
    enabled: Boolean,
    onGainChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    val currentGain by rememberUpdatedState(gainDb.coerceIn(EQ_MIN_DB, EQ_MAX_DB))
    val currentCallback by rememberUpdatedState(onGainChange)
    val thumbH = with(LocalDensity.current) { 10.dp.toPx() }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val dbText = if (currentGain >= 0f) "+${currentGain.roundToInt()}" else "${currentGain.roundToInt()}"
        Text(
            text = dbText,
            color = if (enabled) colors.textSecondary else colors.textMuted,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 9.sp,
            maxLines = 1,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Canvas(
            modifier = Modifier
                .width(30.dp)
                .weight(1f)
                .semantics { contentDescription = "Banda $label Hz: $dbText dB" }
                .testTag("eq_band_$label")
                .pointerInput(label) {
                    detectTapGestures { offset ->
                        val usableH = (size.height - thumbH).coerceAtLeast(1f)
                        val norm = 1f - ((offset.y - thumbH / 2f) / usableH).coerceIn(0f, 1f)
                        val nextDb = EQ_MIN_DB + norm * (EQ_MAX_DB - EQ_MIN_DB)
                        currentCallback((nextDb * 2f).roundToInt() / 2f)
                    }
                }
                .pointerInput(label) {
                    detectVerticalDragGestures { change, _ ->
                        change.consume()
                        val usableH = (size.height - thumbH).coerceAtLeast(1f)
                        val norm = 1f - ((change.position.y - thumbH / 2f) / usableH).coerceIn(0f, 1f)
                        val nextDb = EQ_MIN_DB + norm * (EQ_MAX_DB - EQ_MIN_DB)
                        currentCallback((nextDb * 2f).roundToInt() / 2f)
                    }
                },
        ) {
            val w = size.width
            val h = size.height
            val trackWidth = 6.dp.toPx()
            val trackX = (w - trackWidth) / 2f
            val usableH = (h - thumbH).coerceAtLeast(1f)

            val norm = ((currentGain - EQ_MIN_DB) / (EQ_MAX_DB - EQ_MIN_DB)).coerceIn(0f, 1f)
            val thumbCenterY = thumbH / 2f + usableH * (1f - norm)

            // Recessed track background
            drawRoundRect(
                color = Color(0xFF0E0E11),
                topLeft = Offset(trackX, 0f),
                size = Size(trackWidth, h),
                cornerRadius = CornerRadius(trackWidth / 2f, trackWidth / 2f),
            )

            // Active orange fill from bottom up to thumb
            val fillHeight = (h - thumbCenterY).coerceAtLeast(0f)
            val activeColor = if (enabled) colors.accent else colors.textMuted
            val activeBright = if (enabled) colors.accentBright else colors.textMuted
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(activeBright, activeColor, colors.accentDeep),
                    startY = thumbCenterY,
                    endY = h,
                ),
                topLeft = Offset(trackX, thumbCenterY),
                size = Size(trackWidth, fillHeight),
                cornerRadius = CornerRadius(trackWidth / 2f, trackWidth / 2f),
            )

            // Horizontal pill thumb
            val thumbW = 18.dp.toPx()
            val thumbX = (w - thumbW) / 2f
            drawRoundRect(
                color = activeBright.copy(alpha = 0.28f),
                topLeft = Offset(thumbX - 2.dp.toPx(), thumbCenterY - thumbH / 2f - 2.dp.toPx()),
                size = Size(thumbW + 4.dp.toPx(), thumbH + 4.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
            drawRoundRect(
                color = if (enabled) activeBright else Color(0xFF555562),
                topLeft = Offset(thumbX, thumbCenterY - thumbH / 2f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = label,
            color = colors.textPrimary,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            maxLines = 1,
        )
    }
}
