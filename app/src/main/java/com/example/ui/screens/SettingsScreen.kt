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
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AccentColorOption
import com.example.model.AppSettings
import com.example.model.AppThemeOption
import com.example.model.SleepTimerOption
import com.example.model.SortOption
import com.example.ui.components.formatSleepRemaining
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily

@Composable
fun SettingsScreen(
    settings: AppSettings,
    sleepRemainingSec: Int,
    onBack: () -> Unit,
    onSelectTheme: (AppThemeOption) -> Unit,
    onSelectAccent: (AccentColorOption) -> Unit,
    onToggleEqAlwaysActive: (Boolean) -> Unit,
    onToggleGapless: (Boolean) -> Unit,
    onSelectCrossfade: (Int) -> Unit,
    onSelectSleepTimer: (Int) -> Unit,
    onToggleShowLyrics: (Boolean) -> Unit,
    onToggleHighQuality: (Boolean) -> Unit,
    onSelectSortOrder: (SortOption) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current

    var showThemeDialog by remember { mutableStateOf(false) }
    var showAccentDialog by remember { mutableStateOf(false) }
    var showCrossfadeDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }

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

            Spacer(modifier = Modifier.height(6.dp))

            // 1. Tema
            SettingsSelectorRow(
                icon = Icons.Rounded.Palette,
                iconTint = colors.accentBright,
                title = "Tema",
                valueText = settings.theme.label,
                valueAccent = true,
                onClick = { showThemeDialog = true },
                testTag = "settings_theme_row",
            )
            SettingsDivider()

            // 2. Color de acento
            SettingsSelectorRow(
                icon = Icons.Rounded.RadioButtonChecked,
                iconTint = colors.accent,
                title = "Color de acento",
                valueText = settings.accent.label,
                valueAccent = true,
                onClick = { showAccentDialog = true },
                testTag = "settings_accent_row",
            )
            SettingsDivider()

            // 3. Ecualizador siempre activo
            SettingsSwitchRow(
                icon = Icons.Rounded.Equalizer,
                iconTint = colors.accent,
                title = "Ecualizador siempre activo",
                checked = settings.eqAlwaysActive,
                onCheckedChange = onToggleEqAlwaysActive,
                testTag = "settings_eq_always_switch",
            )
            SettingsDivider()

            // 4. Reproducción sin pausas
            SettingsSwitchRow(
                icon = Icons.Rounded.AllInclusive,
                iconTint = colors.accentBright,
                title = "Reproducción sin pausas",
                checked = settings.gaplessPlayback,
                onCheckedChange = onToggleGapless,
                testTag = "settings_gapless_switch",
            )
            SettingsDivider()

            // 5. Fundido cruzado
            SettingsSelectorRow(
                icon = Icons.Rounded.AutoAwesome,
                iconTint = colors.accent,
                title = "Fundido cruzado",
                valueText = if (settings.crossfadeSeconds == 0) "Desactivado" else "${settings.crossfadeSeconds} segundos",
                valueAccent = false,
                onClick = { showCrossfadeDialog = true },
                testTag = "settings_crossfade_row",
            )
            SettingsDivider()

            // 6. Temporizador de apagado
            SettingsSelectorRow(
                icon = Icons.Rounded.Timer,
                iconTint = colors.accentBright,
                title = "Temporizador de apagado",
                valueText = if (sleepRemainingSec > 0) {
                    formatSleepRemaining(sleepRemainingSec)
                } else {
                    "Desactivado"
                },
                valueAccent = sleepRemainingSec > 0,
                onClick = { showSleepDialog = true },
                testTag = "settings_sleep_row",
            )
            SettingsDivider()

            // 7. Mostrar letras de canciones
            SettingsSwitchRow(
                icon = Icons.Rounded.MusicNote,
                iconTint = colors.accent,
                title = "Mostrar letras de canciones",
                checked = settings.showLyrics,
                onCheckedChange = onToggleShowLyrics,
                testTag = "settings_lyrics_switch",
            )
            SettingsDivider()

            // 8. Calidad de audio alta
            SettingsSwitchRow(
                icon = Icons.Rounded.HighQuality,
                iconTint = colors.accentBright,
                title = "Calidad de audio alta",
                checked = settings.highAudioQuality,
                onCheckedChange = onToggleHighQuality,
                testTag = "settings_high_quality_switch",
            )
            SettingsDivider()

            // 9. Ordenar biblioteca por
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

            // 10. Notificaciones de reproducción
            SettingsSwitchRow(
                icon = Icons.Rounded.Notifications,
                iconTint = colors.accentBright,
                title = "Notificaciones de reproducción",
                checked = settings.playbackNotifications,
                onCheckedChange = onToggleNotifications,
                testTag = "settings_notifications_switch",
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Footer Card matching PDF page 7
            val footerShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(footerShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.surface,
                                colors.accentDeep.copy(alpha = 0.25f),
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.border, colors.accent.copy(alpha = 0.75f))
                        ),
                        shape = footerShape,
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .border(1.2.dp, colors.accent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = colors.accentBright,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.settings_footer),
                    color = colors.textSecondary,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Dialog: Tema
    if (showThemeDialog) {
        OptionPickerDialog(
            title = "Tema",
            options = AppThemeOption.entries.map { it.label to (it == settings.theme) },
            onSelect = { idx ->
                onSelectTheme(AppThemeOption.entries[idx])
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false },
        )
    }

    // Dialog: Color de acento
    if (showAccentDialog) {
        OptionPickerDialog(
            title = "Color de acento",
            options = AccentColorOption.entries.map { it.label to (it == settings.accent) },
            onSelect = { idx ->
                onSelectAccent(AccentColorOption.entries[idx])
                showAccentDialog = false
            },
            onDismiss = { showAccentDialog = false },
        )
    }

    // Dialog: Fundido cruzado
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

    // Dialog: Temporizador de apagado
    if (showSleepDialog) {
        OptionPickerDialog(
            title = "Temporizador de apagado",
            options = SleepTimerOption.entries.map { opt ->
                val isSelected = if (opt.minutes == 0) sleepRemainingSec == 0 else opt.minutes == settings.sleepTimerMinutes && sleepRemainingSec > 0
                opt.label to isSelected
            },
            onSelect = { idx ->
                onSelectSleepTimer(SleepTimerOption.entries[idx].minutes)
                showSleepDialog = false
            },
            onDismiss = { showSleepDialog = false },
        )
    }

    // Dialog: Ordenar biblioteca por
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
            .padding(vertical = 14.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp),
        )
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
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val colors = LocalRetumberoColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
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
        title = {
            Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold)
        },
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
