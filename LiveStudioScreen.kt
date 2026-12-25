package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.OverlayPresetEntity
import com.example.data.local.StreamNoteEntity
import com.example.data.local.StreamSessionEntity
import com.example.data.model.GameCatalog
import com.example.data.model.LiveSessionRuntime
import com.example.data.model.StreamDraft
import com.example.data.model.formatDuration
import com.example.service.ScreenCaptureService
import com.example.ui.components.CameraFacecamPreview
import com.example.ui.components.LiveBadgePill
import com.example.ui.components.MicLevelBar
import com.example.ui.components.StreamOverlayPreviewCanvas
import com.example.ui.components.TelemetryChip
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NeonMint
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.TourneyAmber
import com.example.ui.viewmodel.PulseCastViewModel

@Composable
fun LiveStudioScreen(
    draft: StreamDraft,
    activeOverlay: OverlayPresetEntity?,
    runtime: LiveSessionRuntime,
    notes: List<StreamNoteEntity>,
    summarySession: StreamSessionEntity?,
    viewModel: PulseCastViewModel,
    onNavigateBack: () -> Unit,
    onExitAfterSummary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var noteInput by remember { mutableStateOf("") }
    var showEndConfirm by remember { mutableStateOf(false) }

    var hasMicPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var hasNotifPerm by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
            } else true,
        )
    }

    val mediaProjectionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            ScreenCaptureService.start(
                context = context,
                resultCode = result.resultCode,
                data = result.data!!,
                title = draft.title.ifBlank { "PulseCast Live" },
            )
            viewModel.updateScreenCaptureState(true)
        } else {
            viewModel.updateScreenCaptureState(false)
        }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifPerm = granted
        val mpm = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjectionLauncher.launch(mpm.createScreenCaptureIntent())
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasMicPerm = granted
        if (granted) {
            viewModel.startMicMeter()
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPerm = granted
        if (granted && !runtime.isFacecamOn) {
            viewModel.toggleLiveFacecam()
        }
    }

    LaunchedEffect(Unit) {
        if (!runtime.isActive) {
            viewModel.beginLiveSession(
                screenCaptureGranted = false,
                hasMicPermission = hasMicPerm,
            )
        } else if (hasMicPerm && !runtime.isMicMuted) {
            viewModel.startMicMeter()
        }
    }

    BackHandler {
        onNavigateBack()
    }

    val selectedGame = GameCatalog.findById(draft.gameId)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
        ) {
            // Top Live Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("live_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                    )
                }

                LiveBadgePill(
                    label = formatDuration(runtime.elapsedSeconds),
                    color = if (runtime.isShieldActive) TourneyAmber else LiveCrimson,
                )

                Button(
                    onClick = { showEndConfirm = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LiveCrimson,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("live_end_stream_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.action_end_stream))
                }
            }

            // Live 16:9 Monitor
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StreamOverlayPreviewCanvas(
                    gameThumbnailRes = selectedGame.thumbnailRes,
                    thumbnailUri = draft.thumbnailUri,
                    overlay = activeOverlay,
                    streamTitle = draft.title,
                    showOverlay = runtime.isOverlayVisible,
                    showLiveIndicator = true,
                    liveTimerText = if (runtime.isShieldActive) "BRB" else "LIVE",
                    isShieldActive = runtime.isShieldActive,
                    showFacecamSlot = runtime.isFacecamOn,
                    facecamContent = if (runtime.isFacecamOn && hasCameraPerm) {
                        { CameraFacecamPreview(isFrontCamera = runtime.isFrontCamera) }
                    } else null,
                )

                // Telemetry & Real Screen Capture Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TelemetryChip(
                            label = "${draft.resolution.label} • ${draft.fps}fps",
                            accent = SignalCyan,
                        )
                        TelemetryChip(
                            label = if (runtime.isScreenCaptureGranted) "CAPTURE ON" else "MONITOR",
                            accent = if (runtime.isScreenCaptureGranted) NeonMint else TourneyAmber,
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
                                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val mpm = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                                    mediaProjectionLauncher.launch(mpm.createScreenCaptureIntent())
                                }
                            }
                            .testTag("live_start_capture_button"),
                        shape = RoundedCornerShape(10.dp),
                        color = SignalCyan.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, SignalCyan),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cast,
                                contentDescription = null,
                                tint = SignalCyan,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (runtime.isScreenCaptureGranted) "Restart" else "Capture",
                                style = MaterialTheme.typography.labelSmall,
                                color = SignalCyan,
                            )
                        }
                    }
                }

                // Real-time Microphone RMS dB Meter
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (hasMicPerm) "MIC INPUT LEVEL" else "MIC PERMISSION REQUIRED",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (!hasMicPerm) {
                                Text(
                                    text = "Grant",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SignalCyan,
                                    modifier = Modifier
                                        .clickable { micPermLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                )
                            }
                        }
                        MicLevelBar(
                            level = runtime.micLevel,
                            db = runtime.micDb,
                            isMuted = runtime.isMicMuted || !hasMicPerm,
                        )
                    }
                }

                // Turnip Studio Control Deck
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    LiveControlPill(
                        icon = if (runtime.isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        label = if (runtime.isMicMuted) "Muted" else "Mic",
                        active = !runtime.isMicMuted,
                        activeColor = NeonMint,
                        onClick = {
                            if (!hasMicPerm) {
                                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else {
                                viewModel.toggleLiveMic(hasMicPerm)
                            }
                        },
                        testTag = "live_mic_toggle",
                    )
                    LiveControlPill(
                        icon = if (runtime.isFacecamOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        label = "Cam",
                        active = runtime.isFacecamOn,
                        activeColor = SignalCyan,
                        onClick = {
                            if (!hasCameraPerm) {
                                cameraPermLauncher.launch(Manifest.permission.CAMERA)
                            } else {
                                viewModel.toggleLiveFacecam()
                            }
                        },
                        testTag = "live_cam_toggle",
                    )
                    LiveControlPill(
                        icon = Icons.Rounded.Cameraswitch,
                        label = "Flip",
                        active = runtime.isFacecamOn,
                        activeColor = SignalCyan,
                        onClick = {
                            if (runtime.isFacecamOn) viewModel.flipLiveCamera()
                        },
                        testTag = "live_flip_camera",
                    )
                    LiveControlPill(
                        icon = Icons.Rounded.Shield,
                        label = "Shield",
                        active = runtime.isShieldActive,
                        activeColor = TourneyAmber,
                        onClick = viewModel::toggleLiveShield,
                        testTag = "live_shield_toggle",
                    )
                    LiveControlPill(
                        icon = Icons.Rounded.Layers,
                        label = "Overlay",
                        active = runtime.isOverlayVisible,
                        activeColor = SignalCyan,
                        onClick = viewModel::toggleLiveOverlay,
                        testTag = "live_overlay_toggle",
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Timestamped Live Stream Notes / Markers Log
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Live Stream Markers & Notes",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${notes.size} saved",
                            style = MaterialTheme.typography.labelSmall,
                            color = SignalCyan,
                        )
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (notes.isEmpty()) {
                            item {
                                Text(
                                    text = "Log clutch moments, lobby codes, or highlight timestamps while live. Saved with this broadcast.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                )
                            }
                        } else {
                            items(notes, key = { it.id }) { note ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainer)
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SignalCyan.copy(alpha = 0.16f),
                                    ) {
                                        Text(
                                            text = formatDuration(note.elapsedSeconds),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SignalCyan,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = note.author,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonMint,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = note.body,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            placeholder = { Text("Add timestamped marker...") },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("live_note_input"),
                        )
                        Surface(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (noteInput.isNotBlank()) {
                                        viewModel.addLiveNote(noteInput)
                                        noteInput = ""
                                    }
                                }
                                .testTag("live_note_send_button"),
                            shape = RoundedCornerShape(14.dp),
                            color = SignalCyan,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = stringResource(R.string.cd_send_message),
                                    tint = ObsidianVoid,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEndConfirm) {
        AlertDialog(
            onDismissRequest = { showEndConfirm = false },
            title = { Text("End Broadcast?") },
            text = {
                Text("This will stop screen capture, save your session summary (${formatDuration(runtime.elapsedSeconds)}), and store all markers locally.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEndConfirm = false
                        try {
                            ScreenCaptureService.stop(context)
                        } catch (_: Exception) {
                            // Service might not be running
                        }
                        viewModel.endLiveSession()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LiveCrimson),
                ) {
                    Text(stringResource(R.string.action_end_stream))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showEndConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    if (summarySession != null) {
        AlertDialog(
            onDismissRequest = {
                viewModel.dismissSessionSummary()
                onExitAfterSummary()
            },
            title = { Text("Stream Saved") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = summarySession.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text("Game: ${summarySession.gameName}")
                    Text("Duration: ${formatDuration(summarySession.durationSeconds)}")
                    Text("Preset: ${summarySession.resolution} • ${summarySession.fps} FPS • ${summarySession.bitrateKbps} kbps")
                    Text("Markers logged: ${summarySession.noteCount}")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissSessionSummary()
                        onExitAfterSummary()
                    },
                ) {
                    Text("Done")
                }
            },
        )
    }
}

@Composable
private fun LiveControlPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.testTag(testTag),
    ) {
        Surface(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick),
            shape = CircleShape,
            color = if (active) activeColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, if (active) activeColor else MaterialTheme.colorScheme.outline),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
