package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.EQ_BAND_LABELS
import com.example.model.EqPreset
import com.example.model.EqualizerState
import com.example.ui.components.EqCurveCanvas
import com.example.ui.components.RotaryKnob
import com.example.ui.components.VerticalEqSlider
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily
import kotlin.math.roundToInt

@Composable
fun EqualizerScreen(
    eqState: EqualizerState,
    eqAlwaysActive: Boolean,
    onToggleEnabled: () -> Unit,
    onSelectPreset: (EqPreset) -> Unit,
    onBandChange: (Int, Float) -> Unit,
    onBassBoostChange: (Int) -> Unit,
    onVirtualizerChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF161313),
                        colors.background,
                        colors.background,
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Header: RETUMBERO RD + Ecualizador + Master Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = colors.accent,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = stringResource(R.string.equalizer_title),
                        color = colors.textPrimary,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (eqAlwaysActive) {
                        Text(
                            text = "Fijo",
                            color = colors.accentBright,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                    Switch(
                        checked = eqState.enabled || eqAlwaysActive,
                        onCheckedChange = { onToggleEnabled() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.accent,
                            uncheckedThumbColor = colors.textSecondary,
                            uncheckedTrackColor = colors.surfaceElevated,
                        ),
                        modifier = Modifier.testTag("eq_master_switch"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Horizontal Scrollable Presets (Personalizado, Bajos Potentes, Bachata, Merengue, Urbano, Balada, Plano)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(EqPreset.entries) { preset ->
                    val selected = eqState.preset == preset
                    val pillShape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .height(52.dp)
                            .clip(pillShape)
                            .background(
                                if (selected) {
                                    Brush.verticalGradient(
                                        colors = listOf(colors.accentBright, colors.accent)
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        colors = listOf(colors.surfaceElevated, colors.surface)
                                    )
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) colors.accentBright else colors.accent.copy(alpha = 0.7f),
                                shape = pillShape,
                            )
                            .testTag("eq_preset_${preset.name}")
                            .clickable { onSelectPreset(preset) }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = preset.label.replace(" ", "\n"),
                            color = if (selected) Color.White else colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 13.sp,
                            maxLines = 2,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live Glowing Frequency Response Curve
            EqCurveCanvas(
                bandGainsDb = eqState.bandGainsDb,
                enabled = eqState.enabled || eqAlwaysActive,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 10 Real Vertical Band Sliders Card
            val slidersShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(slidersShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border.copy(alpha = 0.7f), slidersShape)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EQ_BAND_LABELS.forEachIndexed { idx, label ->
                    VerticalEqSlider(
                        label = label,
                        gainDb = eqState.bandGainsDb.getOrElse(idx) { 0f },
                        enabled = eqState.enabled || eqAlwaysActive,
                        onGainChange = { db -> onBandChange(idx, db) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Rotary Knobs Card: Refuerzo de bajos & Virtualizador
            val knobsShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(knobsShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border.copy(alpha = 0.7f), knobsShape)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f),
                ) {
                    RotaryKnob(
                        value = eqState.bassBoostPercent / 100f,
                        onValueChange = { onBassBoostChange((it * 100f).roundToInt()) },
                        description = "Perilla de refuerzo de bajos",
                        size = 76.dp,
                        ringThickness = 5.dp,
                        showTickDots = false,
                        modifier = Modifier.testTag("eq_knob_bass"),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.bass_boost_label),
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = "${eqState.bassBoostPercent}%",
                        color = colors.accentBright,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f),
                ) {
                    RotaryKnob(
                        value = eqState.virtualizerPercent / 100f,
                        onValueChange = { onVirtualizerChange((it * 100f).roundToInt()) },
                        description = "Perilla de virtualizador",
                        size = 76.dp,
                        ringThickness = 5.dp,
                        showTickDots = false,
                        modifier = Modifier.testTag("eq_knob_virtualizer"),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.virtualizer_label),
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = "${eqState.virtualizerPercent}%",
                        color = colors.accentBright,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
