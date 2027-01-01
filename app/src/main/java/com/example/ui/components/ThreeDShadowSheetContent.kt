package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.SceneObject
import com.example.model.ThreeDShadowConfig
import com.example.model.ThreeDShadowPreset
import com.example.ui.theme.BtnFillEnd
import com.example.ui.theme.DividerColor
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextTitle
import com.example.ui.theme.TzAccentBlue

private val ShadowColorSwatches = listOf(
    0xFF000000L,
    0xFF1E293BL,
    0xFF1E3A8AL,
    0xFF4C1D95L,
    0xFF7F1D1DL
)

/**
 * Clean, section-based 3D Shadow tool sheet matching TZ Photo Editor design language
 * and custom round-thumb TzSeekBar sliders. Works in 3D space on both 2D PNGs and 3D models.
 */
@Composable
fun ThreeDShadowSheetContent(
    selectedObject: SceneObject?,
    onUpdateShadow: ((ThreeDShadowConfig) -> ThreeDShadowConfig) -> Unit,
    onResetShadow: () -> Unit
) {
    if (selectedObject == null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BtnFillEnd)
                .border(1.dp, DividerColor, RoundedCornerShape(12.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Select a 2D image or 3D model in the scene to configure its 3D Shadow.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }
        return
    }

    val cfg = selectedObject.threeDShadow

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedObject.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextTitle
            )
            TextButton(onClick = onResetShadow) {
                Text("Reset Shadow", color = TzAccentBlue, fontWeight = FontWeight.SemiBold)
            }
        }

        StudioToggleRow(
            title = "Enable 3D Shadow",
            subtitle = "Real-time floor projection in 3D space",
            checked = cfg.enabled,
            onCheckedChange = { en -> onUpdateShadow { it.copy(enabled = en) } }
        )

        StudioSectionHeader("Preset Mode")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThreeDShadowPreset.entries.forEach { preset ->
                StudioPresetChip(
                    label = preset.label,
                    selected = cfg.preset == preset,
                    onClick = { onUpdateShadow { it.copy(preset = preset, enabled = true) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        StudioSectionHeader("Shadow Color")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioPresetChip(
                label = "Auto",
                selected = cfg.autoColor,
                onClick = { onUpdateShadow { it.copy(autoColor = true) } }
            )
            ShadowColorSwatches.forEach { argb ->
                val picked = !cfg.autoColor && cfg.manualColorArgb == argb
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(argb.toInt()))
                        .border(
                            width = if (picked) 2.dp else 1.dp,
                            color = if (picked) TzAccentBlue else DividerColor,
                            shape = CircleShape
                        )
                        .clickable {
                            onUpdateShadow { it.copy(autoColor = false, manualColorArgb = argb, enabled = true) }
                        }
                )
            }
        }

        StudioSectionHeader("Shape & Softness")
        StudioSliderRow(
            label = "Opacity",
            value = cfg.opacity * 100f,
            valueRange = 0f..100f,
            valueLabel = "${(cfg.opacity * 100f).toInt()}%",
            step = 5f,
            onValueChange = { v -> onUpdateShadow { it.copy(opacity = (v / 100f).coerceIn(0f, 1f), enabled = true) } }
        )
        StudioSliderRow(
            label = "Stretch",
            value = cfg.stretch * 100f,
            valueRange = 15f..350f,
            valueLabel = "${(cfg.stretch * 100f).toInt()}%",
            step = 10f,
            onValueChange = { v -> onUpdateShadow { it.copy(stretch = (v / 100f).coerceIn(0.15f, 3.5f), enabled = true) } }
        )
        StudioSliderRow(
            label = "Expand",
            value = cfg.expand * 100f,
            valueRange = 0f..200f,
            valueLabel = "${(cfg.expand * 100f).toInt()}%",
            step = 10f,
            onValueChange = { v -> onUpdateShadow { it.copy(expand = (v / 100f).coerceIn(0f, 2f), enabled = true) } }
        )
        StudioSliderRow(
            label = "Hardness",
            value = cfg.hardness * 100f,
            valueRange = 0f..100f,
            valueLabel = "${(cfg.hardness * 100f).toInt()}%",
            step = 5f,
            onValueChange = { v -> onUpdateShadow { it.copy(hardness = (v / 100f).coerceIn(0f, 1f), enabled = true) } }
        )
        StudioSliderRow(
            label = "Blur",
            value = cfg.blur,
            valueRange = 0f..100f,
            valueLabel = "${cfg.blur.toInt()}",
            step = 5f,
            onValueChange = { v -> onUpdateShadow { it.copy(blur = v.coerceIn(0f, 100f), enabled = true) } }
        )

        StudioSectionHeader("Position & Angle")
        StudioSliderRow(
            label = "Angle",
            value = cfg.angleDeg,
            valueRange = 0f..360f,
            valueLabel = "${cfg.angleDeg.toInt()}°",
            step = 5f,
            onValueChange = { v -> onUpdateShadow { it.copy(angleDeg = v.coerceIn(0f, 360f), enabled = true) } }
        )
        StudioSliderRow(
            label = "Distance",
            value = cfg.distance,
            valueRange = 0f..700f,
            valueLabel = "${cfg.distance.toInt()}px",
            step = 15f,
            onValueChange = { v -> onUpdateShadow { it.copy(distance = v.coerceIn(0f, 700f), enabled = true) } }
        )
        StudioSliderRow(
            label = "Offset X",
            value = cfg.offsetX,
            valueRange = -500f..500f,
            valueLabel = "${cfg.offsetX.toInt()}px",
            step = 15f,
            onValueChange = { v -> onUpdateShadow { it.copy(offsetX = v.coerceIn(-500f, 500f), enabled = true) } }
        )
        StudioSliderRow(
            label = "Offset Y",
            value = cfg.offsetY,
            valueRange = -500f..500f,
            valueLabel = "${cfg.offsetY.toInt()}px",
            step = 15f,
            onValueChange = { v -> onUpdateShadow { it.copy(offsetY = v.coerceIn(-500f, 500f), enabled = true) } }
        )
    }
}
