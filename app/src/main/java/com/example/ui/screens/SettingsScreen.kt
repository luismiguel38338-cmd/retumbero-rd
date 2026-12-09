package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.imageLoader
import com.example.R
import com.example.auth.FirebaseConfig
import com.example.auth.GoogleSignIn
import com.example.model.AppSettings
import com.example.ui.components.AppPanelCard
import com.example.ui.components.AppSectionHeader
import com.example.ui.components.BottomNavTab
import com.example.ui.components.CustomBackgroundBackdrop
import com.example.ui.components.RetumbonAnimatedPill
import com.example.ui.components.RetumbonSecondaryButton
import com.example.ui.components.RetumberoBottomBar
import com.example.ui.components.formatSleepRemaining
import com.example.ui.navigation.RetumberoRoute
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.AppAccentColor
import com.example.ui.theme.SpaceGroteskFamily
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

/**
 * Pantalla 7 (PDF pág. 9): AJUSTES.
 * Secciones Cuenta, Apariencia, Reproducción, Copia de seguridad y Acerca de.
 * La apariencia (v1.3.0) permite elegir el color de acento y un fondo con
 * oscurecimiento; por defecto se conserva el Rojo LM histórico:
 * 1. Motor de bajo activado
 * 2. Protección de bocinas
 * 3. Límite de volumen seguro 90%
 * 4. Cambios suaves
 * 5. Fundido cruzado (deslizador 0–12 s)
 * 6. Reproducción sin pausas
 * 7. Temporizador
 * 8. Mantener pantalla encendida
 * 9. Restablecer ajustes
 * Segunda tarjeta «REPRODUCCIÓN Y COPIA» (v1.2.0): pausa al desconectar audífonos/Bluetooth,
 * «Sigue donde ibas», duración del fundido del temporizador y copia de seguridad JSON
 * (exportar/importar todos los ajustes y presets DSP).
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    accentColor: AppAccentColor = AppAccentColor.ROJO_LM,
    customBackgroundUri: String? = null,
    onAccentColorChange: (AppAccentColor) -> Unit = {},
    onCustomBackgroundChange: (String?) -> Unit = {},
    bassEngineEnabled: Boolean,
    sleepRemainingSec: Int,
    onToggleBassEngine: (Boolean) -> Unit,
    onToggleSpeakerProtection: (Boolean) -> Unit,
    onSafeVolumeLimitChange: (Int) -> Unit,
    onToggleSmoothEq: (Boolean) -> Unit,
    onSelectCrossfade: (Int) -> Unit,
    onToggleGapless: (Boolean) -> Unit,
    onSelectSleepTimer: (Int) -> Unit,
    onOpenSleepTimer: () -> Unit,
    onSelectSleepFadeSeconds: (Int) -> Unit,
    onTogglePauseWired: (Boolean) -> Unit,
    onTogglePauseBluetooth: (Boolean) -> Unit,
    onToggleResumeOnLaunch: (Boolean) -> Unit,
    onToggleShakeToChange: (Boolean) -> Unit = {},
    onExportBackup: (Context, Uri, (Boolean) -> Unit) -> Unit,
    onRestoreBackup: (Context, Uri, (Boolean) -> Unit) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onResetAllSettings: () -> Unit,
    onWithdrawConsent: () -> Unit,
    onRedoInitialSetup: () -> Unit,
    onNavigateTab: (RetumberoRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    var showCrossfadeDialog by remember { mutableStateOf(false) }
    var showSleepFadeDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var backupStatus by remember { mutableStateOf<String?>(null) }
    var coverCacheStatus by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val firebaseConfigured = remember(context) { FirebaseConfig.isConfigured(context) }
    val firebaseAuth = remember(firebaseConfigured) {
        if (firebaseConfigured) {
            runCatching { FirebaseAuth.getInstance() }.getOrNull()
        } else {
            null
        }
    }
    var googleUser by remember(firebaseAuth) {
        mutableStateOf<FirebaseUser?>(firebaseAuth?.currentUser)
    }
    var googleSigningIn by remember { mutableStateOf(false) }
    var googleAuthError by remember { mutableStateOf<String?>(null) }
    val googleAuthScope = rememberCoroutineScope()

    DisposableEffect(firebaseAuth) {
        val listener = firebaseAuth?.let { auth ->
            FirebaseAuth.AuthStateListener { updatedAuth ->
                googleUser = updatedAuth.currentUser
            }
        }
        if (firebaseAuth != null && listener != null) {
            firebaseAuth.addAuthStateListener(listener)
        }
        onDispose {
            if (firebaseAuth != null && listener != null) {
                firebaseAuth.removeAuthStateListener(listener)
            }
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            onExportBackup(context, uri) { ok ->
                backupStatus = if (ok) "Copia guardada correctamente." else "No se pudo guardar la copia."
            }
        }
    }
    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onRestoreBackup(context, uri) { ok ->
                backupStatus = if (ok) "Copia restaurada: ajustes y presets aplicados." else "Ese archivo no es una copia válida."
            }
        }
    }
    val backgroundPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: SecurityException) {
                // Si el proveedor no concede permiso persistente, Coil fallará al
                // cargar y el fondo volverá al negro sin romper la pantalla.
            }
            onCustomBackgroundChange(uri.toString())
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        CustomBackgroundBackdrop(backgroundUri = customBackgroundUri)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            AppSectionHeader(
                title = "AJUSTES",
                subtitle = "Cuenta, apariencia, reproducción y seguridad",
                icon = Icons.Rounded.Settings,
            )

            Spacer(modifier = Modifier.height(18.dp))

            val cardShape = RoundedCornerShape(18.dp)

            AppSectionHeader(
                title = "Cuenta",
                subtitle = "Google, términos y configuración inicial de tu app",
                icon = Icons.Rounded.AccountCircle,
            )

            Spacer(modifier = Modifier.height(8.dp))

            AppPanelCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Cuenta de Google",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Opcional: entra con tu cuenta de Google. La app funciona igual sin cuenta.",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val signedInUser = googleUser
                    if (signedInUser != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (signedInUser.photoUrl != null) {
                                AsyncImage(
                                    model = signedInUser.photoUrl,
                                    contentDescription = "Foto de perfil de Google",
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF2A2A32)),
                                    contentScale = ContentScale.Crop,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = "Cuenta de Google",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(52.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = signedInUser.displayName?.takeIf { it.isNotBlank() }
                                        ?: "Cuenta de Google",
                                    color = colors.textPrimary,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = signedInUser.email ?: "Sin correo visible",
                                    color = colors.textSecondary,
                                    fontSize = 12.5.sp,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        RetumbonSecondaryButton(
                            text = "Cerrar sesión",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                firebaseAuth?.signOut()
                                googleUser = null
                                googleAuthError = null
                            },
                            testTag = "settings_google_sign_out_button",
                        )
                    } else {
                        Button(
                            onClick = {
                                if (firebaseAuth != null && !googleSigningIn) {
                                    googleSigningIn = true
                                    googleAuthError = null
                                    googleAuthScope.launch {
                                        val result = GoogleSignIn.signIn(context)
                                        googleSigningIn = false
                                        result
                                            .onSuccess { signedIn -> googleUser = signedIn }
                                            .onFailure { error -> googleAuthError = error.message }
                                    }
                                }
                            },
                            enabled = firebaseConfigured && firebaseAuth != null && !googleSigningIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("settings_google_sign_in_button"),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF1F1F1F),
                                disabledContainerColor = Color(0xFFE7E7E7),
                                disabledContentColor = Color(0xFF73737A),
                            ),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_google_g),
                                contentDescription = "Google",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (googleSigningIn) "Iniciando sesión…" else "Continuar con Google",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        if (!firebaseConfigured || firebaseAuth == null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Firebase todavía no está configurado en esta compilación " +
                                    "(falta google-services.json). El botón está deshabilitado y la app " +
                                    "sigue funcionando sin cuenta.",
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                    }

                    if (!googleAuthError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "⚠️ $googleAuthError",
                            color = Color(0xFFFF8A80),
                            fontSize = 12.sp,
                            modifier = Modifier.testTag("settings_google_auth_error"),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Opciones legales y de bienvenida inicial solicitadas en el flujo de Ajustes
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Color(0xFF121216))
                    .border(1.dp, Color(0xFF24242C), cardShape),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("settings_view_terms_button")
                        .clickable { showTermsDialog = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Ver los términos",
                        color = colors.textPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                    )
                }
                SettingsRowDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("settings_redo_initial_setup_button")
                        .clickable(onClick = onRedoInitialSetup)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Rehacer configuración inicial",
                        color = colors.textPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))

            AppSectionHeader(
                title = "Apariencia",
                subtitle = "Color de la aplicación y fondo personalizado",
                icon = Icons.Rounded.Palette,
            )

            Spacer(modifier = Modifier.height(8.dp))

            AppPanelCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Color de la aplicación",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Cambia botones, controles y estados activos en toda la app.",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AppAccentColor.entries.chunked(3).forEach { accentRow ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            accentRow.forEach { accent ->
                                RetumbonAnimatedPill(
                                    modifier = Modifier.weight(1f),
                                    selected = accentColor == accent,
                                    onClick = { onAccentColorChange(accent) },
                                    testTag = "settings_accent_${accent.key}",
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(accent.accent)
                                                .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = accent.label,
                                            color = if (accentColor == accent) Color.White else colors.textPrimary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    HorizontalDivider(color = colors.border.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Fondo personalizado",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (customBackgroundUri.isNullOrBlank()) {
                            "Fondo negro puro. Elige una imagen de tu galería si quieres personalizarlo."
                        } else {
                            "Imagen activa con oscurecimiento para que el texto se siga leyendo bien."
                        },
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RetumbonSecondaryButton(
                            text = "Elegir imagen",
                            icon = Icons.Rounded.Image,
                            modifier = Modifier.weight(1f),
                            onClick = { backgroundPickerLauncher.launch(arrayOf("image/*")) },
                            testTag = "settings_custom_background_pick",
                        )
                        if (!customBackgroundUri.isNullOrBlank()) {
                            RetumbonSecondaryButton(
                                text = "Quitar fondo",
                                modifier = Modifier.weight(1f),
                                onClick = { onCustomBackgroundChange(null) },
                                testTag = "settings_custom_background_remove",
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            AppSectionHeader(
                title = "Reproducción",
                subtitle = "Sonido, seguridad y temporizador",
                icon = Icons.Rounded.PlayCircle,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Color(0xFF121216))
                    .border(1.dp, Color(0xFF24242C), cardShape),
            ) {
                SettingsRedSwitchRow(
                    title = "Motor de bajo activado",
                    subtitle = null,
                    checked = bassEngineEnabled,
                    onCheckedChange = onToggleBassEngine,
                    testTag = "settings_bass_engine_switch",
                )
                SettingsRowDivider()

                SettingsRedSwitchRow(
                    title = "Protección de bocinas",
                    subtitle = null,
                    checked = settings.speakerProtection,
                    onCheckedChange = onToggleSpeakerProtection,
                    testTag = "settings_speaker_protection_switch",
                )
                SettingsRowDivider()

                SettingsRedSwitchRow(
                    title = "Límite de volumen seguro 90%",
                    subtitle = null,
                    checked = settings.safeVolumeLimitPercent <= 90,
                    onCheckedChange = { safeOn ->
                        onSafeVolumeLimitChange(if (safeOn) 90 else 100)
                    },
                    testTag = "settings_safe_volume_switch",
                )
                SettingsRowDivider()

                SettingsRedSwitchRow(
                    title = "Cambios suaves",
                    subtitle = null,
                    checked = settings.smoothEqTransitions,
                    onCheckedChange = onToggleSmoothEq,
                    testTag = "settings_smooth_eq_switch",
                )
                SettingsRowDivider()

                val crossfadeOn = settings.crossfadeSeconds > 0
                SettingsRedSwitchRow(
                    title = "Fundido cruzado",
                    subtitle = if (crossfadeOn) "${settings.crossfadeSeconds} s" else null,
                    checked = crossfadeOn,
                    onCheckedChange = { enabled ->
                        onSelectCrossfade(if (enabled) 6 else 0)
                    },
                    onRowClick = { showCrossfadeDialog = true },
                    testTag = "settings_crossfade_switch",
                )
                SettingsRowDivider()

                SettingsRedSwitchRow(
                    title = "Reproducción sin pausas",
                    subtitle = null,
                    checked = settings.gaplessPlayback,
                    onCheckedChange = onToggleGapless,
                    testTag = "settings_gapless_switch",
                )
                SettingsRowDivider()

                val timerOn = sleepRemainingSec > 0 || settings.sleepEndOfTrack
                val timerSubtitle = when {
                    settings.sleepEndOfTrack && sleepRemainingSec > 0 -> "Al fin de canción"
                    sleepRemainingSec > 0 -> formatSleepRemaining(sleepRemainingSec)
                    else -> null
                }
                SettingsRedSwitchRow(
                    title = "Temporizador",
                    subtitle = timerSubtitle,
                    checked = timerOn,
                    onCheckedChange = { enabled ->
                        onSelectSleepTimer(if (enabled) 30 else 0)
                    },
                    onRowClick = onOpenSleepTimer,
                    testTag = "settings_timer_switch",
                )
                SettingsRowDivider()

                SettingsRedSwitchRow(
                    title = "Mantener pantalla encendida",
                    subtitle = null,
                    checked = settings.keepScreenOn,
                    onCheckedChange = onToggleKeepScreenOn,
                    testTag = "settings_keep_screen_switch",
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Color(0xFF121216))
                    .border(1.dp, Color(0xFF24242C), cardShape),
            ) {
                SettingsRedSwitchRow(
                    title = "Pausar al desconectar audífonos",
                    subtitle = null,
                    checked = settings.pauseOnWiredUnplug,
                    onCheckedChange = onTogglePauseWired,
                    testTag = "settings_pause_wired_switch",
                )
                SettingsRowDivider()

                SettingsRedSwitchRow(
                    title = "Pausar al desconectar Bluetooth",
                    subtitle = null,
                    checked = settings.pauseOnBluetoothDisconnect,
                    onCheckedChange = onTogglePauseBluetooth,
                    testTag = "settings_pause_bt_switch",
                )
                SettingsRowDivider()

                SettingsRedSwitchRow(
                    title = "Sigue donde ibas",
                    subtitle = "Restaura tu última canción y posición al abrir",
                    checked = settings.resumeOnLaunchEnabled,
                    onCheckedChange = onToggleResumeOnLaunch,
                    testTag = "settings_resume_launch_switch",
                )
                SettingsRowDivider()

                SettingsRedSwitchRow(
                    title = "Agitar para cambiar de canción",
                    subtitle = "Agita el teléfono para pasar a la siguiente (solo mientras suena)",
                    checked = settings.shakeToChangeEnabled,
                    onCheckedChange = onToggleShakeToChange,
                    testTag = "settings_shake_skip_switch",
                )
                SettingsRowDivider()

                SettingsActionRow(
                    title = "Fundido del temporizador",
                    subtitle = "El volumen baja poco a poco durante los últimos ${settings.sleepFadeSeconds} s",
                    testTag = "settings_sleep_fade_button",
                    onClick = { showSleepFadeDialog = true },
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            AppSectionHeader(
                title = "Copia de seguridad",
                subtitle = "Guarda o restaura tus ajustes y presets DSP",
                icon = Icons.Rounded.Backup,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Color(0xFF121216))
                    .border(1.dp, Color(0xFF24242C), cardShape),
            ) {
                SettingsActionRow(
                    title = "Exportar copia de seguridad",
                    subtitle = "Todos tus ajustes y presets DSP en un archivo JSON",
                    testTag = "settings_export_backup_button",
                    onClick = { exportBackupLauncher.launch("retumbon-rd-respaldo.json") },
                )
                SettingsRowDivider()

                SettingsActionRow(
                    title = "Importar copia de seguridad",
                    subtitle = "Restaura ajustes y presets desde un archivo JSON",
                    testTag = "settings_import_backup_button",
                    onClick = { importBackupLauncher.launch(arrayOf("application/json", "text/plain")) },
                )
            }

            if (!backupStatus.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = backupStatus!!,
                    color = colors.accentBright,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            AppSectionHeader(
                title = "Acerca de",
                subtitle = "Información y restablecimiento de la app",
                icon = Icons.Rounded.Info,
            )

            Spacer(modifier = Modifier.height(8.dp))

            AppPanelCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag("settings_reset_button")
                        .clickable { showResetConfirmDialog = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Restablecer ajustes",
                        color = colors.textPrimary,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                    )
                }

                SettingsRowDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag("settings_clear_cover_cache_button")
                        .clickable {
                            googleAuthScope.launch {
                                val loader = context.imageLoader
                                val beforeBytes = loader.diskCache?.size ?: 0L
                                loader.memoryCache?.clear()
                                loader.diskCache?.clear()
                                val afterBytes = loader.diskCache?.size ?: 0L
                                val freedBytes = (beforeBytes - afterBytes).coerceAtLeast(0L)
                                coverCacheStatus = if (freedBytes > 0L) {
                                    "Caché de portadas limpiada: se liberaron " +
                                        String.format("%.1f", freedBytes / 1048576.0) + " MB."
                                } else {
                                    "Caché de portadas limpiada. Ya estaba casi vacía."
                                }
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Limpiar caché de portadas",
                            color = colors.textPrimary,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = "Borra las portadas guardadas (memoria y disco) para liberar espacio",
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                    )
                }
                if (!coverCacheStatus.isNullOrBlank()) {
                    Text(
                        text = coverCacheStatus!!,
                        color = colors.accentBright,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("settings_cover_cache_status"),
                    )
                }

                SettingsRowDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = colors.accentBright,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Retumbón RD",
                            color = colors.textPrimary,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Versión 1.3.1 · Solo música guardada en tu teléfono",
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

            RetumberoBottomBar(
                currentTab = BottomNavTab.SETTINGS,
                onTabSelected = onNavigateTab,
            )
        }
    }

    if (showCrossfadeDialog) {
        var crossfadeDraft by remember { mutableStateOf(settings.crossfadeSeconds.toFloat()) }
        AlertDialog(
            onDismissRequest = { showCrossfadeDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Fundido cruzado", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = if (crossfadeDraft <= 0f) "Desactivado" else "${crossfadeDraft.toInt()} segundos",
                        color = colors.accentBright,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Slider(
                        value = crossfadeDraft,
                        onValueChange = { crossfadeDraft = it },
                        valueRange = 0f..12f,
                        steps = 11,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.accentBright,
                            activeTrackColor = colors.accent,
                            inactiveTrackColor = Color(0xFF28282E),
                        ),
                        modifier = Modifier.testTag("settings_crossfade_slider"),
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("0 s (sin fundido)", color = colors.textSecondary, fontSize = 11.5.sp, modifier = Modifier.weight(1f))
                        Text("12 s", color = colors.textSecondary, fontSize = 11.5.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelectCrossfade(crossfadeDraft.toInt())
                        showCrossfadeDialog = false
                    },
                ) {
                    Text("Aplicar", color = colors.accentBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCrossfadeDialog = false }) {
                    Text("Cancelar", color = colors.textSecondary)
                }
            },
        )
    }

    if (showSleepFadeDialog) {
        val fadeChoices = listOf(10, 30, 60)
        AlertDialog(
            onDismissRequest = { showSleepFadeDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Fundido del temporizador", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    fadeChoices.forEach { sec ->
                        val selected = settings.sleepFadeSeconds == sec
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectSleepFadeSeconds(sec)
                                    showSleepFadeDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onSelectSleepFadeSeconds(sec)
                                    showSleepFadeDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = colors.accentBright,
                                    unselectedColor = colors.textSecondary,
                                ),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Últimos $sec segundos",
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepFadeDialog = false }) {
                    Text("Cerrar", color = colors.accentBright)
                }
            },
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
                    "Se restaurarán el motor de bajo, el ecualizador de 31 bandas, los efectos espaciales y las preferencias de seguridad.",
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
                    Text("RESTABLECER", color = colors.accentBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancelar", color = colors.textSecondary)
                }
            },
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = colors.surfaceElevated,
            title = {
                Text("Términos y privacidad", color = colors.textPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                    Text(
                        "• Uso de datos locales para mejorar tu experiencia musical.",
                        color = colors.textSecondary,
                        fontSize = 13.5.sp,
                    )
                    Text(
                        "• Procesamos información conforme a nuestra política de privacidad.",
                        color = colors.textSecondary,
                        fontSize = 13.5.sp,
                    )
                    Text(
                        "• RETUMBÓN RD reproduce únicamente archivos locales guardados en tu teléfono.",
                        color = colors.textSecondary,
                        fontSize = 13.5.sp,
                    )
                    Text(
                        "• Edad mínima requerida: 13 años.",
                        color = colors.textSecondary,
                        fontSize = 13.5.sp,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Aceptar", color = colors.accentBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showTermsDialog = false
                        onWithdrawConsent()
                    },
                ) {
                    Text("Retirar consentimiento", color = colors.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun SettingsRedSwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    onRowClick: (() -> Unit)? = null,
) {
    val colors = LocalRetumberoColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clickable {
                if (onRowClick != null) onRowClick() else onCheckedChange(!checked)
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = colors.accentBright,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.accentBright,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = Color(0xFF26262F),
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String?,
    testTag: String,
    onClick: () -> Unit,
) {
    val colors = LocalRetumberoColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary,
        )
    }
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        thickness = 0.7.dp,
        color = Color(0xFF202028),
        modifier = Modifier.padding(horizontal = 16.dp),
    )
}
