package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BgHeader
import com.example.ui.theme.BtnFillEnd
import com.example.ui.theme.DividerColor
import com.example.ui.theme.IconActive
import com.example.ui.theme.IconDefault
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextTitle
import com.example.ui.theme.ToolActiveBg
import com.example.ui.theme.TzAccentBlue
import com.example.ui.theme.TzAccentPrimary
import com.example.ui.theme.TzActivePillStroke
import kotlin.math.roundToInt

private fun computeSmartStep(range: ClosedFloatingPointRange<Float>): Float {
    val span = (range.endInclusive - range.start).coerceAtLeast(1e-4f)
    return when {
        span <= 1.2f -> 0.05f
        span <= 5f -> 0.1f
        span <= 20f -> 0.5f
        span <= 120f -> 1f
        span <= 400f -> 5f
        else -> 10f
    }
}

/**
 * Exact TZ Photo Editor slider design:
 * - Header line: "Label : <bold accentBlue value>"
 * - Control row: 32dp circular '-' button + Material Slider (#2F6BFF thumb/track) + 32dp circular '+' button
 */
@Composable
fun StudioSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    step: Float? = null,
    enabled: Boolean = true
) {
    val clampedValue = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val resolvedStep = step ?: computeSmartStep(valueRange)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = if (enabled) TextMuted else TextMuted.copy(alpha = 0.5f),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Normal
                    )
                ) {
                    append("$label : ")
                }
                withStyle(
                    SpanStyle(
                        color = if (enabled) TzAccentBlue else TextMuted.copy(alpha = 0.6f),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(valueLabel)
                }
            },
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TzCircleStepButton(
                isIncrement = false,
                enabled = enabled && clampedValue > valueRange.start + 1e-4f,
                onClick = {
                    val next = ((clampedValue - resolvedStep) / resolvedStep).roundToInt() * resolvedStep
                    onValueChange(next.coerceIn(valueRange.start, valueRange.endInclusive))
                }
            )

            Spacer(modifier = Modifier.width(6.dp))

            Slider(
                value = clampedValue,
                onValueChange = {
                    if (enabled) onValueChange(it.coerceIn(valueRange.start, valueRange.endInclusive))
                },
                enabled = enabled,
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = TzAccentPrimary,
                    activeTrackColor = TzAccentPrimary,
                    inactiveTrackColor = DividerColor,
                    disabledThumbColor = TextMuted.copy(alpha = 0.45f),
                    disabledActiveTrackColor = DividerColor,
                    disabledInactiveTrackColor = DividerColor.copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            TzCircleStepButton(
                isIncrement = true,
                enabled = enabled && clampedValue < valueRange.endInclusive - 1e-4f,
                onClick = {
                    val next = ((clampedValue + resolvedStep) / resolvedStep).roundToInt() * resolvedStep
                    onValueChange(next.coerceIn(valueRange.start, valueRange.endInclusive))
                }
            )
        }
    }
}

@Composable
private fun TzCircleStepButton(
    isIncrement: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (enabled) BtnFillEnd else BtnFillEnd.copy(alpha = 0.55f))
            .border(
                width = 1.dp,
                color = if (enabled) DividerColor else DividerColor.copy(alpha = 0.5f),
                shape = CircleShape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isIncrement) Icons.Rounded.Add else Icons.Rounded.Remove,
            contentDescription = if (isIncrement) "Increase" else "Decrease",
            tint = if (enabled) TextTitle else TextMuted.copy(alpha = 0.45f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun StudioPresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) ToolActiveBg else BtnFillEnd)
            .border(
                width = 1.dp,
                color = if (selected) TzActivePillStroke else DividerColor,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) IconActive else IconDefault,
            maxLines = 1
        )
    }
}

@Composable
fun StudioToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BtnFillEnd)
            .border(
                width = 1.dp,
                color = if (checked) TzActivePillStroke.copy(alpha = 0.65f) else DividerColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = TextTitle
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = IconActive,
                checkedTrackColor = TzAccentPrimary,
                checkedBorderColor = TzAccentPrimary,
                uncheckedThumbColor = IconDefault,
                uncheckedTrackColor = BgHeader,
                uncheckedBorderColor = DividerColor
            )
        )
    }
}

@Composable
fun StudioSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingText: String? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    fontSize = 10.5.sp
                ),
                color = TzAccentBlue
            )
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = DividerColor.copy(alpha = 0.7f))
    }
}
