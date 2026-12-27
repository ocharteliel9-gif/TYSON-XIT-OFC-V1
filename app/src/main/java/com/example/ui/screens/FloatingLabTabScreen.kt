package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.AppStrings
import com.example.core.model.ColorStyleMode
import com.example.core.model.FloatingButtonConfig
import com.example.core.model.FloatingIconType
import com.example.core.model.FloatingShape
import com.example.core.model.MainUiState
import com.example.ui.components.FloatingBubblePreview
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.floatingIconVector
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldButtonEnd
import com.example.ui.theme.EmeraldButtonStart
import com.example.ui.theme.EmeraldTurquoise
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.NeonMagenta

@Composable
fun FloatingLabTabScreen(
    strings: AppStrings,
    state: MainUiState,
    onSelectButton: (String) -> Unit,
    onUpdateButton: ((FloatingButtonConfig) -> FloatingButtonConfig) -> Unit,
    onAddButton: () -> Unit,
    onDeleteButton: () -> Unit,
    onRestoreDefaults: () -> Unit,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit
) {
    val palette = LocalGlassPalette.current
    val selected = state.floatingButtons.firstOrNull { it.id == state.selectedFloatingButtonId }
        ?: state.floatingButtons.first()
    val selectedIdx = state.floatingButtons.indexOfFirst { it.id == selected.id }.coerceAtLeast(0)

    val red = ((selected.colorRgb shr 16) and 0xFF)
    val green = ((selected.colorRgb shr 8) and 0xFF)
    val blue = (selected.colorRgb and 0xFF)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Numbered Button Selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.floatingTag,
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldTurquoise
                    )
                    Text(
                        text = strings.floatingTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                state.floatingButtons.forEachIndexed { index, btn ->
                    val isSelected = btn.id == selected.id
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) EmeraldTurquoise.copy(alpha = 0.24f)
                                else palette.glassSurface
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) EmeraldTurquoise else palette.borderSubtle,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .testTag("select_floating_btn_${index + 1}")
                            .clickable { onSelectButton(btn.id) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "${index + 1} · ${btn.label.take(8)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                            color = if (isSelected) EmeraldTurquoise else palette.textPrimary
                        )
                    }
                }

                // Add Button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ElectricViolet.copy(alpha = 0.22f))
                        .border(1.dp, ElectricViolet, RoundedCornerShape(14.dp))
                        .testTag("add_floating_button")
                        .clickable(onClick = onAddButton)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.addButton,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.addButton,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Overlay Start / Stop Control Card
        item {
            GlassCard(
                borderColor = if (state.permissions.serviceRunning) EmeraldTurquoise else palette.borderViolet,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.permissions.serviceRunning) {
                    GradientActionButton(
                        text = strings.overlayStopBtn,
                        onClick = onStopOverlay,
                        colors = listOf(CrimsonError, Color(0xFF9C2040)),
                        leadingIcon = Icons.Rounded.LayersClear,
                        contentColor = Color.White,
                        testTag = "stop_overlay_button"
                    )
                } else {
                    GradientActionButton(
                        text = strings.overlayStartBtn,
                        onClick = onStartOverlay,
                        colors = listOf(EmeraldButtonStart, EmeraldButtonEnd),
                        leadingIcon = Icons.Rounded.Layers,
                        contentColor = Color(0xFF04221C),
                        testTag = "start_overlay_button"
                    )
                }
                if (!state.permissions.overlayGranted) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.overlayPermissionHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
        }

        // Selected Button Visibility & Delete Card
        item {
            GlassCard(
                borderColor = palette.borderCyan,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedIdx + 1} · ${selected.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan
                        )
                        Text(
                            text = strings.showButton,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                    Switch(
                        checked = selected.visible,
                        onCheckedChange = { vis -> onUpdateButton { it.copy(visible = vis) } },
                        modifier = Modifier.testTag("toggle_floating_visibility"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldTurquoise,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = palette.textMuted.copy(alpha = 0.45f)
                        )
                    )
                }

                if (state.floatingButtons.size > 1) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CrimsonError.copy(alpha = 0.14f))
                                .border(1.dp, CrimsonError.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                .testTag("delete_floating_button")
                                .clickable(onClick = onDeleteButton)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = strings.deleteButton,
                                tint = CrimsonError,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.deleteButton,
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonError
                            )
                        }
                    }
                }
            }
        }

        // Live Bubble Preview + Size & Opacity
        item {
            GlassCard(
                borderColor = palette.borderTurquoise,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.previewTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = strings.previewSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                FloatingBubblePreview(
                    config = selected,
                    animationsEnabled = state.animationsEnabled
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Size slider
                LabeledSlider(
                    label = strings.sizeLabel,
                    valueLabel = "${selected.sizeDp.toInt()} dp",
                    value = selected.sizeDp,
                    range = 48f..104f,
                    accent = EmeraldTurquoise,
                    onValueChange = { s -> onUpdateButton { it.copy(sizeDp = s) } }
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Opacity slider
                LabeledSlider(
                    label = strings.opacityLabel,
                    valueLabel = "${(selected.opacity * 100).toInt()}%",
                    value = selected.opacity,
                    range = 0.25f..1.0f,
                    accent = CyberCyan,
                    onValueChange = { o -> onUpdateButton { it.copy(opacity = o) } }
                )
            }
        }

        // Bubble Style (Animated RGB vs Static Iridescent) + RGB Sliders
        item {
            GlassCard(
                borderColor = palette.borderViolet,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.colorStyleTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = strings.colorStyleSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StyleModePillCard(
                        label = strings.modeAnimatedRgb,
                        brush = Brush.horizontalGradient(
                            listOf(NeonMagenta, EmeraldTurquoise, CyberCyan, ElectricViolet)
                        ),
                        selected = selected.colorMode == ColorStyleMode.ANIMATED_RGB,
                        onClick = { onUpdateButton { it.copy(colorMode = ColorStyleMode.ANIMATED_RGB) } },
                        modifier = Modifier.weight(1f)
                    )
                    StyleModePillCard(
                        label = strings.modeStaticIridescent,
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color(red, green, blue),
                                ElectricViolet
                            )
                        ),
                        selected = selected.colorMode == ColorStyleMode.STATIC_IRIDESCENT,
                        onClick = { onUpdateButton { it.copy(colorMode = ColorStyleMode.STATIC_IRIDESCENT) } },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.colorRgbLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(red, green, blue))
                            .border(1.dp, Color.White, CircleShape)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))

                LabeledSlider(
                    label = strings.redLabel,
                    valueLabel = "$red",
                    value = red.toFloat(),
                    range = 0f..255f,
                    accent = Color(0xFFFF5A76),
                    onValueChange = { r ->
                        val nextRgb = (r.toInt() shl 16) or (green shl 8) or blue
                        onUpdateButton { it.copy(colorRgb = nextRgb) }
                    }
                )
                LabeledSlider(
                    label = strings.greenLabel,
                    valueLabel = "$green",
                    value = green.toFloat(),
                    range = 0f..255f,
                    accent = EmeraldTurquoise,
                    onValueChange = { g ->
                        val nextRgb = (red shl 16) or (g.toInt() shl 8) or blue
                        onUpdateButton { it.copy(colorRgb = nextRgb) }
                    }
                )
                LabeledSlider(
                    label = strings.blueLabel,
                    valueLabel = "$blue",
                    value = blue.toFloat(),
                    range = 0f..255f,
                    accent = CyberCyan,
                    onValueChange = { b ->
                        val nextRgb = (red shl 16) or (green shl 8) or b.toInt()
                        onUpdateButton { it.copy(colorRgb = nextRgb) }
                    }
                )
            }
        }

        // Shape & Icon Picker
        item {
            GlassCard(
                borderColor = palette.borderCyan,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.shapeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        FloatingShape.CIRCLE to strings.shapeCircle,
                        FloatingShape.SQUARE to strings.shapeSquare,
                        FloatingShape.CUSTOM to strings.shapeCustom
                    ).forEach { (shape, label) ->
                        val active = selected.shape == shape
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) CyberCyan.copy(alpha = 0.22f) else palette.glassSubtle)
                                .border(1.dp, if (active) CyberCyan else palette.borderSubtle, RoundedCornerShape(14.dp))
                                .clickable { onUpdateButton { it.copy(shape = shape) } }
                                .padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                                color = if (active) CyberCyan else palette.textPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.iconTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                val icons = FloatingIconType.entries
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    icons.chunked(4).forEach { rowItems ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowItems.forEach { iconType ->
                                val active = selected.icon == iconType
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (active) ElectricViolet.copy(alpha = 0.28f) else palette.glassSubtle)
                                        .border(1.dp, if (active) ElectricViolet else palette.borderSubtle, RoundedCornerShape(14.dp))
                                        .clickable { onUpdateButton { it.copy(icon = iconType) } }
                                ) {
                                    Icon(
                                        imageVector = floatingIconVector(iconType),
                                        contentDescription = iconType.name,
                                        tint = if (active) EmeraldTurquoise else palette.textSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Position Sliders & Restore Defaults
        item {
            GlassCard(
                borderColor = palette.borderSubtle,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.positionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.glassSubtle)
                            .border(1.dp, palette.borderCyan, RoundedCornerShape(12.dp))
                            .testTag("restore_positions_button")
                            .clickable(onClick = onRestoreDefaults)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = strings.positionReset,
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.positionReset,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                LabeledSlider(
                    label = "X",
                    valueLabel = "${selected.posX} px",
                    value = selected.posX.toFloat(),
                    range = 0f..900f,
                    accent = CyberCyan,
                    onValueChange = { x -> onUpdateButton { it.copy(posX = x.toInt()) } }
                )
                LabeledSlider(
                    label = "Y",
                    valueLabel = "${selected.posY} px",
                    value = selected.posY.toFloat(),
                    range = 40f..1800f,
                    accent = ElectricViolet,
                    onValueChange = { y -> onUpdateButton { it.copy(posY = y.toInt()) } }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun StyleModePillCard(
    label: String,
    brush: Brush,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) ElectricViolet.copy(alpha = 0.22f) else palette.glassSubtle)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) EmeraldTurquoise else palette.borderSubtle,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(50))
                .background(brush)
                .border(1.5.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(50))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) EmeraldTurquoise else palette.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    val palette = LocalGlassPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = palette.borderSubtle
            )
        )
    }
}
