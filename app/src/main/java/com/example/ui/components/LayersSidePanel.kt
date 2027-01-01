package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FollowCameraMode
import com.example.model.LayerGroup
import com.example.model.ObjectType
import com.example.model.SceneObject
import com.example.model.StudioUiState
import com.example.model.ThreeDShadowConfig
import com.example.model.ThreeDShadowPreset
import com.example.model.Transform3D
import com.example.model.Vec3
import com.example.ui.theme.BgHeader
import com.example.ui.theme.BgMain
import com.example.ui.theme.BtnBorder
import com.example.ui.theme.BtnFillEnd
import com.example.ui.theme.BtnFillStart
import com.example.ui.theme.DividerColor
import com.example.ui.theme.IconActive
import com.example.ui.theme.IconDefault
import com.example.ui.theme.StudioDanger
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextTitle
import com.example.ui.theme.ToolActiveBg
import com.example.ui.theme.TzAccentBlue
import com.example.ui.theme.TzAccentPrimary
import com.example.ui.theme.TzActivePillStroke

private enum class LayerFilterTab(val label: String) {
    ALL("All"),
    DIM_3D("3D"),
    DIM_2D("2D")
}

private enum class InspectorTab(val label: String) {
    POS("Pos"),
    ROT("Rot"),
    SCALE("Scale"),
    SHADOW_3D("3D Shadow")
}

private data class RenameTarget(
    val id: String,
    val isGroup: Boolean,
    val initialName: String
)

private val LayerSwatchPalette = listOf(
    0xFFE8E9ECL,
    0xFFC4C6CCL,
    0xFF60A5FAL,
    0xFF4ADE80L,
    0xFFE5484DL,
    0xFFA78BFAL,
    0xFF38BDF8L
)

