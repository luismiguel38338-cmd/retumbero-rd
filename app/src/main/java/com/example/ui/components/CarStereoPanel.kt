package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EqPreset
import com.example.model.StereoSourceMode
import com.example.model.Track
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRetumberoColors

/**
 * Car Stereo Head Unit control panel (Screen 1 — INICIO) inspired directly by PDF page 2:
 * - Left: Large rotary volume knob with glowing red-orange ring
 * - Center-Right: Dot-matrix LED display showing song title & "TELÉFONO — MP3"
 * - Bottom buttons: BASS, EQ, USB, SRC, |<<, >>|
 */
@Composable
fun CarStereoPanel(
    currentTrack: Track?,
    positionMs: Long,
    volumeFraction: Float,
    bassBoostActive: Boolean,
    eqEnabled: Boolean,
    activePreset: EqPreset,
    sourceMode: StereoSourceMode,
    statusFlash: String?,
    onVolumeChange: (Float) -> Unit,
    onBassClick: () -> Unit,
    onEqClick: () -> Unit,
    onUsbClick: () -> Unit,
    onSrcClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onDisplayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    val outerShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF202026),
                        Color(0xFF131317),
                        Color(0xFF0C0C0F),
                    )
                )
            )
            .border(1.2.dp, Color(0xFF33333D), outerShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        // Top stereo bezel readout bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatDurationMs(positionMs),
                color = colors.textMuted,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
            )
            Text(
                text = "VOL ${(volumeFraction * 100).toInt()}%  •  ${activePreset.label.uppercase()}",
                color = colors.accent.copy(alpha = 0.85f),
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Main faceplate: Rotary Volume Knob + Dot-Matrix Screen
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RotaryKnob(
                value = volumeFraction,
                onValueChange = onVolumeChange,
                description = "Perilla de volumen",
                size = 86.dp,
                ringThickness = 5.dp,
                modifier = Modifier.testTag("car_stereo_volume_knob"),
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Dot-Matrix LED Glass Display
            val displayShape = RoundedCornerShape(8.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(82.dp)
                    .clip(displayShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF090605),
                                Color(0xFF140905),
                                Color(0xFF090605),
                            )
                        )
                    )
                    .border(1.dp, Color(0xFF2D2522), displayShape)
                    .clickable(onClick = onDisplayClick)
                    .testTag("car_stereo_dot_matrix")
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                // Dot-matrix background grid
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 5.dp.toPx()
                    var y = 2f
                    while (y < size.height) {
                        var x = 2f
                        while (x < size.width) {
                            drawCircle(
                                color = colors.accent.copy(alpha = 0.08f),
                                radius = 1.0f,
                                center = Offset(x, y),
                            )
                            x += step
                        }
                        y += step
                    }
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Line 1: Song Title - Artist (or active button flash message)
                    val topLine = statusFlash ?: if (currentTrack != null) {
                        "${currentTrack.title} - ${currentTrack.artist}".uppercase()
                    } else {
                        "SIN CANCIONES EN TELÉFONO"
                    }
                    Text(
                        text = topLine,
                        color = colors.ledGlow,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        letterSpacing = 0.8.sp,
                    )

                    // Line 2: TELÉFONO — MP3
                    val sourceLine = if (currentTrack != null && sourceMode == StereoSourceMode.PHONE_MP3) {
                        "TELÉFONO — ${currentTrack.formatLabel}"
                    } else {
                        sourceMode.displayLabel
                    }
                    Text(
                        text = sourceLine,
                        color = colors.ledGlow.copy(alpha = 0.9f),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        letterSpacing = 1.sp,
                    )

                    // Line 3: Mini Car Stereo DSP status tags
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LedTag("BASS", active = bassBoostActive, accent = colors.ledGlow)
                        LedTag("EQ", active = eqEnabled, accent = colors.ledGlow)
                        LedTag("LOCAL", active = true, accent = colors.ledGlow.copy(alpha = 0.75f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Hardware tactile buttons row: BASS, EQ, USB, SRC, |<<, >>|
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StereoHardButton(
                label = "BASS",
                active = bassBoostActive,
                onClick = onBassClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("stereo_btn_bass"),
            )
            StereoHardButton(
                label = "EQ",
                active = eqEnabled,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = if (eqEnabled) colors.accentBright else colors.textSecondary,
                        modifier = Modifier.size(12.dp),
                    )
                },
                onClick = onEqClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("stereo_btn_eq"),
            )
            StereoHardButton(
                label = "USB",
                active = false,
                onClick = onUsbClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("stereo_btn_usb"),
            )
            StereoHardButton(
                label = "SRC",
                active = sourceMode != StereoSourceMode.PHONE_MP3,
                onClick = onSrcClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("stereo_btn_src"),
            )
            StereoIconHardButton(
                icon = Icons.Rounded.FastRewind,
                contentDescription = "Pista anterior",
                onClick = onPreviousClick,
                modifier = Modifier
                    .weight(0.95f)
                    .testTag("stereo_btn_prev"),
            )
            StereoIconHardButton(
                icon = Icons.Rounded.FastForward,
                contentDescription = "Siguiente pista",
                onClick = onNextClick,
                modifier = Modifier
                    .weight(0.95f)
                    .testTag("stereo_btn_next"),
            )
        }
    }
}

@Composable
private fun LedTag(text: String, active: Boolean, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(if (active) accent else Color(0xFF33211B))
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            color = if (active) accent else Color(0xFF5A372B),
            fontFamily = JetBrainsMonoFamily,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun StereoHardButton(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = LocalRetumberoColors.current
    val shape = RoundedCornerShape(7.dp)
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = if (active) {
                        listOf(Color(0xFF2D1913), Color(0xFF19110E))
                    } else {
                        listOf(Color(0xFF24242B), Color(0xFF16161B))
                    }
                )
            )
            .border(
                width = 1.dp,
                color = if (active) colors.accent.copy(alpha = 0.8f) else Color(0xFF31313B),
                shape = shape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(2.dp))
            }
            Text(
                text = label,
                color = if (active) colors.accentBright else colors.textSecondary,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun StereoIconHardButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    val shape = RoundedCornerShape(7.dp)
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF24242B), Color(0xFF16161B))
                )
            )
            .border(1.dp, Color(0xFF31313B), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.textPrimary,
            modifier = Modifier.size(16.dp),
        )
    }
}
