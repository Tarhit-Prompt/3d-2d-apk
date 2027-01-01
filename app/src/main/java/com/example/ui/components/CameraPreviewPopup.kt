package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.engine.GLTexturePreviewView
import com.example.model.CameraAnglePreset
import com.example.model.CameraAspectRatio
import com.example.model.CameraMovementPreset
import com.example.model.CameraRigState
import com.example.model.RecordingFps
import com.example.model.RecordingMode
import com.example.model.StudioUiState
import com.example.ui.theme.BgMain
import com.example.ui.theme.BtnBorder
import com.example.ui.theme.IconActive
import com.example.ui.theme.TextTitle
import com.example.ui.theme.ToolActiveBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CameraPreviewPopupContent(
    state: StudioUiState,
    onSelectAspectRatio: (CameraAspectRatio) -> Unit,
    onSetFreeRatio: (Float) -> Unit,
    onTogglePlay: () -> Unit,
    onStop: () -> Unit,
    onSelectMovementPreset: (CameraMovementPreset) -> Unit,
    onApplyAnglePreset: (CameraAnglePreset) -> Unit,
    onUpdateSceneCamera: ((CameraRigState) -> CameraRigState) -> Unit,
    onFocusSubject: () -> Unit = {},
    onSelectRecordingMode: (RecordingMode) -> Unit = {},
    onSelectRecordingFps: (RecordingFps) -> Unit = {},
    onStartRecording: () -> Unit = {},
    onStopOrCancelRecording: () -> Unit = {},
    onEnterFullscreenPreview: () -> Unit
) {
    val latestState by rememberUpdatedState(state)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Real-time live feed from the Scene Camera with true aspect cropping
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
                .border(1.dp, BtnBorder, RoundedCornerShape(14.dp))
        ) {
            AndroidView(
                factory = { ctx ->
                    GLTexturePreviewView(ctx) { latestState }
                },
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "LIVE • ${state.selectedAspectRatio.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = IconActive
                )
            }
        }

        // Integrated Video Recording System (Frame-by-Frame + Live Record, 30/60 FPS)
        CameraRecordingPanel(
            recording = state.recording,
            durationSec = state.cameraAnimation.durationSec,
            onSelectMode = onSelectRecordingMode,
            onSelectFps = onSelectRecordingFps,
            onStartRecording = onStartRecording,
            onStopOrCancel = onStopOrCancelRecording
        )

        // Aspect Ratio Selector
        Text(
            text = "Aspect Ratio (True Crop)",
            style = MaterialTheme.typography.titleSmall,
            color = TextTitle
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CameraAspectRatio.entries.forEach { ratio ->
                StudioPresetChip(
                    label = ratio.label,
                    selected = state.selectedAspectRatio == ratio,
                    onClick = { onSelectAspectRatio(ratio) },
                    modifier = Modifier.testTag("aspect_${ratio.name.lowercase()}")
                )
            }
        }

        if (state.selectedAspectRatio == CameraAspectRatio.FREE) {
            StudioSliderRow(
                label = "Custom Free Ratio",
                value = state.freeAspectRatio,
                valueRange = 0.45f..2.4f,
                valueLabel = "%.2f : 1".format(state.freeAspectRatio),
                onValueChange = onSetFreeRatio
            )
        }

        // Symmetrical 2x2 icon-based quick control grid (zero clipped text on any screen width)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTogglePlay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.cameraAnimation.isPlaying) ToolActiveBg else IconActive,
                        contentColor = if (state.cameraAnimation.isPlaying) IconActive else BgMain
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1f).height(44.dp).testTag("popup_play_movement")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (state.cameraAnimation.isPlaying) "Playing" else "Play Move",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                OutlinedButton(
                    onClick = onStop,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1f).height(44.dp)
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = "Stop", tint = TextTitle, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Stop",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextTitle,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onFocusSubject,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1f).height(44.dp).testTag("popup_btn_auto_focus")
                ) {
                    Icon(
                        Icons.Outlined.CenterFocusStrong,
                        contentDescription = "Auto-Focus Subject",
                        tint = IconActive,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Auto-Focus",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextTitle,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Button(
                    onClick = onEnterFullscreenPreview,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ToolActiveBg,
                        contentColor = IconActive
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.weight(1f).height(44.dp).testTag("btn_enter_fullscreen_preview")
                ) {
                    Icon(Icons.Rounded.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Preview",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Quick Angle & Movement chips
        Text(
            text = "Quick Angle",
            style = MaterialTheme.typography.labelMedium,
            color = TextTitle
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                CameraAnglePreset.FRONT,
                CameraAnglePreset.ISOMETRIC,
                CameraAnglePreset.LOW_ANGLE,
                CameraAnglePreset.HIGH_ANGLE,
                CameraAnglePreset.TOP
            ).forEach { angle ->
                StudioPresetChip(
                    label = angle.label,
                    selected = false,
                    onClick = { onApplyAnglePreset(angle) }
                )
            }
        }

        Text(
            text = "Active Movement: ${state.cameraAnimation.preset.label}",
            style = MaterialTheme.typography.labelMedium,
            color = TextTitle
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                CameraMovementPreset.ORBIT_360,
                CameraMovementPreset.CINEMATIC_ORBIT,
                CameraMovementPreset.DOLLY_IN,
                CameraMovementPreset.DOLLY_ZOOM,
                CameraMovementPreset.DRONE_CRANE
            ).forEach { mov ->
                StudioPresetChip(
                    label = mov.label,
                    selected = state.cameraAnimation.preset == mov,
                    onClick = { onSelectMovementPreset(mov) }
                )
            }
        }

        StudioSliderRow(
            label = "Scene Camera Distance",
            value = state.sceneCamera.distance,
            valueRange = 1.5f..25f,
            valueLabel = "%.1fm".format(state.sceneCamera.distance),
            onValueChange = { d -> onUpdateSceneCamera { it.copy(distance = d) } }
        )
    }
}