@Composable
fun LayersSidePanel(
    visible: Boolean,
    state: StudioUiState,
    onClose: () -> Unit,
    onToggleMultiSelectMode: () -> Unit,
    onSelectSingle: (String) -> Unit,
    onToggleSelection: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onInvertSelection: () -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onToggleSoloLayer: (String) -> Unit,
    onSetSelectedOpacity: (Float) -> Unit,
    onSetSelectedColor: (Long) -> Unit,
    onSetSelectedCastShadow: (Boolean) -> Unit,
    onSetSelectedFollowMode: (FollowCameraMode) -> Unit,
    onRenameObject: (String, String) -> Unit,
    onMoveLayerUp: (String) -> Unit,
    onMoveLayerDown: (String) -> Unit,
    onCreateGroupFromSelection: () -> Unit,
    onToggleGroupExpanded: (String) -> Unit,
    onToggleGroupVisibility: (String) -> Unit,
    onToggleGroupLock: (String) -> Unit,
    onRenameGroup: (String, String) -> Unit,
    onSelectGroupChildren: (String) -> Unit,
    onAssignToGroup: (String, String?) -> Unit,
    onUngroup: (String) -> Unit,
    onDuplicate: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDeleteSelected: () -> Unit,
    onOpenAddAsset: () -> Unit,
    onToggleSceneCameraObject: (Boolean) -> Unit,
    onUpdateTransform: (Transform3D) -> Unit,
    onCommitTransform: () -> Unit = {},
    onResetTransform: () -> Unit,
    onSnapToGround: () -> Unit,
    onSnapToGrid: () -> Unit = {},
    onUpdateThreeDShadow: ((ThreeDShadowConfig) -> ThreeDShadowConfig) -> Unit = {},
    onResetThreeDShadow: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterTab by remember { mutableStateOf(LayerFilterTab.ALL) }
    var renameTarget by remember { mutableStateOf<RenameTarget?>(null) }

    val primarySelected = state.objects.firstOrNull { it.id in state.selectedIds }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClose
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(332.dp)
                    .background(BgHeader)
                    .border(1.dp, BtnBorder)
                    .statusBarsPadding()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("layers_side_panel")
            ) {
                // 1. Photoshop Layers Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LayersStackIcon(color = IconActive, size = 19.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Layers",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextTitle
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BtnFillEnd)
                                .border(1.dp, DividerColor, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${state.objects.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = IconDefault
                            )
                        }
                        if (state.soloLayerId != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ToolActiveBg)
                                    .border(1.dp, IconActive, RoundedCornerShape(6.dp))
                                    .clickable { onToggleSoloLayer(state.soloLayerId) }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "SOLO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    color = IconActive
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(40.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("close_layers_panel")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Layers",
                            tint = IconDefault,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 2. Photoshop Search + Type Filter Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BgMain)
                            .border(1.dp, DividerColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (searchQuery.isEmpty()) {
                                Text("Filter layers...", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(color = TextTitle),
                                cursorBrush = SolidColor(IconActive),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear Filter",
                                tint = TextMuted,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { searchQuery = "" }
                            )
                        }
                    }

                    LayerFilterTab.entries.forEach { tab ->
                        val active = filterTab == tab
                        Box(
                            modifier = Modifier
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) ToolActiveBg else BtnFillEnd)
                                .border(1.dp, if (active) IconDefault else DividerColor, RoundedCornerShape(8.dp))
                                .clickable { filterTab = tab }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (active) IconActive else IconDefault
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 3. Photoshop Opacity Bar + Multi-Select Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BtnFillEnd)
                        .border(1.dp, DividerColor, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    val activeOpacity = primarySelected?.opacity ?: 1f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Opacity",
                            style = MaterialTheme.typography.labelSmall,
                            color = IconDefault
                        )
                        Slider(
                            value = activeOpacity,
                            onValueChange = { onSetSelectedOpacity(it) },
                            enabled = primarySelected != null,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = TzAccentPrimary,
                                activeTrackColor = TzAccentPrimary,
                                inactiveTrackColor = DividerColor,
                                disabledThumbColor = TextMuted,
                                disabledActiveTrackColor = DividerColor
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(24.dp)
                        )
                        Text(
                            text = "${(activeOpacity * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (primarySelected != null) TzAccentBlue else TextMuted
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniChipButton(
                            label = if (state.multiSelectMode) "Multi: ON" else "Multi",
                            active = state.multiSelectMode,
                            onClick = onToggleMultiSelectMode,
                            modifier = Modifier.testTag("toggle_multi_select")
                        )
                        MiniChipButton(label = "All", active = false, onClick = onSelectAll)
                        MiniChipButton(label = "None", active = false, onClick = onClearSelection)
                        MiniChipButton(label = "Invert", active = false, onClick = onInvertSelection)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 4. Photoshop Top-to-Bottom Stack (Groups -> Ungrouped Layers -> System Layers)
                val query = searchQuery.trim().lowercase()
                val matchesFilter: (SceneObject) -> Boolean = { obj ->
                    val typeMatch = when (filterTab) {
                        LayerFilterTab.ALL -> true
                        LayerFilterTab.DIM_2D -> obj.type == ObjectType.IMAGE_2D
                        LayerFilterTab.DIM_3D -> obj.type != ObjectType.IMAGE_2D
                    }
                    val textMatch = query.isEmpty() || obj.name.lowercase().contains(query) || obj.type.label.lowercase().contains(query)
                    typeMatch && textMatch
                }

                val reversedObjects = remember(state.objects) { state.objects.asReversed() }
                val ungroupedObjects = remember(reversedObjects, state.layerGroups, query, filterTab) {
                    val validGroupIds = state.layerGroups.map { it.id }.toSet()
                    reversedObjects.filter { (it.groupId == null || it.groupId !in validGroupIds) && matchesFilter(it) }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Layer Groups (Folders)
                    state.layerGroups.forEach { group ->
                        val children = reversedObjects.filter { it.groupId == group.id && matchesFilter(it) }
                        val allChildrenCount = state.objects.count { it.groupId == group.id }
                        item(key = "grp_${group.id}") {
                            LayerGroupRow(
                                group = group,
                                childCount = allChildrenCount,
                                isSolo = state.soloLayerId == group.id,
                                onToggleExpand = { onToggleGroupExpanded(group.id) },
                                onToggleVisible = { onToggleGroupVisibility(group.id) },
                                onToggleLock = { onToggleGroupLock(group.id) },
                                onToggleSolo = { onToggleSoloLayer(group.id) },
                                onSelectChildren = { onSelectGroupChildren(group.id) },
                                onRename = { renameTarget = RenameTarget(group.id, isGroup = true, initialName = group.name) },
                                onUngroup = { onUngroup(group.id) }
                            )
                        }
                        if (group.expanded) {
                            items(children, key = { "child_${it.id}" }) { obj ->
                                val isSelected = obj.id in state.selectedIds
                                LayerObjectRow(
                                    obj = obj,
                                    state = state,
                                    selected = isSelected,
                                    indented = true,
                                    onSelect = {
                                        if (state.multiSelectMode) onToggleSelection(obj.id)
                                        else onSelectSingle(obj.id)
                                    },
                                    onToggleCheckbox = { onToggleSelection(obj.id) },
                                    onToggleVisible = { onToggleVisibility(obj.id) },
                                    onToggleLock = { onToggleLock(obj.id) },
                                    onToggleSolo = { onToggleSoloLayer(obj.id) },
                                    onMoveUp = { onMoveLayerUp(obj.id) },
                                    onMoveDown = { onMoveLayerDown(obj.id) },
                                    onRename = { renameTarget = RenameTarget(obj.id, isGroup = false, initialName = obj.name) },
                                    onDuplicate = { onDuplicate(obj.id) },
                                    onRemoveFromGroup = { onAssignToGroup(obj.id, null) },
                                    onDelete = { onDelete(obj.id) }
                                )
                            }
                        }
                    }

                    // Ungrouped Objects (top of stack first)
                    items(ungroupedObjects, key = { it.id }) { obj ->
                        val isSelected = obj.id in state.selectedIds
                        LayerObjectRow(
                            obj = obj,
                            state = state,
                            selected = isSelected,
                            indented = false,
                            onSelect = {
                                if (state.multiSelectMode) onToggleSelection(obj.id)
                                else onSelectSingle(obj.id)
                            },
                            onToggleCheckbox = { onToggleSelection(obj.id) },
                            onToggleVisible = { onToggleVisibility(obj.id) },
                            onToggleLock = { onToggleLock(obj.id) },
                            onToggleSolo = { onToggleSoloLayer(obj.id) },
                            onMoveUp = { onMoveLayerUp(obj.id) },
                            onMoveDown = { onMoveLayerDown(obj.id) },
                            onRename = { renameTarget = RenameTarget(obj.id, isGroup = false, initialName = obj.name) },
                            onDuplicate = { onDuplicate(obj.id) },
                            onRemoveFromGroup = null,
                            onDelete = { onDelete(obj.id) }
                        )
                    }

                    // Pinned System Layers (just like Photoshop Background / Rig layers)
                    item(key = "sys_camera") {
                        SystemLayerRow(
                            title = "Scene Camera Rig",
                            subtitle = "Virtual Lens · ${state.sceneCamera.fovDeg.toInt()}° FOV",
                            visible = state.renderSettings.showSceneCameraObject,
                            onToggleVisible = { onToggleSceneCameraObject(!state.renderSettings.showSceneCameraObject) },
                            thumbnail = {
                                CameraLayerThumbnail(visible = state.renderSettings.showSceneCameraObject)
                            }
                        )
                    }
                    item(key = "sys_env") {
                        SystemLayerRow(
                            title = "World Background",
                            subtitle = state.customEnvironmentName ?: state.environmentMode.label,
                            visible = true,
                            onToggleVisible = null,
                            thumbnail = {
                                EnvironmentLayerThumbnail(mode = state.environmentMode)
                            }
                        )
                    }
                }

                // 5. Compact Selected Layer Properties + Multi-Axis Transform Inspector
                if (primarySelected != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TransformInspectorCard(
                        obj = primarySelected,
                        multiCount = state.selectedIds.size,
                        onSetColor = onSetSelectedColor,
                        onSetCastShadow = onSetSelectedCastShadow,
                        onSetFollowMode = onSetSelectedFollowMode,
                        onUpdateTransform = onUpdateTransform,
                        onCommitTransform = onCommitTransform,
                        onResetTransform = onResetTransform,
                        onSnapToGround = onSnapToGround,
                        onSnapToGrid = onSnapToGrid,
                        onUpdateThreeDShadow = onUpdateThreeDShadow,
                        onResetThreeDShadow = onResetThreeDShadow
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 6. Photoshop Bottom Action Bar (+ Layer, New Group, Duplicate, Up, Down, Delete)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BtnFillEnd)
                        .border(1.dp, DividerColor, RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomLayerAction(
                        icon = Icons.Rounded.Add,
                        label = "Add",
                        enabled = true,
                        onClick = onOpenAddAsset
                    )
                    BottomLayerAction(
                        icon = Icons.Outlined.CreateNewFolder,
                        label = "Group",
                        enabled = true,
                        onClick = onCreateGroupFromSelection
                    )
                    BottomLayerAction(
                        icon = Icons.Outlined.ContentCopy,
                        label = "Dup",
                        enabled = primarySelected != null,
                        onClick = { primarySelected?.let { onDuplicate(it.id) } }
                    )
                    BottomLayerAction(
                        icon = Icons.Rounded.ArrowUpward,
                        label = "Up",
                        enabled = primarySelected != null,
                        onClick = { primarySelected?.let { onMoveLayerUp(it.id) } }
                    )
                    BottomLayerAction(
                        icon = Icons.Rounded.ArrowDownward,
                        label = "Down",
                        enabled = primarySelected != null,
                        onClick = { primarySelected?.let { onMoveLayerDown(it.id) } }
                    )
                    BottomLayerAction(
                        icon = Icons.Outlined.DeleteOutline,
                        label = "Del",
                        enabled = state.selectedIds.isNotEmpty(),
                        tint = if (state.selectedIds.isNotEmpty()) StudioDanger else TextMuted,
                        onClick = onDeleteSelected
                    )
                }
            }
        }
    }

    // Inline Rename Dialog
    val activeRename = renameTarget
    if (activeRename != null) {
        var text by remember(activeRename.id) { mutableStateOf(activeRename.initialName) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = BgHeader,
            title = {
                Text(
                    text = if (activeRename.isGroup) "Rename Group" else "Rename Layer",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextTitle
                )
            },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text("Layer Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextTitle,
                        unfocusedTextColor = TextTitle,
                        focusedBorderColor = IconActive,
                        unfocusedBorderColor = BtnBorder,
                        focusedLabelColor = IconActive,
                        unfocusedLabelColor = TextMuted
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (activeRename.isGroup) onRenameGroup(activeRename.id, text)
                        else onRenameObject(activeRename.id, text)
                        renameTarget = null
                    }
                ) {
                    Text("Save", color = IconActive)
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun LayerGroupRow(
    group: LayerGroup,
    childCount: Int,
    isSolo: Boolean,
    onToggleExpand: () -> Unit,
    onToggleVisible: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleSolo: () -> Unit,
    onSelectChildren: () -> Unit,
    onRename: () -> Unit,
    onUngroup: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BtnFillStart.copy(alpha = 0.72f))
            .border(1.dp, DividerColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onToggleExpand)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Photoshop Eye Gutter
        IconButton(onClick = onToggleVisible, modifier = Modifier.size(28.dp)) {
            Icon(
                imageVector = if (group.visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                contentDescription = "Toggle Group Visibility",
                tint = if (group.visible) IconActive else TextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
        Icon(
            imageVector = if (group.expanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
            contentDescription = if (group.expanded) "Collapse Group" else "Expand Group",
            tint = IconDefault,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        LayerGroupThumbnail(childCount = childCount, visible = group.visible)
        Spacer(modifier = Modifier.width(8.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onSelectChildren)
        ) {
            Text(
                text = group.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$childCount layer${if (childCount == 1) "" else "s"} · Tap name to select",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextMuted
            )
        }
        IconButton(onClick = onToggleSolo, modifier = Modifier.size(26.dp)) {
            Icon(
                imageVector = Icons.Outlined.CenterFocusStrong,
                contentDescription = "Solo Group",
                tint = if (isSolo) IconActive else TextMuted,
                modifier = Modifier.size(14.dp)
            )
        }
        IconButton(onClick = onToggleLock, modifier = Modifier.size(26.dp)) {
            Icon(
                imageVector = if (group.locked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                contentDescription = "Lock Group",
                tint = if (group.locked) IconActive else TextMuted,
                modifier = Modifier.size(14.dp)
            )
        }
        IconButton(onClick = onRename, modifier = Modifier.size(26.dp)) {
            Icon(
                imageVector = Icons.Outlined.DriveFileRenameOutline,
                contentDescription = "Rename Group",
                tint = IconDefault,
                modifier = Modifier.size(14.dp)
            )
        }
        IconButton(onClick = onUngroup, modifier = Modifier.size(26.dp)) {
            Icon(
                imageVector = Icons.Outlined.FolderOff,
                contentDescription = "Ungroup",
                tint = IconDefault,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun LayerObjectRow(
    obj: SceneObject,
    state: StudioUiState,
    selected: Boolean,
    indented: Boolean,
    onSelect: () -> Unit,
    onToggleCheckbox: () -> Unit,
    onToggleVisible: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleSolo: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onRemoveFromGroup: (() -> Unit)?,
    onDelete: () -> Unit
) {
    val effectivelyVisible = state.isEffectivelyVisible(obj)
    val effectivelyLocked = state.isEffectivelyLocked(obj)
    val isSolo = state.soloLayerId == obj.id

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (indented) 14.dp else 0.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) ToolActiveBg else BtnFillEnd)
            .border(1.dp, if (selected) IconDefault else DividerColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onSelect)
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Photoshop Left-Gutter Eye Toggle
            IconButton(onClick = onToggleVisible, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = if (obj.visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    contentDescription = "Toggle Visibility",
                    tint = if (obj.visible) IconActive else TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Live Mini Preview Thumbnail
            LayerObjectThumbnail(
                obj = obj,
                selected = selected,
                effectivelyVisible = effectivelyVisible,
                size = 44.dp
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = obj.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (selected) TextTitle else IconDefault,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(obj.type.label)
                        append(" · ${(obj.opacity * 100).toInt()}%")
                        if (obj.followCameraMode != FollowCameraMode.OFF) append(" · Follow:${obj.followCameraMode.shortLabel}")
                        if (isSolo) append(" · SOLO")
                        if (effectivelyLocked) append(" · Locked")
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onToggleLock, modifier = Modifier.size(26.dp)) {
                Icon(
                    imageVector = if (obj.locked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                    contentDescription = "Toggle Lock",
                    tint = if (obj.locked) IconActive else TextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
            Icon(
                imageVector = if (selected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                contentDescription = "Select ${obj.name}",
                tint = if (selected) IconActive else TextMuted,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(onClick = onToggleCheckbox)
                    .padding(2.dp)
            )
        }

        // Photoshop Layer Quick Utility Bar when row is selected
        if (selected) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(7.dp))
                    .background(BgHeader.copy(alpha = 0.7f))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallRowToolIcon(Icons.Outlined.CenterFocusStrong, "Solo", active = isSolo, onClick = onToggleSolo)
                SmallRowToolIcon(Icons.Outlined.DriveFileRenameOutline, "Rename", active = false, onClick = onRename)
                SmallRowToolIcon(Icons.Rounded.ArrowUpward, "Move Up", active = false, onClick = onMoveUp)
                SmallRowToolIcon(Icons.Rounded.ArrowDownward, "Move Down", active = false, onClick = onMoveDown)
                SmallRowToolIcon(Icons.Outlined.ContentCopy, "Duplicate", active = false, onClick = onDuplicate)
                if (onRemoveFromGroup != null) {
                    SmallRowToolIcon(Icons.Outlined.FolderOff, "Remove from Group", active = false, onClick = onRemoveFromGroup)
                }
                SmallRowToolIcon(
                    Icons.Outlined.DeleteOutline,
                    "Delete",
                    active = false,
                    tint = StudioDanger.copy(alpha = 0.9f),
                    onClick = onDelete
                )
            }
        }
    }
}

@Composable
private fun SystemLayerRow(
    title: String,
    subtitle: String,
    visible: Boolean,
    onToggleVisible: (() -> Unit)?,
    thumbnail: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BtnFillEnd.copy(alpha = 0.7f))
            .border(1.dp, DividerColor, RoundedCornerShape(10.dp))
            .let { if (onToggleVisible != null) it.clickable(onClick = onToggleVisible) else it }
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onToggleVisible != null) {
            IconButton(onClick = onToggleVisible, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = if (visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    contentDescription = "Toggle $title Visibility",
                    tint = if (visible) IconActive else TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = "Background Locked",
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        thumbnail()
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = TextTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextMuted
            )
        }
    }
}

@Composable
private fun TransformInspectorCard(
    obj: SceneObject,
    multiCount: Int,
    onSetColor: (Long) -> Unit,
    onSetCastShadow: (Boolean) -> Unit,
    onSetFollowMode: (FollowCameraMode) -> Unit,
    onUpdateTransform: (Transform3D) -> Unit,
    onCommitTransform: () -> Unit,
    onResetTransform: () -> Unit,
    onSnapToGround: () -> Unit,
    onSnapToGrid: () -> Unit,
    onUpdateThreeDShadow: ((ThreeDShadowConfig) -> ThreeDShadowConfig) -> Unit,
    onResetThreeDShadow: () -> Unit
) {
    val t = obj.transform
    var activeTab by remember { mutableStateOf(InspectorTab.POS) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BtnFillEnd)
            .border(1.dp, DividerColor, RoundedCornerShape(10.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (multiCount > 1) "$multiCount Layers" else obj.name,
                style = MaterialTheme.typography.titleSmall,
                color = IconActive,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                MiniChipButton(
                    label = if (obj.castShadow) "Shadow: ON" else "Shadow: OFF",
                    active = obj.castShadow,
                    onClick = { onSetCastShadow(!obj.castShadow) }
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(BtnFillStart)
                        .border(1.dp, BtnBorder, RoundedCornerShape(6.dp))
                        .clickable(onClick = onSnapToGround)
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.VerticalAlignBottom, contentDescription = "Snap to Y=0", tint = IconActive, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Y=0", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextTitle)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(BtnFillStart)
                        .border(1.dp, BtnBorder, RoundedCornerShape(6.dp))
                        .clickable(onClick = onSnapToGrid)
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.GridOn, contentDescription = "Align to Grid", tint = IconActive, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Grid", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextTitle)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(BtnFillStart)
                        .border(1.dp, BtnBorder, RoundedCornerShape(6.dp))
                        .clickable(onClick = onResetTransform)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = "Reset Transform", tint = IconDefault, modifier = Modifier.size(13.dp))
                }
            }
        }

        // Material Color Swatches for 3D Objects
        if (obj.type != ObjectType.IMAGE_2D) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tint", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextMuted)
                LayerSwatchPalette.forEach { argb ->
                    val selected = obj.colorArgb == argb
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(argb.toInt()))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) IconActive else BtnBorder,
                                shape = CircleShape
                            )
                            .clickable { onSetColor(argb) }
                    )
                }
            }
        }

        // Auto-Focus (Follow Camera Rotation) per-layer control
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Focus",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextMuted,
                modifier = Modifier.padding(end = 2.dp)
            )
            FollowCameraMode.entries.forEach { mode ->
                MiniChipButton(
                    label = mode.shortLabel,
                    active = obj.followCameraMode == mode,
                    onClick = { onSetFollowMode(mode) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Pos / Rot / Scale Axis Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            InspectorTab.entries.forEach { tab ->
                val active = activeTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (active) ToolActiveBg else BgMain.copy(alpha = 0.5f))
                        .border(1.dp, if (active) TzActivePillStroke else DividerColor, RoundedCornerShape(7.dp))
                        .clickable { activeTab = tab }
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (active) IconActive else IconDefault
                    )
                }
            }
        }

        when (activeTab) {
            InspectorTab.POS -> {
                CompactAxisSlider("X", t.position.x, -8f..8f, "${"%.2f".format(t.position.x)}", onValueChangeFinished = onCommitTransform) {
                    onUpdateTransform(t.copy(position = t.position.copy(x = it)))
                }
                CompactAxisSlider("Y", t.position.y, -4f..10f, "${"%.2f".format(t.position.y)}", onValueChangeFinished = onCommitTransform) {
                    onUpdateTransform(t.copy(position = t.position.copy(y = it)))
                }
                CompactAxisSlider("Z", t.position.z, -8f..8f, "${"%.2f".format(t.position.z)}", onValueChangeFinished = onCommitTransform) {
                    onUpdateTransform(t.copy(position = t.position.copy(z = it)))
                }
            }

            InspectorTab.ROT -> {
                fun normDeg(d: Float) = ((d % 360f) + 360f) % 360f
                val rx = normDeg(t.rotationDeg.x)
                val ry = normDeg(t.rotationDeg.y)
                val rz = normDeg(t.rotationDeg.z)
                CompactAxisSlider("X", rx, 0f..360f, "${rx.toInt()}°", onValueChangeFinished = onCommitTransform) {
                    onUpdateTransform(t.copy(rotationDeg = t.rotationDeg.copy(x = it)))
                }
                CompactAxisSlider("Y", ry, 0f..360f, "${ry.toInt()}°", onValueChangeFinished = onCommitTransform) {
                    onUpdateTransform(t.copy(rotationDeg = t.rotationDeg.copy(y = it)))
                }
                CompactAxisSlider("Z", rz, 0f..360f, "${rz.toInt()}°", onValueChangeFinished = onCommitTransform) {
                    onUpdateTransform(t.copy(rotationDeg = t.rotationDeg.copy(z = it)))
                }
            }

            InspectorTab.SCALE -> {
                CompactAxisSlider("All", t.scale.x, 0.2f..6f, "${"%.2f".format(t.scale.x)}x", onValueChangeFinished = onCommitTransform) {
                    onUpdateTransform(t.copy(scale = Vec3(it, it, it)))
                }
                CompactAxisSlider("Y", t.scale.y, 0.2f..6f, "${"%.2f".format(t.scale.y)}x", onValueChangeFinished = onCommitTransform) {
                    onUpdateTransform(t.copy(scale = t.scale.copy(y = it)))
                }
            }

            InspectorTab.SHADOW_3D -> {
                val cfg = obj.threeDShadow
                val shadowSwatches = listOf(0xFF000000L, 0xFF1E293BL, 0xFF1E3A8AL, 0xFF4C1D95L, 0xFF7F1D1DL)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniChipButton(
                            label = if (cfg.enabled) "3D Shadow: ON" else "3D Shadow: OFF",
                            active = cfg.enabled,
                            onClick = { onUpdateThreeDShadow { it.copy(enabled = !it.enabled) } }
                        )
                        MiniChipButton(
                            label = "Reset",
                            active = false,
                            onClick = onResetThreeDShadow
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThreeDShadowPreset.entries.forEach { preset ->
                            val selected = cfg.preset == preset
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (selected) ToolActiveBg else BgMain.copy(alpha = 0.5f))
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) TzActivePillStroke else DividerColor,
                                        shape = RoundedCornerShape(7.dp)
                                    )
                                    .clickable { onUpdateThreeDShadow { it.copy(preset = preset, enabled = true) } }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.5.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (selected) IconActive else IconDefault,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniChipButton(
                            label = if (cfg.autoColor) "Color: Auto" else "Auto",
                            active = cfg.autoColor,
                            onClick = { onUpdateThreeDShadow { it.copy(autoColor = true) } }
                        )
                        shadowSwatches.forEach { argb ->
                            val picked = !cfg.autoColor && cfg.manualColorArgb == argb
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb.toInt()))
                                    .border(
                                        width = if (picked) 2.dp else 1.dp,
                                        color = if (picked) TzAccentBlue else DividerColor,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        onUpdateThreeDShadow { it.copy(autoColor = false, manualColorArgb = argb, enabled = true) }
                                    }
                            )
                        }
                    }

                    StudioSliderRow(
                        label = "Opacity",
                        value = cfg.opacity * 100f,
                        valueRange = 0f..100f,
                        valueLabel = "${(cfg.opacity * 100f).toInt()}%",
                        step = 5f,
                        onValueChange = { v -> onUpdateThreeDShadow { it.copy(opacity = (v / 100f).coerceIn(0f, 1f), enabled = true) } }
                    )
                    StudioSliderRow(
                        label = "Stretch",
                        value = cfg.stretch * 100f,
                        valueRange = 15f..350f,
                        valueLabel = "${(cfg.stretch * 100f).toInt()}%",
                        step = 10f,
                        onValueChange = { v -> onUpdateThreeDShadow { it.copy(stretch = (v / 100f).coerceIn(0.15f, 3.5f), enabled = true) } }
                    )
                    StudioSliderRow(
                        label = "Expand",
                        value = cfg.expand * 100f,
                        valueRange = 0f..200f,
                        valueLabel = "${(cfg.expand * 100f).toInt()}%",
                        step = 10f,
                        onValueChange = { v -> onUpdateThreeDShadow { it.copy(expand = (v / 100f).coerceIn(0f, 2.0f), enabled = true) } }
                    )
                    StudioSliderRow(
                        label = "Hardness",
                        value = cfg.hardness * 100f,
                        valueRange = 0f..100f,
                        valueLabel = "${(cfg.hardness * 100f).toInt()}%",
                        step = 5f,
                        onValueChange = { v -> onUpdateThreeDShadow { it.copy(hardness = (v / 100f).coerceIn(0f, 1f), enabled = true) } }
                    )
                    StudioSliderRow(
                        label = "Blur",
                        value = cfg.blur,
                        valueRange = 0f..100f,
                        valueLabel = "${cfg.blur.toInt()}",
                        step = 5f,
                        onValueChange = { v -> onUpdateThreeDShadow { it.copy(blur = v.coerceIn(0f, 100f), enabled = true) } }
                    )
                    StudioSliderRow(
                        label = "Angle",
                        value = cfg.angleDeg,
                        valueRange = 0f..360f,
                        valueLabel = "${cfg.angleDeg.toInt()}°",
                        step = 5f,
                        onValueChange = { v -> onUpdateThreeDShadow { it.copy(angleDeg = v.coerceIn(0f, 360f), enabled = true) } }
                    )
                    StudioSliderRow(
                        label = "Distance",
                        value = cfg.distance,
                        valueRange = 0f..700f,
                        valueLabel = "${cfg.distance.toInt()}px",
                        step = 15f,
                        onValueChange = { v -> onUpdateThreeDShadow { it.copy(distance = v.coerceIn(0f, 700f), enabled = true) } }
                    )
                    StudioSliderRow(
                        label = "Offset X",
                        value = cfg.offsetX,
                        valueRange = -500f..500f,
                        valueLabel = "${cfg.offsetX.toInt()}px",
                        step = 15f,
                        onValueChange = { v -> onUpdateThreeDShadow { it.copy(offsetX = v.coerceIn(-500f, 500f), enabled = true) } }
                    )
                    StudioSliderRow(
                        label = "Offset Y",
                        value = cfg.offsetY,
                        valueRange = -500f..500f,
                        valueLabel = "${cfg.offsetY.toInt()}px",
                        step = 15f,
                        onValueChange = { v -> onUpdateThreeDShadow { it.copy(offsetY = v.coerceIn(-500f, 500f), enabled = true) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactAxisSlider(
    axis: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    readout: String,
    onValueChangeFinished: () -> Unit = {},
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = axis,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
            color = IconDefault,
            modifier = Modifier.width(20.dp)
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = TzAccentPrimary,
                activeTrackColor = TzAccentPrimary,
                inactiveTrackColor = DividerColor
            ),
            modifier = Modifier
                .weight(1f)
                .height(22.dp)
        )
        Text(
            text = readout,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = TzAccentBlue,
            modifier = Modifier.width(42.dp)
        )
    }
}

@Composable
private fun MiniChipButton(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) ToolActiveBg else BgMain.copy(alpha = 0.5f))
            .border(1.dp, if (active) IconActive else DividerColor, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (active) IconActive else IconDefault
        )
    }
}

@Composable
private fun SmallRowToolIcon(
    icon: ImageVector,
    description: String,
    active: Boolean,
    tint: Color? = null,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(26.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint ?: if (active) IconActive else IconDefault,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
private fun BottomLayerAction(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val resolvedTint = when {
        !enabled -> TextMuted.copy(alpha = 0.45f)
        tint != null -> tint
        else -> IconActive
    }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .let { if (enabled) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 6.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = resolvedTint, modifier = Modifier.size(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = resolvedTint
        )
    }
}
