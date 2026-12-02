package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FiberNew
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppSettings
import com.example.model.SleepTimerOption
import com.example.model.SortOption
import com.example.ui.components.formatSleepRemaining
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily
import kotlin.math.roundToInt

/**
 * Screen 6 (PDF page 7): AJUSTES.
 * Strictly audio-safety + playback controls only (NO themes, NO accent pickers, NO footer version text).
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    eqEnabled: Boolean,
    sleepRemainingSec: Int,
    onBack: () -> Unit,
    onToggleEqEnabled: (Boolean) -> Unit,
    onToggleSpeakerProtection: (Boolean) -> Unit,
    onToggleDangerousWarning: (Boolean) -> Unit,
    onToggleSmoothEq: (Boolean) -> Unit,
    onSafeVolumeLimitChange: (Int) -> Unit,
    onToggleEvenVolume: (Boolean) -> Unit,
    onSelectCrossfade: (Int) -> Unit,
    onToggleGapless: (Boolean) -> Unit,
    onSelectSleepTimer: (Int) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onToggleShakeToChange: (Boolean) -> Unit,
    onToggleShowLyrics: (Boolean) -> Unit,
    onToggleHighQuality: (Boolean) -> Unit,
    onSelectSortOrder: (SortOption) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onResetAllSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSleepTimer: () -> Unit = {},
    onOpenEqPerSong: () -> Unit = {},
    onOpenAutoGenreEq: () -> Unit = {},
    onOpenTouchlessControl: () -> Unit = {},
    onOpenDisconnectPause: () -> Unit = {},
    onOpenHeadsetButtons: () -> Unit = {},
    onOpenVolumeMemory: () -> Unit = {},
    onOpenPocketMode: () -> Unit = {},
    onOpenNewSongsScan: () -> Unit = {},
    onOpenWidgetGuide: () -> Unit = {},
) {
    val colors = LocalRetumberoColors.current

    var showCrossfadeDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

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
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            // Top bar: <- RETUMBERO RD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = colors.textPrimary,
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
                    color = colors.accent,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp,
                )
            }

            Text(
                text = stringResource(R.string.settings_title),
                color = colors.textPrimary,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            )

            // SECTION: SONIDO (PDF page 7)
            SettingsSectionLabel("SONIDO")

            SettingsSwitchRow(
                icon = Icons.Rounded.Equalizer,
                iconTint = colors.accent,
                title = "Ecualizador",
                subtitle = "Toca para activarlo o desactivarlo — desactivado, el sonido sale original",
                checked = eqEnabled,
                onCheckedChange = onToggleEqEnabled,
                testTag = "settings_eq_switch",
            )
            SettingsDivider()

            SettingsSwitchRow(
                icon = Icons.Rounded.Speaker,
                iconTint = colors.accentBright,
                title = "Protección de bocinas",
                subtitle = "Te avisa antes de que algo se queme y suaviza picos",
                checked = settings.speakerProtection,
                onCheckedChange = onToggleSpeakerProtection,
                testTag = "settings_speaker_protection_switch",
            )
            SettingsDivider()

            SettingsSwitchRow(
                icon = Icons.Rounded.WarningAmber,
                iconTint = colors.accentBright,
                title = "Advertencia de nivel peligroso",
                subtitle = null,
                checked = settings.dangerousLevelWarning,
                onCheckedChange = onToggleDangerousWarning,
                testTag = "settings_danger_warning_switch",
            )
            SettingsDivider()

            SettingsSwitchRow(
                icon = Icons.Rounded.Waves,
                iconTint = colors.accent,
                title = "Cambios suaves del ecualizador",
                subtitle = "Sin chasquidos ni ruidos al mover los controles",
                checked = settings.smoothEqTransitions,
                onCheckedChange = onToggleSmoothEq,
                testTag = "settings_smooth_eq_switch",
            )
            SettingsDivider()

            // Límite de volumen seguro (90% default)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp, horizontal = 4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = "Límite de volumen seguro",
                        color = colors.textPrimary,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 34.dp, top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Slider(
                        value = settings.safeVolumeLimitPercent.toFloat(),
                        onValueChange = { onSafeVolumeLimitChange(it.roundToInt()) },
                        valueRange = 50f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.accentBright,
                            activeTrackColor = colors.accent,
                            inactiveTrackColor = Color(0xFF2B2B33),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_safe_volume_slider"),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${settings.safeVolumeLimitPercent}%",
                        color = colors.accentBright,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
            SettingsDivider()

            SettingsSwitchRow(
                icon = Icons.Rounded.GraphicEq,
                iconTint = colors.accent,
                title = "Volumen parejo",
                subtitle = "Equilibra automáticamente canciones bajas y altas",
                checked = settings.evenVolumeEnabled,
                onCheckedChange = onToggleEvenVolume,
                testTag = "settings_even_volume_switch",
            )

            Spacer(modifier = Modifier.height(14.dp))

            // SECTION: REPRODUCCIÓN (PDF page 7)
            SettingsSectionLabel("REPRODUCCIÓN")

            SettingsSelectorRow(
                icon = Icons.Rounded.AutoAwesome,
                iconTint = colors.accent,
                title = "Fundido cruzado",
                valueText = if (settings.crossfadeSeconds == 0) "Desactivado" else "${settings.crossfadeSeconds} s",
                valueAccent = false,
                onClick = { showCrossfadeDialog = true },
                testTag = "settings_crossfade_row",
            )
            SettingsDivider()

            SettingsSwitchRow(
                icon = Icons.Rounded.PauseCircleOutline,
                iconTint = colors.accentBright,
                title = "Reproducción sin pausas",
                subtitle = null,
                checked = settings.gaplessPlayback,
                onCheckedChange = onToggleGapless,
                testTag = "settings_gapless_switch",
            )
            SettingsDivider()

            SettingsSelectorRow(
                icon = Icons.Rounded.Timer,
                iconTint = colors.accent,
                title = "Temporizador para dormir",
                valueText = when {
                    settings.sleepEndOfTrack && sleepRemainingSec > 0 -> "Al fin de canción"
                    sleepRemainingSec > 0 -> formatSleepRemaining(sleepRemainingSec)
                    else -> "Nunca"
                },
                valueAccent = sleepRemainingSec > 0,
                onClick = onOpenSleepTimer,
                testTag = "settings_sleep_row",
            )
            SettingsDivider()

            SettingsSwitchRow(
                icon = Icons.Rounded.ScreenLockPortrait,
                iconTint = colors.accent,
                title = "Mantener pantalla encendida",
                subtitle = null,
                checked = settings.keepScreenOn,
                onCheckedChange = onToggleKeepScreenOn,
                testTag = "settings_keep_screen_switch",
            )
            SettingsDivider()

            SettingsSwitchRow(
                icon = Icons.Rounded.Vibration,
                iconTint = colors.accentBright,
                title = "Agita para cambiar",
                subtitle = "1 agite = siguiente, 2 agites = anterior",
                checked = settings.shakeToChangeEnabled,
                onCheckedChange = onToggleShakeToChange,
                testTag = "settings_shake_switch",
            )
            SettingsDivider()

            SettingsSwitchRow(
                icon = Icons.Rounded.MusicNote,
                iconTint = colors.accent,
                title = "Mostrar letras de canciones",
                subtitle = null,
                checked = settings.showLyrics,
                onCheckedChange = onToggleShowLyrics,
                testTag = "settings_lyrics_switch",
            )
            SettingsDivider()

            SettingsSwitchRow(
                icon = Icons.Rounded.HighQuality,
                iconTint = colors.accentBright,
                title = "Calidad de audio alta",
                subtitle = null,
                checked = settings.highAudioQuality,
                onCheckedChange = onToggleHighQuality,
                testTag = "settings_high_quality_switch",
            )
            SettingsDivider()

            SettingsSelectorRow(
                icon = Icons.AutoMirrored.Rounded.Sort,
                iconTint = colors.accent,
                title = "Ordenar biblioteca por",
                valueText = settings.sortOption.label,
                valueAccent = false,
                onClick = { showSortDialog = true },
                testTag = "settings_sort_row",
            )
            SettingsDivider()

            SettingsSwitchRow(
                icon = Icons.Rounded.Notifications,
                iconTint = colors.accentBright,
                title = "Notificaciones de reproducción",
                subtitle = null,
                checked = settings.playbackNotifications,
                onCheckedChange = onToggleNotifications,
                testTag = "settings_notifications_switch",
            )

            Spacer(modifier = Modifier.height(16.dp))

            // SECCIÓN: HERRAMIENTAS INTELIGENTES (Prompt 7)
            SettingsSectionLabel("HERRAMIENTAS INTELIGENTES")

            SettingsSelectorRow(
                icon = Icons.Rounded.MusicNote,
                iconTint = colors.accent,
                title = "EQ por canción",
                valueText = if (settings.perSongEqEnabled) "Activo" else "Apagado",
                valueAccent = settings.perSongEqEnabled,
                onClick = onOpenEqPerSong,
                testTag = "settings_per_song_eq_row",
            )
            SettingsDivider()

            SettingsSelectorRow(
                icon = Icons.Rounded.AutoAwesome,
                iconTint = colors.accentBright,
                title = "EQ automático por género",
                valueText = if (settings.autoGenreEqEnabled) "Activo" else "Apagado",
                valueAccent = settings.autoGenreEqEnabled,
                onClick = onOpenAutoGenreEq,
                testTag = "settings_auto_genre_eq_row",
            )
            SettingsDivider()

            val touchlessOn = settings.touchlessNextEnabled || settings.touchlessPrevEnabled
            SettingsSelectorRow(
                icon = Icons.Rounded.PanTool,
                iconTint = colors.accent,
                title = "Control sin tocar",
                valueText = if (touchlessOn) "Activo" else "Apagado",
                valueAccent = touchlessOn,
                onClick = onOpenTouchlessControl,
                testTag = "settings_touchless_row",
            )
            SettingsDivider()

            val disconnectOn = settings.pauseOnWiredUnplug || settings.pauseOnBluetoothDisconnect
            SettingsSelectorRow(
                icon = Icons.Rounded.BluetoothDisabled,
                iconTint = colors.accentBright,
                title = "Pausa al desconectar",
                valueText = if (disconnectOn) "Activo" else "Apagado",
                valueAccent = disconnectOn,
                onClick = onOpenDisconnectPause,
                testTag = "settings_disconnect_pause_row",
            )
            SettingsDivider()

            SettingsSelectorRow(
                icon = Icons.Rounded.Headset,
                iconTint = colors.accent,
                title = "Botones de los audífonos",
                valueText = if (settings.headsetMultiTapEnabled) "Activo" else "Apagado",
                valueAccent = settings.headsetMultiTapEnabled,
                onClick = onOpenHeadsetButtons,
                testTag = "settings_headset_buttons_row",
            )
            SettingsDivider()

            SettingsSelectorRow(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                iconTint = colors.accentBright,
                title = "Volumen que se recuerda",
                valueText = if (settings.rememberVolumePerOutput) "Activo" else "Apagado",
                valueAccent = settings.rememberVolumePerOutput,
                onClick = onOpenVolumeMemory,
                testTag = "settings_volume_memory_row",
            )
            SettingsDivider()

            SettingsSelectorRow(
                icon = Icons.Rounded.PhonelinkLock,
                iconTint = colors.accent,
                title = "Modo bolsillo",
                valueText = if (settings.pocketModeEnabled) "Activo" else "Apagado",
                valueAccent = settings.pocketModeEnabled,
                onClick = onOpenPocketMode,
                testTag = "settings_pocket_mode_row",
            )
            SettingsDivider()

            SettingsSelectorRow(
                icon = Icons.Rounded.FiberNew,
                iconTint = colors.accentBright,
                title = "Canciones nuevas (Escaneo)",
                valueText = if (settings.autoScanNewSongs) "Auto" else "Manual",
                valueAccent = settings.autoScanNewSongs,
                onClick = onOpenNewSongsScan,
                testTag = "settings_new_songs_row",
            )
            SettingsDivider()

            SettingsSelectorRow(
                icon = Icons.Rounded.Widgets,
                iconTint = colors.accent,
                title = "Widget de pantalla de inicio",
                valueText = "Ver / Fijar",
                valueAccent = false,
                onClick = onOpenWidgetGuide,
                testTag = "settings_widget_guide_row",
            )

            Spacer(modifier = Modifier.height(16.dp))

            // SECTION: GENERAL (PDF page 7)
            SettingsSectionLabel("GENERAL")

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showResetConfirmDialog = true },
                border = BorderStroke(1.2.dp, colors.accent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_reset_button"),
            ) {
                Text(
                    text = "RESTABLECER TODOS LOS AJUSTES",
                    color = colors.accentBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 0.6.sp,
                )
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    if (showCrossfadeDialog) {
        val choices = listOf(0, 2, 4, 6, 8, 10)
        OptionPickerDialog(
            title = "Fundido cruzado",
            options = choices.map { sec ->
                (if (sec == 0) "Desactivado" else "$sec segundos") to (sec == settings.crossfadeSeconds)
            },
            onSelect = { idx ->
                onSelectCrossfade(choices[idx])
                showCrossfadeDialog = false
            },
            onDismiss = { showCrossfadeDialog = false },
        )
    }

    // El diálogo rápido se reemplaza por la pantalla completa Temporizador para dormir (Pantalla 45)

    if (showSortDialog) {
        OptionPickerDialog(
            title = "Ordenar biblioteca por",
            options = SortOption.entries.map { it.label to (it == settings.sortOption) },
            onSelect = { idx ->
                onSelectSortOrder(SortOption.entries[idx])
                showSortDialog = false
            },
            onDismiss = { showSortDialog = false },
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            containerColor = colors.surfaceElevated,
            title = {
                Text("¿Restablecer ajustes?", color = colors.textPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Se restaurarán el ecualizador, los efectos de sonido y las preferencias de audio a sus valores iniciales.",
                    color = colors.textSecondary,
                    fontSize = 14.sp,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetAllSettings()
                        showResetConfirmDialog = false
                    },
                ) {
                    Text("RESTABLECER", color = colors.accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancelar", color = colors.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun SettingsSectionLabel(title: String) {
    val colors = LocalRetumberoColors.current
    Text(
        text = title,
        color = colors.accentBright,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
    )
}

@Composable
private fun SettingsSelectorRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    valueText: String,
    valueAccent: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = LocalRetumberoColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = valueText,
            color = if (valueAccent) colors.accentBright else colors.textSecondary,
            fontSize = 14.sp,
            fontWeight = if (valueAccent) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val colors = LocalRetumberoColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = colors.surfaceElevated,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsDivider() {
    val colors = LocalRetumberoColors.current
    HorizontalDivider(
        thickness = 0.6.dp,
        color = colors.border.copy(alpha = 0.45f),
    )
}

@Composable
private fun OptionPickerDialog(
    title: String,
    options: List<Pair<String, Boolean>>,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalRetumberoColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                options.forEachIndexed { idx, (label, selected) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(idx) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = { onSelect(idx) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colors.accent,
                                unselectedColor = colors.textSecondary,
                            ),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(label, color = colors.textPrimary, fontSize = 15.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = colors.accent)
            }
        },
    )
}
