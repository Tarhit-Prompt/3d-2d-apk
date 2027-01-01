package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveSheet
import com.example.model.StudioUiState
import com.example.model.TransformTool
import com.example.ui.theme.BtnBorder
import com.example.ui.theme.GlowWhite
import com.example.ui.theme.IconActive
import com.example.ui.theme.IconDefault
import com.example.ui.theme.ShadowDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextTitle
import com.example.ui.theme.ToolActiveBg
import com.example.ui.theme.ToolbarBg
import com.example.ui.theme.ToolbarBorder

@Composable
fun BottomToolbar(
    state: StudioUiState,
    onToggleTool: (TransformTool) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onToggleLayers: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(ToolbarBg)
            .border(
                width = 1.dp,
                color = ToolbarBorder,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolbarItemButton(
                testTag = "tool_move",
                label = "Move",
                isActive = state.activeTool == TransformTool.MOVE && state.activeSheet == ActiveSheet.NONE,
                onClick = { onToggleTool(TransformTool.MOVE) }
            ) { tint -> MoveToolIcon(color = tint, size = 21.dp) }

            ToolbarItemButton(
                testTag = "tool_rotate",
                label = "Rotate",
                isActive = state.activeTool == TransformTool.ROTATE && state.activeSheet == ActiveSheet.NONE,
                onClick = { onToggleTool(TransformTool.ROTATE) }
            ) { tint -> RotateToolIcon(color = tint, size = 21.dp) }

            ToolbarItemButton(
                testTag = "tool_scale",
                label = "Scale",
                isActive = state.activeTool == TransformTool.SCALE && state.activeSheet == ActiveSheet.NONE,
                onClick = { onToggleTool(TransformTool.SCALE) }
            ) { tint -> ScaleToolIcon(color = tint, size = 21.dp) }

            ToolbarItemButton(
                testTag = "tool_camera",
                label = "Camera",
                isActive = state.activeSheet == ActiveSheet.CAMERA,
                onClick = { onOpenSheet(ActiveSheet.CAMERA) }
            ) { tint -> CameraOrbitIcon(color = tint, size = 21.dp) }

            ToolbarItemButton(
                testTag = "tool_light",
                label = "Light",
                isActive = state.activeSheet == ActiveSheet.LIGHT,
                onClick = { onOpenSheet(ActiveSheet.LIGHT) }
            ) { tint -> LightToolIcon(color = tint, size = 21.dp) }

            ToolbarItemButton(
                testTag = "tool_environment",
                label = "World",
                isActive = state.activeSheet == ActiveSheet.ENVIRONMENT,
                onClick = { onOpenSheet(ActiveSheet.ENVIRONMENT) }
            ) { tint -> EnvironmentGlobeIcon(color = tint, size = 21.dp) }

            ToolbarItemButton(
                testTag = "tool_layers",
                label = "Layers",
                isActive = state.layersPanelOpen,
                onClick = onToggleLayers
            ) { tint -> LayersStackIcon(color = tint, size = 21.dp) }
        }
    }
}

@Composable
private fun ToolbarItemButton(
    testTag: String,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit
) {
    val tint = if (isActive) IconActive else IconDefault
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .then(
                    if (isActive) {
                        Modifier
                            .shadow(10.dp, RoundedCornerShape(11.dp), ambientColor = ShadowDark, spotColor = Color.White.copy(alpha = 0.25f))
                            .background(ToolActiveBg, RoundedCornerShape(11.dp))
                            .background(
                                Brush.radialGradient(listOf(GlowWhite, Color.Transparent)),
                                RoundedCornerShape(11.dp)
                            )
                            .border(1.dp, BtnBorder, RoundedCornerShape(11.dp))
                    } else {
                        Modifier.background(Color.Transparent, RoundedCornerShape(11.dp))
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            icon(tint)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = if (isActive) TextTitle else TextMuted,
            maxLines = 1
        )
    }
}
