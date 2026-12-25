package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RtmpDestinationEntity
import com.example.data.local.StreamSessionEntity
import com.example.data.model.CreatorPreferences
import com.example.data.model.GameCatalog
import com.example.data.model.StreamLanguage
import com.example.data.model.StreamPlatform
import com.example.data.model.StreamResolution
import com.example.data.model.formatDuration
import com.example.data.model.isValidRtmpUrl
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.TelemetryChip
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NeonMint
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.TourneyAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    preferences: CreatorPreferences,
    sessions: List<StreamSessionEntity>,
    rtmpDestinations: List<RtmpDestinationEntity>,
    onUpdateProfile: (String, String, String?) -> Unit,
    onUpdateEncoderDefaults: (String, Int, String, Boolean) -> Unit,
    onSaveRtmp: (RtmpDestinationEntity) -> Unit,
    onDeleteRtmp: (RtmpDestinationEntity) -> Unit,
    onDeleteSession: (StreamSessionEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditProfile by remember { mutableStateOf(false) }
    var showRtmpDialog by remember { mutableStateOf(false) }
    var editingRtmp by remember { mutableStateOf<RtmpDestinationEntity?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        uri?.let {
            onUpdateProfile(preferences.creatorName, preferences.creatorHandle, it.toString())
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Creator Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, SignalCyan.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(SignalCyan.copy(alpha = 0.16f))
                                .clickable {
                                    avatarPicker.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly,
                                        ),
                                    )
                                }
                                .testTag("profile_avatar_picker"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (preferences.avatarUri != null) {
                                StudioAsyncImage(
                                    fallbackRes = R.drawable.img_studio_hero_1798198216479,
                                    modelUri = preferences.avatarUri,
                                    contentDescription = stringResource(R.string.cd_avatar),
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Text(
                                    text = preferences.creatorName.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = SignalCyan,
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = preferences.creatorName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = preferences.creatorHandle,
                                style = MaterialTheme.typography.bodySmall,
                                color = SignalCyan,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 4.dp),
                            ) {
                                TelemetryChip(label = "${sessions.size} streams", accent = NeonMint)
                                TelemetryChip(
                                    label = "${sessions.sumOf { it.durationSeconds } / 60} min",
                                    accent = TourneyAmber,
                                )
                            }
                        }
                        IconButton(
                            onClick = { showEditProfile = true },
                            modifier = Modifier.testTag("profile_edit_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit profile",
                                tint = SignalCyan,
                            )
                        }
                    }
                }
            }

            // Default Encoder Settings
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(title = "Default Encoder Settings")
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Resolution",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StreamResolution.entries.forEach { res ->
                                    FilterChip(
                                        selected = preferences.defaultResolution == res.name,
                                        onClick = {
                                            onUpdateEncoderDefaults(
                                                res.name,
                                                preferences.defaultFps,
                                                preferences.defaultLanguage,
                                                preferences.adaptiveBitrate,
                                            )
                                        },
                                        label = { Text(res.label) },
                                    )
                                }
                            }
                            Text(
                                text = "Frame Rate",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(30, 60).forEach { fps ->
                                    FilterChip(
                                        selected = preferences.defaultFps == fps,
                                        onClick = {
                                            onUpdateEncoderDefaults(
                                                preferences.defaultResolution,
                                                fps,
                                                preferences.defaultLanguage,
                                                preferences.adaptiveBitrate,
                                            )
                                        },
                                        label = { Text("$fps FPS") },
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Adaptive Bitrate",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Switch(
                                    checked = preferences.adaptiveBitrate,
                                    onCheckedChange = {
                                        onUpdateEncoderDefaults(
                                            preferences.defaultResolution,
                                            preferences.defaultFps,
                                            preferences.defaultLanguage,
                                            it,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // RTMP Destinations
            item {
                StudioSectionHeader(
                    title = "RTMP Destinations",
                    actionText = "+ Add",
                    onActionClick = {
                        editingRtmp = null
                        showRtmpDialog = true
                    },
                )
            }
            items(rtmpDestinations, key = { it.id }) { dest ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (dest.isEnabled) NeonMint.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Router,
                            contentDescription = null,
                            tint = if (dest.isEnabled) NeonMint else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    editingRtmp = dest
                                    showRtmpDialog = true
                                },
                        ) {
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = dest.serverUrl,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Switch(
                            checked = dest.isEnabled,
                            onCheckedChange = { onSaveRtmp(dest.copy(isEnabled = it)) },
                        )
                        IconButton(onClick = { onDeleteRtmp(dest) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = LiveCrimson,
                            )
                        }
                    }
                }
            }

            // Stream History
            item {
                StudioSectionHeader(title = "Saved Stream History")
            }
            if (sessions.isEmpty()) {
                item {
                    Text(
                        text = "Your finished broadcasts and logged markers will appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(sessions, key = { it.id }) { session ->
                    val game = GameCatalog.findById(session.gameId)
                    val dateText = SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(session.startedAtMillis))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StudioAsyncImage(
                                fallbackRes = game.thumbnailRes,
                                modelUri = session.thumbnailUri,
                                contentDescription = session.title,
                                modifier = Modifier
                                    .size(width = 68.dp, height = 46.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "$dateText • ${formatDuration(session.durationSeconds)} • ${session.noteCount} notes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonMint,
                                )
                            }
                            IconButton(onClick = { onDeleteSession(session) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditProfile) {
        var name by remember { mutableStateOf(preferences.creatorName) }
        var handle by remember { mutableStateOf(preferences.creatorHandle) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Edit Creator Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                    )
                    OutlinedTextField(
                        value = handle,
                        onValueChange = { handle = it },
                        label = { Text("Creator Handle") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(name, handle, preferences.avatarUri)
                        showEditProfile = false
                    },
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(" Save")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showEditProfile = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    if (showRtmpDialog) {
        val existing = editingRtmp
        var label by remember { mutableStateOf(existing?.label ?: "Custom RTMP") }
        var url by remember { mutableStateOf(existing?.serverUrl ?: StreamPlatform.YOUTUBE.defaultServer) }
        var key by remember { mutableStateOf(existing?.streamKey ?: "") }
        val urlValid = isValidRtmpUrl(url)

        AlertDialog(
            onDismissRequest = { showRtmpDialog = false },
            title = { Text(if (existing == null) "Add RTMP Endpoint" else "Edit RTMP Endpoint") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text("Label") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                    )
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("RTMP URL") },
                        isError = url.isNotBlank() && !urlValid,
                        supportingText = if (url.isNotBlank() && !urlValid) {
                            { Text("Must start with rtmp:// or rtmps://") }
                        } else null,
                        singleLine = true,
                        colors = studioTextFieldColors(),
                    )
                    OutlinedTextField(
                        value = key,
                        onValueChange = { key = it },
                        label = { Text("Stream Key (stored locally)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = studioTextFieldColors(),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = label.isNotBlank() && urlValid,
                    onClick = {
                        onSaveRtmp(
                            RtmpDestinationEntity(
                                id = existing?.id ?: 0L,
                                label = label.trim(),
                                platformId = existing?.platformId ?: StreamPlatform.CUSTOM_RTMP.id,
                                serverUrl = url.trim(),
                                streamKey = key.trim(),
                                isEnabled = existing?.isEnabled ?: true,
                            ),
                        )
                        showRtmpDialog = false
                    },
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(" Save")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showRtmpDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}
