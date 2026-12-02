package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import com.example.model.ReverbType
import com.example.model.SoundEffectsState
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily
import kotlin.math.roundToInt

@Composable
fun EffectsScreen(
    fxState: SoundEffectsState,
    onToggleRetumbe: () -> Unit,
    onToggleBass: () -> Unit,
    onBassPercentChange: (Int) -> Unit,
    onToggleSurround: () -> Unit,
    onSurroundPercentChange: (Int) -> Unit,
    onToggleReverb: () -> Unit,
    onReverbPercentChange: (Int) -> Unit,
    onSelectReverbType: (ReverbType) -> Unit,
    onToggleVolumeAmp: () -> Unit,
    onVolumeAmpPercentChange: (Int) -> Unit,
    onToggleNightCompressor: () -> Unit,
    onBalanceChange: (Float) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLiveProcessor: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF171313),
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Header: RETUMBERO RD / Efectos de sonido + Gear icon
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
                        text = stringResource(R.string.effects_title),
                        color = colors.textPrimary,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                    )
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("effects_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Ajustes",
                        tint = colors.textSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hero Card: MODO RETUMBE — Bajos extremos para bocinas y carros
            val heroShape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(heroShape)
                    .background(
                        Brush.linearGradient(
                            colors = if (fxState.retumbeMode) {
                                listOf(colors.accentBright, colors.accent, colors.accentDeep)
                            } else {
                                listOf(Color(0xFFD6441C), Color(0xFF8C2109))
                            }
                        )
                    )
                    .border(
                        width = if (fxState.retumbeMode) 1.5.dp else 1.dp,
                        color = if (fxState.retumbeMode) Color(0xFFFFB28A) else colors.accent.copy(alpha = 0.6f),
                        shape = heroShape,
                    )
                    .clickable(onClick = onToggleRetumbe)
                    .testTag("effects_retumbe_card")
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.retumbe_mode_title),
                        color = Color.White,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 0.5.sp,
                    )
                    Text(
                        text = stringResource(R.string.retumbe_mode_subtitle),
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.5.sp,
                    )
                }

                Switch(
                    checked = fxState.retumbeMode,
                    onCheckedChange = { onToggleRetumbe() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF4A1003),
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color.Black.copy(alpha = 0.35f),
                    ),
                    modifier = Modifier.testTag("effects_retumbe_switch"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tarjeta de acceso al Procesador en Vivo (Pantalla 55 — Cristal Azul «Epic Bass»)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(heroShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF102A54), Color(0xFF071328))
                        )
                    )
                    .border(1.3.dp, Color(0xFF34D2FF).copy(alpha = 0.65f), heroShape)
                    .clickable(onClick = onOpenLiveProcessor)
                    .testTag("effects_live_processor_card")
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF34D2FF).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFF34D2FF),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PROCESADOR EN VIVO",
                        color = Color(0xFFEAF5FF),
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 0.5.sp,
                    )
                    Text(
                        text = "Cristal FFT, Tube-58 y Restaurador de bajos",
                        color = Color(0xFF94B8DE),
                        fontSize = 12.sp,
                    )
                }
                Text(
                    text = "ABRIR",
                    color = Color(0xFF34D2FF),
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Effect Card 1: Refuerzo de bajos (%)
            EffectSliderCard(
                title = stringResource(R.string.bass_boost_label),
                enabled = fxState.bassBoostEnabled,
                percent = fxState.bassBoostPercent,
                onToggle = onToggleBass,
                onPercentChange = onBassPercentChange,
                testTagPrefix = "effects_bass",
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Effect Card 2: Sonido envolvente (%)
            EffectSliderCard(
                title = stringResource(R.string.surround_sound_label),
                enabled = fxState.surroundEnabled,
                percent = fxState.surroundPercent,
                onToggle = onToggleSurround,
                onPercentChange = onSurroundPercentChange,
                testTagPrefix = "effects_surround",
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Effect Card 3: Reverberación (%) + Sala / Placa / Hall chips
            val cardShape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border.copy(alpha = 0.7f), cardShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PowerToggleIcon(
                        active = fxState.reverbEnabled,
                        onClick = onToggleReverb,
                        testTag = "effects_reverb_toggle",
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.reverb_label),
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.5.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${fxState.reverbPercent}%",
                        color = if (fxState.reverbEnabled) colors.accentBright else colors.textMuted,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )
                }

                Slider(
                    value = fxState.reverbPercent / 100f,
                    onValueChange = { onReverbPercentChange((it * 100f).roundToInt()) },
                    colors = SliderDefaults.colors(
                        thumbColor = colors.accentBright,
                        activeTrackColor = colors.accent,
                        inactiveTrackColor = Color(0xFF2B2B33),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .padding(top = 4.dp)
                        .testTag("effects_reverb_slider"),
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.padding(start = 44.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReverbType.entries.forEach { type ->
                        val selected = fxState.reverbType == type && fxState.reverbEnabled
                        val chipShape = RoundedCornerShape(50)
                        Box(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(if (selected) colors.accent else colors.surfaceElevated)
                                .border(
                                    1.dp,
                                    if (selected) colors.accentBright else colors.border,
                                    chipShape,
                                )
                                .testTag("effects_reverb_type_${type.name}")
                                .clickable { onSelectReverbType(type) }
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = type.label,
                                color = if (selected) Color.White else colors.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Effect Card 4: Amplificador de volumen (%)
            EffectSliderCard(
                title = stringResource(R.string.volume_amp_label),
                enabled = fxState.volumeAmpEnabled,
                percent = fxState.volumeAmpPercent,
                onToggle = onToggleVolumeAmp,
                onPercentChange = onVolumeAmpPercentChange,
                testTagPrefix = "effects_amp",
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Effect Card 5: Compresor nocturno (Switch)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border.copy(alpha = 0.7f), cardShape)
                    .clickable(onClick = onToggleNightCompressor)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, colors.accent, CircleShape)
                        .background(if (fxState.nightCompressorEnabled) colors.accent.copy(alpha = 0.2f) else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Waves,
                        contentDescription = null,
                        tint = colors.accentBright,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.night_compressor_label),
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.5.sp,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = fxState.nightCompressorEnabled,
                    onCheckedChange = { onToggleNightCompressor() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colors.accent,
                        uncheckedThumbColor = colors.textSecondary,
                        uncheckedTrackColor = colors.surfaceElevated,
                    ),
                    modifier = Modifier.testTag("effects_night_compressor_switch"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Effect Card 6: Balance Izquierda / Derecha
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border.copy(alpha = 0.7f), cardShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val balanceLabel = when {
                    fxState.balance < -0.05f -> "Izq ${(-fxState.balance * 100).roundToInt()}%"
                    fxState.balance > 0.05f -> "Der ${(fxState.balance * 100).roundToInt()}%"
                    else -> "Centro"
                }
                Text(
                    text = "${stringResource(R.string.balance_label)} ($balanceLabel)",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
                        contentDescription = "Canal izquierdo",
                        tint = colors.textMuted,
                        modifier = Modifier.size(20.dp),
                    )
                    Slider(
                        value = fxState.balance,
                        onValueChange = onBalanceChange,
                        valueRange = -1f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.accentBright,
                            activeTrackColor = colors.accent,
                            inactiveTrackColor = Color(0xFF2B2B33),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .testTag("effects_balance_slider"),
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Canal derecho",
                        tint = colors.textMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.effects_realtime_note),
                color = colors.textMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EffectSliderCard(
    title: String,
    enabled: Boolean,
    percent: Int,
    onToggle: () -> Unit,
    onPercentChange: (Int) -> Unit,
    testTagPrefix: String,
) {
    val colors = LocalRetumberoColors.current
    val cardShape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.7f), cardShape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PowerToggleIcon(
                active = enabled,
                onClick = onToggle,
                testTag = "${testTagPrefix}_toggle",
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                color = colors.textPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 15.5.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "$percent%",
                color = if (enabled) colors.accentBright else colors.textMuted,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            )
        }
        Slider(
            value = percent / 100f,
            onValueChange = { onPercentChange((it * 100f).roundToInt()) },
            colors = SliderDefaults.colors(
                thumbColor = colors.accentBright,
                activeTrackColor = if (enabled) colors.accent else colors.textMuted,
                inactiveTrackColor = Color(0xFF2B2B33),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .padding(top = 4.dp)
                .testTag("${testTagPrefix}_slider"),
        )
    }
}

@Composable
private fun PowerToggleIcon(
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = LocalRetumberoColors.current
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (active) colors.accent.copy(alpha = 0.18f) else Color.Transparent)
            .border(
                width = 1.5.dp,
                color = if (active) colors.accent else colors.textMuted,
                shape = CircleShape,
            )
            .testTag(testTag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.PowerSettingsNew,
            contentDescription = if (active) "Desactivar" else "Activar",
            tint = if (active) colors.accentBright else colors.textMuted,
            modifier = Modifier.size(18.dp),
        )
    }
}
