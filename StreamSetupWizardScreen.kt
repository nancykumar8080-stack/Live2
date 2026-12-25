package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.OverlayPresetEntity
import com.example.data.model.GameCatalog
import com.example.data.model.StreamDraft
import com.example.data.model.StreamLanguage
import com.example.data.model.StreamMood
import com.example.data.model.StreamPlatform
import com.example.data.model.StreamResolution
import com.example.data.model.isValidRtmpUrl
import com.example.ui.components.CameraFacecamPreview
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StreamOverlayPreviewCanvas
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.TelemetryChip
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NeonMint
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.TourneyAmber
import com.example.ui.viewmodel.PulseCastViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StreamSetupWizardScreen(
    draft: StreamDraft,
    overlays: List<OverlayPresetEntity>,
    viewModel: PulseCastViewModel,
    onClose: () -> Unit,
    onLaunchLiveStudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    val stepTitles = listOf("Stream Info", "Title & Thumb", "Settings", "Preview")

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var hasMicPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPerm = granted
        if (granted && !draft.enableFacecam) {
            viewModel.toggleDraftFacecam()
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasMicPerm = granted
        if (granted && !draft.enableMic) {
            viewModel.toggleDraftMic()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        uri?.let { viewModel.updateThumbnailUri(it.toString()) }
    }

    BackHandler {
        if (step > 0) step-- else onClose()
    }

    val selectedGame = GameCatalog.findById(draft.gameId)
    val activeOverlay = overlays.firstOrNull { it.id == draft.overlayPresetId } ?: overlays.firstOrNull()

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
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = { if (step > 0) step-- else onClose() },
                    modifier = Modifier.testTag("wizard_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stepTitles[step],
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "STEP ${step + 1} OF 4",
                        style = MaterialTheme.typography.labelSmall,
                        color = SignalCyan,
                    )
                }
                Spacer(Modifier.size(48.dp))
            }

            // Step Progress Indicator Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                stepTitles.forEachIndexed { index, _ ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when {
                                    index < step -> NeonMint
                                    index == step -> SignalCyan
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                            )
                            .clickable { step = index },
                    )
                }
            }

            // Step Body
            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f),
                label = "wizard_step_content",
            ) { currentStep ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    when (currentStep) {
                        0 -> {
                            item {
                                Text(
                                    text = "Which game are you streaming?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                            item {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    GameCatalog.items.forEach { game ->
                                        val isSelected = draft.gameId == game.id
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth(0.47f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { viewModel.selectGame(game.id) }
                                                .testTag("wizard_game_${game.id}"),
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isSelected) SignalCyan.copy(alpha = 0.14f)
                                            else MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) SignalCyan else MaterialTheme.colorScheme.outline,
                                            ),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                StudioAsyncImage(
                                                    fallbackRes = game.thumbnailRes,
                                                    contentDescription = game.name,
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(RoundedCornerShape(10.dp)),
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = game.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        maxLines = 1,
                                                    )
                                                    Text(
                                                        text = game.category,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isSelected) SignalCyan
                                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "How are you feeling?",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        StreamMood.entries.forEach { mood ->
                                            val selected = draft.mood == mood
                                            FilterChip(
                                                selected = selected,
                                                onClick = { viewModel.selectMood(mood) },
                                                label = { Text(mood.label) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = LiveCrimson.copy(alpha = 0.22f),
                                                    selectedLabelColor = LiveCrimson,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Stream language",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        StreamLanguage.entries.forEach { lang ->
                                            val selected = draft.language == lang
                                            FilterChip(
                                                selected = selected,
                                                onClick = { viewModel.selectLanguage(lang) },
                                                label = { Text(lang.label) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = SignalCyan.copy(alpha = 0.2f),
                                                    selectedLabelColor = SignalCyan,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            item {
                                OutlinedTextField(
                                    value = draft.title,
                                    onValueChange = viewModel::updateTitle,
                                    label = { Text("Stream Title") },
                                    singleLine = true,
                                    supportingText = { Text("${draft.title.length}/90") },
                                    colors = studioTextFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wizard_title_input"),
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = draft.description,
                                    onValueChange = viewModel::updateDescription,
                                    label = { Text("Description") },
                                    minLines = 3,
                                    maxLines = 4,
                                    colors = studioTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = draft.hashtags,
                                    onValueChange = viewModel::updateHashtags,
                                    label = { Text("Hashtags") },
                                    singleLine = true,
                                    colors = studioTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "Stream Thumbnail",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(
                                                        ActivityResultContracts.PickVisualMedia.ImageOnly,
                                                    ),
                                                )
                                            },
                                    ) {
                                        StudioAsyncImage(
                                            fallbackRes = selectedGame.thumbnailRes,
                                            modelUri = draft.thumbnailUri,
                                            contentDescription = stringResource(R.string.cd_game_thumbnail),
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(12.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            color = ObsidianVoid.copy(alpha = 0.85f),
                                            border = BorderStroke(1.dp, SignalCyan),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PhotoLibrary,
                                                    contentDescription = null,
                                                    tint = SignalCyan,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Text(
                                                    text = stringResource(R.string.action_pick_photo),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = SignalCyan,
                                                )
                                            }
                                        }
                                    }
                                    if (draft.thumbnailUri != null) {
                                        Button(
                                            onClick = { viewModel.updateThumbnailUri(null) },
                                            colors = ButtonDefaults.textButtonColors(
                                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            ),
                                        ) {
                                            Text("Use default game artwork")
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Video Quality",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StreamResolution.entries.forEach { res ->
                                            FilterChip(
                                                selected = draft.resolution == res,
                                                onClick = { viewModel.selectResolution(res) },
                                                label = { Text(res.label) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = SignalCyan.copy(alpha = 0.2f),
                                                    selectedLabelColor = SignalCyan,
                                                ),
                                            )
                                        }
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        listOf(30, 60).forEach { fps ->
                                            FilterChip(
                                                selected = draft.fps == fps,
                                                onClick = { viewModel.selectFps(fps) },
                                                label = { Text("$fps FPS") },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = NeonMint.copy(alpha = 0.2f),
                                                    selectedLabelColor = NeonMint,
                                                ),
                                            )
                                        }
                                        FilterChip(
                                            selected = draft.isLandscape,
                                            onClick = { viewModel.setOrientation(!draft.isLandscape) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.ScreenRotation,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            },
                                            label = { Text(if (draft.isLandscape) "Landscape" else "Portrait") },
                                        )
                                    }
                                }
                            }

                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = "Target Bitrate",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                            Text(
                                                text = "${draft.bitrateKbps} kbps",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SignalCyan,
                                            )
                                        }
                                        Slider(
                                            value = draft.bitrateKbps.toFloat(),
                                            onValueChange = { viewModel.updateBitrate(it.toInt()) },
                                            valueRange = 1500f..8000f,
                                            steps = 12,
                                            colors = SliderDefaults.colors(
                                                thumbColor = SignalCyan,
                                                activeTrackColor = SignalCyan,
                                            ),
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Adaptive Bitrate (ABR)",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Switch(
                                                checked = draft.adaptiveBitrate,
                                                onCheckedChange = viewModel::setAdaptiveBitrate,
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Stream Destinations",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        StreamPlatform.entries.forEach { plat ->
                                            val selected = draft.selectedPlatforms.contains(plat.id)
                                            FilterChip(
                                                selected = selected,
                                                onClick = { viewModel.togglePlatform(plat.id) },
                                                leadingIcon = if (selected) {
                                                    {
                                                        Icon(
                                                            imageVector = Icons.Rounded.CheckCircle,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp),
                                                        )
                                                    }
                                                } else null,
                                                label = { Text(plat.label) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = LiveCrimson.copy(alpha = 0.2f),
                                                    selectedLabelColor = LiveCrimson,
                                                    selectedLeadingIconColor = LiveCrimson,
                                                ),
                                            )
                                        }
                                    }
                                    if (draft.selectedPlatforms.contains(StreamPlatform.CUSTOM_RTMP.id)) {
                                        val isValidUrl = draft.customRtmpUrl.isBlank() || isValidRtmpUrl(draft.customRtmpUrl)
                                        OutlinedTextField(
                                            value = draft.customRtmpUrl,
                                            onValueChange = { viewModel.updateCustomRtmp(it, draft.customStreamKey) },
                                            label = { Text("RTMP Server URL") },
                                            placeholder = { Text("rtmp://a.rtmp.youtube.com/live2") },
                                            isError = !isValidUrl,
                                            supportingText = if (!isValidUrl) {
                                                { Text("Must start with rtmp:// or rtmps://") }
                                            } else null,
                                            singleLine = true,
                                            colors = studioTextFieldColors(),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        OutlinedTextField(
                                            value = draft.customStreamKey,
                                            onValueChange = { viewModel.updateCustomRtmp(draft.customRtmpUrl, it) },
                                            label = { Text("Stream Key") },
                                            visualTransformation = PasswordVisualTransformation(),
                                            singleLine = true,
                                            colors = studioTextFieldColors(),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }

                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Active Overlay Preset",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        overlays.forEach { preset ->
                                            val selected = activeOverlay?.id == preset.id
                                            FilterChip(
                                                selected = selected,
                                                onClick = { viewModel.selectDraftOverlay(preset.id) },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Layers,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(15.dp),
                                                    )
                                                },
                                                label = { Text(preset.name) },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            item {
                                StreamOverlayPreviewCanvas(
                                    gameThumbnailRes = selectedGame.thumbnailRes,
                                    thumbnailUri = draft.thumbnailUri,
                                    overlay = activeOverlay,
                                    streamTitle = draft.title,
                                    showOverlay = draft.enableOverlay,
                                    showLiveIndicator = true,
                                    liveTimerText = "PREVIEW",
                                    showFacecamSlot = draft.enableFacecam,
                                    facecamContent = if (draft.enableFacecam && hasCameraPerm) {
                                        { CameraFacecamPreview(isFrontCamera = true) }
                                    } else null,
                                )
                            }
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    TelemetryChip(
                                        label = "${draft.resolution.label} • ${draft.fps} FPS",
                                        accent = SignalCyan,
                                    )
                                    TelemetryChip(
                                        label = "${draft.bitrateKbps} kbps",
                                        accent = TourneyAmber,
                                    )
                                    TelemetryChip(
                                        label = draft.language.label,
                                        accent = NeonMint,
                                    )
                                }
                            }
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    ToggleTile(
                                        title = "Mic",
                                        subtitle = if (draft.enableMic) {
                                            if (hasMicPerm) "Ready" else "Allow"
                                        } else "Muted",
                                        icon = if (draft.enableMic) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                                        active = draft.enableMic,
                                        onClick = {
                                            if (!draft.enableMic && !hasMicPerm) {
                                                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            } else {
                                                viewModel.toggleDraftMic()
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                    ToggleTile(
                                        title = "Facecam",
                                        subtitle = if (draft.enableFacecam) {
                                            if (hasCameraPerm) "Live" else "Allow"
                                        } else "Off",
                                        icon = if (draft.enableFacecam) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                                        active = draft.enableFacecam,
                                        onClick = {
                                            if (!draft.enableFacecam && !hasCameraPerm) {
                                                cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                            } else {
                                                viewModel.toggleDraftFacecam()
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                    ToggleTile(
                                        title = "Overlay",
                                        subtitle = if (draft.enableOverlay) "On" else "Hidden",
                                        icon = Icons.Rounded.Layers,
                                        active = draft.enableOverlay,
                                        onClick = viewModel::toggleDraftOverlay,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Broadcast Studio Note",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SignalCyan,
                                        )
                                        Text(
                                            text = "Tapping Go Live requests Android screen capture permission, runs a typed Foreground Service notification, activates real mic metering & facecam preview, and records your live session log locally.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (step < 3) {
                        GradientActionButton(
                            text = stringResource(R.string.action_next_step),
                            icon = Icons.Rounded.Bolt,
                            onClick = { step++ },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_next_button"),
                        )
                    } else {
                        GradientActionButton(
                            text = stringResource(R.string.action_go_live),
                            icon = Icons.Rounded.Bolt,
                            onClick = onLaunchLiveStudio,
                            gradientColors = listOf(LiveCrimson, Color(0xFFFF6B35)),
                            contentColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_go_live_button"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (active) SignalCyan.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, if (active) SignalCyan else MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) SignalCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) SignalCyan else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun studioTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SignalCyan,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedLabelColor = SignalCyan,
    cursorColor = SignalCyan,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
)
