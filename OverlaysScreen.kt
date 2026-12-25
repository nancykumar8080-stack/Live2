package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.OverlayPresetEntity
import com.example.data.model.FacecamShape
import com.example.data.model.GameCatalog
import com.example.data.model.OverlayStyle
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StreamOverlayPreviewCanvas
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OverlayAccentSwatches
import com.example.ui.theme.SignalCyan
import com.example.ui.theme.parseAccentColor
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OverlaysScreen(
    presets: List<OverlayPresetEntity>,
    activeOverlayId: Long,
    onSavePreset: (OverlayPresetEntity) -> Unit,
    onDeletePreset: (OverlayPresetEntity) -> Unit,
    onSelectActive: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedPresetId by remember { mutableStateOf(activeOverlayId) }
    var name by remember { mutableStateOf("Neon Pulse") }
    var styleId by remember { mutableStateOf(OverlayStyle.NEON_PULSE.id) }
    var accentHex by remember { mutableStateOf("#00E5FF") }
    var youtubeHandle by remember { mutableStateOf("@PulseCastGaming") }
    var instagramHandle by remember { mutableStateOf("@pulsecast.live") }
    var upiHandle by remember { mutableStateOf("pulsecast@upi") }
    var tickerText by remember { mutableStateOf("Welcome to the squad!") }
    var facecamShapeId by remember { mutableStateOf(FacecamShape.ROUNDED.id) }
    var showSocialBar by remember { mutableStateOf(true) }
    var showUpiBadge by remember { mutableStateOf(true) }
    var showLivePill by remember { mutableStateOf(true) }
    var showTicker by remember { mutableStateOf(true) }

    fun loadIntoEditor(p: OverlayPresetEntity) {
        selectedPresetId = p.id
        name = p.name
        styleId = p.styleId
        accentHex = p.accentHex
        youtubeHandle = p.youtubeHandle
        instagramHandle = p.instagramHandle
        upiHandle = p.upiHandle
        tickerText = p.tickerText
        facecamShapeId = p.facecamShapeId
        showSocialBar = p.showSocialBar
        showUpiBadge = p.showUpiBadge
        showLivePill = p.showLivePill
        showTicker = p.showTicker
    }

    LaunchedEffect(presets) {
        if (presets.isNotEmpty() && presets.none { it.id == selectedPresetId }) {
            loadIntoEditor(presets.first())
        } else if (presets.isNotEmpty()) {
            presets.firstOrNull { it.id == selectedPresetId }?.let { loadIntoEditor(it) }
        }
    }

    val livePreviewEntity = OverlayPresetEntity(
        id = selectedPresetId,
        name = name.ifBlank { "Custom Overlay" },
        styleId = styleId,
        accentHex = accentHex,
        youtubeHandle = youtubeHandle,
        instagramHandle = instagramHandle,
        upiHandle = upiHandle,
        tickerText = tickerText,
        facecamShapeId = facecamShapeId,
        showSocialBar = showSocialBar,
        showUpiBadge = showUpiBadge,
        showLivePill = showLivePill,
        showTicker = showTicker,
    )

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Overlay Studio",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Customize your live broadcast frame & social bar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                selectedPresetId = 0L
                                name = "New Overlay ${presets.size + 1}"
                            }
                            .testTag("overlay_new_preset_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = SignalCyan.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, SignalCyan),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "New overlay preset",
                                tint = SignalCyan,
                            )
                        }
                    }
                }
            }

            // Live 16:9 Interactive Preview
            item {
                StreamOverlayPreviewCanvas(
                    gameThumbnailRes = GameCatalog.items.first().thumbnailRes,
                    overlay = livePreviewEntity,
                    streamTitle = "Live Rank Push",
                    showOverlay = true,
                    showLiveIndicator = true,
                    showFacecamSlot = true,
                )
            }

            // Saved Presets Strip
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presets, key = { it.id }) { preset ->
                        val isSelected = selectedPresetId == preset.id
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                loadIntoEditor(preset)
                                onSelectActive(preset.id)
                            },
                            leadingIcon = if (preset.id == activeOverlayId) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Active",
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            } else null,
                            label = { Text(preset.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = parseAccentColor(preset.accentHex).copy(alpha = 0.22f),
                                selectedLabelColor = parseAccentColor(preset.accentHex),
                            ),
                        )
                    }
                }
            }

            // Frame Style & Accent Color
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Frame Style",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OverlayStyle.entries.forEach { st ->
                                FilterChip(
                                    selected = styleId == st.id,
                                    onClick = { styleId = st.id },
                                    label = { Text(st.label) },
                                )
                            }
                        }

                        Text(
                            text = "Accent Color",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OverlayAccentSwatches.forEach { hex ->
                                val swatchColor = parseAccentColor(hex)
                                val selected = accentHex.equals(hex, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { accentHex = hex }
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) Color.White else Color.Transparent,
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected color",
                                            tint = ObsidianVoid,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Facecam Frame Shape",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FacecamShape.entries.forEach { shape ->
                                FilterChip(
                                    selected = facecamShapeId == shape.id,
                                    onClick = { facecamShapeId = shape.id },
                                    label = { Text(shape.label) },
                                )
                            }
                        }
                    }
                }
            }

            // Text Fields & Elements
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Preset Name") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("overlay_name_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = youtubeHandle,
                            onValueChange = { youtubeHandle = it },
                            label = { Text("YouTube") },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = instagramHandle,
                            onValueChange = { instagramHandle = it },
                            label = { Text("Instagram") },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(
                        value = upiHandle,
                        onValueChange = { upiHandle = it },
                        label = { Text("Support / UPI Handle") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = tickerText,
                        onValueChange = { tickerText = it },
                        label = { Text("Ticker Banner Text") },
                        singleLine = true,
                        colors = studioTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Visibility Toggles
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        OverlayToggleRow("Social Handles Bar", showSocialBar) { showSocialBar = it }
                        OverlayToggleRow("Support / UPI Badge", showUpiBadge) { showUpiBadge = it }
                        OverlayToggleRow("LIVE Status Pill", showLivePill) { showLivePill = it }
                        OverlayToggleRow("Scrolling Ticker Text", showTicker) { showTicker = it }
                    }
                }
            }

            // Save / Delete Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GradientActionButton(
                        text = if (selectedPresetId == 0L) "Save New Preset" else "Apply & Save",
                        icon = Icons.Rounded.Save,
                        onClick = {
                            onSavePreset(livePreviewEntity)
                            scope.launch {
                                snackbarHostState.showSnackbar("Overlay saved & set active")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("overlay_save_button"),
                    )
                    if (selectedPresetId != 0L && presets.size > 1) {
                        Surface(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    presets.firstOrNull { it.id == selectedPresetId }?.let(onDeletePreset)
                                }
                                .testTag("overlay_delete_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = LiveCrimson.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, LiveCrimson),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = LiveCrimson,
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun OverlayToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
