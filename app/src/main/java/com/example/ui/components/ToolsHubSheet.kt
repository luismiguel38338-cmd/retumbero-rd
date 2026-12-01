package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Transform
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.navigation.RetumberoRoute
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily

private data class ToolEntry(
    val title: String,
    val icon: ImageVector,
    val route: RetumberoRoute,
    val tag: String,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ToolsHubSheet(
    currentTrackId: Long?,
    onDismiss: () -> Unit,
    onNavigate: (RetumberoRoute) -> Unit,
    onReplayTutorial: () -> Unit,
) {
    val colors = LocalRetumberoColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val audioTools = listOf(
        ToolEntry("Conexión y bajo", Icons.Rounded.BluetoothAudio, RetumberoRoute.SubwooferConnection, "tool_subwoofer"),
        ToolEntry("Modo Fiesta", Icons.Rounded.AutoAwesome, RetumberoRoute.PartyMode, "tool_party"),
        ToolEntry("Prueba bocinas", Icons.Rounded.Speaker, RetumberoRoute.SpeakerTest, "tool_speaker"),
        ToolEntry("Modo Carro", Icons.Rounded.DirectionsCar, RetumberoRoute.CarMode, "tool_car"),
        ToolEntry("Android Auto", Icons.Rounded.DirectionsCar, RetumberoRoute.AndroidAuto, "tool_auto"),
        ToolEntry("Volumen parejo", Icons.Rounded.GraphicEq, RetumberoRoute.EvenVolume, "tool_even_vol"),
        ToolEntry("Velocidad y tono", Icons.Rounded.Speed, RetumberoRoute.SpeedPitch, "tool_speed"),
        ToolEntry("Enviar a la TV", Icons.Rounded.Cast, RetumberoRoute.CastToTv, "tool_tv"),
        ToolEntry("Mini flotante", Icons.Rounded.PictureInPictureAlt, RetumberoRoute.FloatingPlayer, "tool_floating"),
    )

    val libraryTools = listOf(
        ToolEntry("Mis carpetas", Icons.Rounded.Folder, RetumberoRoute.Folders, "tool_folders"),
        ToolEntry("Videos", Icons.Rounded.VideoLibrary, RetumberoRoute.Videos, "tool_videos"),
        ToolEntry("Carpetas ocultas", Icons.Rounded.FolderOff, RetumberoRoute.HiddenFolders, "tool_hidden"),
        ToolEntry("Editar canción", Icons.Rounded.Edit, RetumberoRoute.EditTrack(currentTrackId), "tool_edit"),
        ToolEntry("Limpiar duplicados", Icons.Rounded.CleaningServices, RetumberoRoute.DuplicateCleaner, "tool_duplicates"),
        ToolEntry("Portadas auto", Icons.Rounded.ImageSearch, RetumberoRoute.AutoCoverArt, "tool_covers"),
        ToolEntry("Convertidor", Icons.Rounded.Transform, RetumberoRoute.Converter, "tool_converter"),
        ToolEntry("Compartir", Icons.Rounded.Share, RetumberoRoute.ShareTrack(currentTrackId), "tool_share"),
    )

    val utilityTools = listOf(
        ToolEntry("Crear tono", Icons.Rounded.ContentCut, RetumberoRoute.RingtoneMaker(currentTrackId), "tool_ringtone"),
        ToolEntry("Grabadora voz", Icons.Rounded.Mic, RetumberoRoute.VoiceRecorder, "tool_recorder"),
        ToolEntry("Despertador", Icons.Rounded.Alarm, RetumberoRoute.MusicAlarm, "tool_alarm"),
        ToolEntry("Agita cambiar", Icons.Rounded.Vibration, RetumberoRoute.ShakeToSkip, "tool_shake"),
        ToolEntry("Último sonado", Icons.Rounded.History, RetumberoRoute.History, "tool_history"),
        ToolEntry("Sigue donde ibas", Icons.Rounded.PlayCircleOutline, RetumberoRoute.ResumeListening, "tool_resume"),
        ToolEntry("Copia seguridad", Icons.Rounded.Backup, RetumberoRoute.BackupRestore, "tool_backup"),
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "HERRAMIENTAS",
                        color = colors.accent,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                    )
                    Text(
                        text = "Todas las funciones extra",
                        color = colors.textPrimary,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(50))
                        .clickable {
                            onDismiss()
                            onReplayTutorial()
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.HelpOutline, null, tint = colors.accentBright, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Guía", color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ToolSection("AUDIO, CARRO Y POTENCIA", audioTools, onSelect = {
                onDismiss()
                onNavigate(it)
            })
            Spacer(modifier = Modifier.height(14.dp))
            ToolSection("MÚSICA, ARCHIVOS Y VIDEOS", libraryTools, onSelect = {
                onDismiss()
                onNavigate(it)
            })
            Spacer(modifier = Modifier.height(14.dp))
            ToolSection("UTILIDADES Y REPRODUCTOR", utilityTools, onSelect = {
                onDismiss()
                onNavigate(it)
            })
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ToolSection(
    title: String,
    items: List<ToolEntry>,
    onSelect: (RetumberoRoute) -> Unit,
) {
    val colors = LocalRetumberoColors.current
    Text(
        text = title,
        color = colors.textSecondary,
        fontFamily = JetBrainsMonoFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
    )
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 3,
    ) {
        items.forEach { entry ->
            val shape = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border.copy(alpha = 0.7f), shape)
                    .testTag(entry.tag)
                    .clickable { onSelect(entry.route) }
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = entry.icon,
                        contentDescription = entry.title,
                        tint = colors.accentBright,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = entry.title,
                    color = colors.textPrimary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
