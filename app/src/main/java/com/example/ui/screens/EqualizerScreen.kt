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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.EQ_BAND_LABELS
import com.example.model.EQ_PRO_BAND_LABELS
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
    onToggleEnabled: () -> Unit,
    onSelectPreset: (EqPreset) -> Unit,
    onBandChange: (Int, Float) -> Unit,
    onBassBoostChange: (Int) -> Unit,
    onVirtualizerChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    activeAutoEqReason: String? = null,
    onToggleProMode: (Boolean) -> Unit = {},
    onProBandChange: (Int, Float) -> Unit = { _, _ -> },
    onOpenEqPerSong: () -> Unit = {},
    onOpenAutoGenreEq: () -> Unit = {},
    onOpenRtaAnalyzer: () -> Unit = {},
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

            // Encabezado: RETUMBERO RD + Ecualizador + Modo PRO + Switch Maestro
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = colors.accent,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = if (eqState.isProMode) "Ecualizador PRO (31)" else stringResource(R.string.equalizer_title),
                        color = colors.textPrimary,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (eqState.isProMode) 22.sp else 26.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Selector Modo PRO 31 bandas
                val proShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(proShape)
                        .background(
                            if (eqState.isProMode) colors.accent else colors.surfaceElevated
                        )
                        .border(
                            1.dp,
                            if (eqState.isProMode) colors.accentBright else colors.border,
                            proShape,
                        )
                        .testTag("eq_pro_mode_switch")
                        .clickable { onToggleProMode(!eqState.isProMode) }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Modo PRO 31 bandas",
                        tint = if (eqState.isProMode) Color.White else colors.accentBright,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (eqState.isProMode) "31 PRO" else "Modo PRO",
                        color = if (eqState.isProMode) Color.White else colors.textPrimary,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (eqState.enabled) "Activo" else "Original",
                        color = if (eqState.enabled) colors.accentBright else colors.textMuted,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.5.sp,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                    Switch(
                        checked = eqState.enabled,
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

            if (!activeAutoEqReason.isNullOrBlank() && eqState.enabled) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.accent.copy(alpha = 0.14f))
                        .border(1.dp, colors.accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = colors.accentBright,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = activeAutoEqReason,
                        color = colors.accentBright,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Presets desplazables (Personalizado, Bajos Potentes, Bachata, Merengue, Urbano, Balada, Plano)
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
                            .height(48.dp)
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

            Spacer(modifier = Modifier.height(10.dp))

            // Accesos rápidos inteligentes del Ecualizador (Pantalla 34)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EqQuickActionChip(
                    label = "EQ por canción",
                    icon = Icons.Rounded.MusicNote,
                    onClick = onOpenEqPerSong,
                    modifier = Modifier.weight(1f),
                    testTag = "eq_link_per_song",
                )
                EqQuickActionChip(
                    label = "EQ automático",
                    icon = Icons.Rounded.AutoAwesome,
                    onClick = onOpenAutoGenreEq,
                    modifier = Modifier.weight(1f),
                    testTag = "eq_link_auto_genre",
                )
                EqQuickActionChip(
                    label = "Analizador RTA",
                    icon = Icons.Rounded.GraphicEq,
                    onClick = onOpenRtaAnalyzer,
                    modifier = Modifier.weight(1f),
                    testTag = "eq_link_rta",
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Curva de respuesta de frecuencia en vivo (10 o 31 bandas)
            val curveGains = if (eqState.isProMode) eqState.proBandGainsDb else eqState.bandGainsDb
            EqCurveCanvas(
                bandGainsDb = curveGains,
                enabled = eqState.enabled,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Tarjeta de deslizador: 10 bandas clásicas o 31 bandas ISO PRO
            val slidersShape = RoundedCornerShape(16.dp)
            if (eqState.isProMode) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(slidersShape)
                        .background(colors.surface)
                        .border(1.dp, colors.accent.copy(alpha = 0.55f), slidersShape)
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "31 BANDAS ISO (20 Hz – 16 kHz) · Desliza →",
                            color = colors.textSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                        )
                        Text(
                            text = "Volver a 10 bandas",
                            color = colors.accentBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onToggleProMode(false) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("eq_back_to_10_bands"),
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                    ) {
                        itemsIndexed(EQ_PRO_BAND_LABELS) { idx, label ->
                            VerticalEqSlider(
                                label = label,
                                gainDb = eqState.proBandGainsDb.getOrElse(idx) { 0f },
                                enabled = eqState.enabled,
                                onGainChange = { db -> onProBandChange(idx, db) },
                                modifier = Modifier
                                    .width(34.dp)
                                    .fillMaxHeight(),
                            )
                        }
                    }
                }
            } else {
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
                            enabled = eqState.enabled,
                            onGainChange = { db -> onBandChange(idx, db) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Perillas inferiores: Refuerzo de bajos & Virtualizador
            val knobsShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(knobsShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border.copy(alpha = 0.7f), knobsShape)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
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
                        size = 70.dp,
                        ringThickness = 5.dp,
                        showTickDots = false,
                        modifier = Modifier.testTag("eq_knob_bass"),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.bass_boost_label),
                        color = colors.textSecondary,
                        fontSize = 11.5.sp,
                    )
                    Text(
                        text = "${eqState.bassBoostPercent}%",
                        color = colors.accentBright,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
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
                        size = 70.dp,
                        ringThickness = 5.dp,
                        showTickDots = false,
                        modifier = Modifier.testTag("eq_knob_virtualizer"),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.virtualizer_label),
                        color = colors.textSecondary,
                        fontSize = 11.5.sp,
                    )
                    Text(
                        text = "${eqState.virtualizerPercent}%",
                        color = colors.accentBright,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun EqQuickActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    val colors = LocalRetumberoColors.current
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border.copy(alpha = 0.8f), shape)
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.accentBright,
            modifier = Modifier.size(13.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = colors.textPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

