package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.AppStrings
import com.example.core.model.AppLanguage
import com.example.core.model.MainUiState
import com.example.core.model.SfxPreset
import com.example.ui.components.GlassCard
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTurquoise
import com.example.ui.theme.LocalGlassPalette

@Composable
fun SettingsTabScreen(
    strings: AppStrings,
    state: MainUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleAnimations: (Boolean) -> Unit,
    onToggleSounds: (Boolean) -> Unit,
    onChangeIntensity: (Float) -> Unit,
    onSelectSfxOn: (SfxPreset) -> Unit,
    onSelectSfxOff: (SfxPreset) -> Unit,
    onPreviewSfx: (SfxPreset) -> Unit,
    onResetConfig: () -> Unit,
    onLockSession: () -> Unit
) {
    val palette = LocalGlassPalette.current
    var editingOnSound by rememberSaveable { mutableStateOf(true) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    val activePreset = if (editingOnSound) state.sfxOnPreset else state.sfxOffPreset

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = strings.settingsTag,
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricViolet
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
            }
        }

        // Language & Appearance Card
        item {
            GlassCard(
                borderColor = palette.borderCyan,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.langSettingTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = state.language == lang
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) EmeraldTurquoise.copy(alpha = 0.22f) else palette.glassSubtle)
                                .border(1.dp, if (selected) EmeraldTurquoise else palette.borderSubtle, RoundedCornerShape(14.dp))
                                .testTag("settings_lang_${lang.code}")
                                .clickable { onSelectLanguage(lang) }
                        ) {
                            Text(
                                text = lang.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = if (selected) EmeraldTurquoise else palette.textPrimary
                            )
                        }
                    }
                }

                HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 12.dp))

                SettingsSwitchRow(
                    title = strings.darkThemeTitle,
                    desc = strings.darkThemeDesc,
                    checked = state.darkTheme,
                    onCheckedChange = onToggleDarkTheme,
                    testTag = "switch_dark_theme"
                )
                HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 10.dp))

                SettingsSwitchRow(
                    title = strings.animationsTitle,
                    desc = strings.animationsDesc,
                    checked = state.animationsEnabled,
                    onCheckedChange = onToggleAnimations,
                    testTag = "switch_animations"
                )
                HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 10.dp))

                // Effect intensity slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.effectsIntensityTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                            color = palette.textPrimary
                        )
                        Text(
                            text = strings.effectsIntensityDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    Text(
                        text = "${(state.effectIntensity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan
                    )
                }
                Slider(
                    value = state.effectIntensity,
                    onValueChange = onChangeIntensity,
                    valueRange = 0.15f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = CyberCyan,
                        activeTrackColor = CyberCyan,
                        inactiveTrackColor = palette.borderSubtle
                    )
                )
            }
        }

        // Sounds & Interactive SFX Preset Grid (Inspired by Reference Screenshot 4)
        item {
            GlassCard(
                borderColor = palette.borderViolet,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SettingsSwitchRow(
                    title = strings.soundsTitle,
                    desc = strings.soundsDesc,
                    checked = state.soundsEnabled,
                    onCheckedChange = onToggleSounds,
                    testTag = "switch_sounds"
                )

                HorizontalDivider(color = palette.borderSubtle, modifier = Modifier.padding(vertical = 10.dp))

                // ON / OFF Sound Mode Switcher
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(true to strings.soundOnTab, false to strings.soundOffTab).forEach { (isOn, label) ->
                        val active = editingOnSound == isOn
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) EmeraldTurquoise.copy(alpha = 0.22f) else palette.glassSubtle)
                                .border(1.dp, if (active) EmeraldTurquoise else palette.borderSubtle, RoundedCornerShape(14.dp))
                                .clickable { editingOnSound = isOn }
                                .padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = if (active) EmeraldTurquoise else palette.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) EmeraldTurquoise else palette.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                val currentName = if (state.language == AppLanguage.ES) activePreset.titleEs else activePreset.titleEn
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.currentSoundLabel}: $currentName",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = "${SfxPreset.entries.size} SFX",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .border(1.dp, CyberCyan.copy(alpha = 0.6f), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2-Column SFX Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SfxPreset.entries.chunked(2).forEach { pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            pair.forEach { preset ->
                                val selected = preset == activePreset
                                val title = if (state.language == AppLanguage.ES) preset.titleEs else preset.titleEn
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) EmeraldTurquoise.copy(alpha = 0.20f)
                                            else palette.glassSubtle
                                        )
                                        .border(
                                            width = if (selected) 1.4.dp else 1.dp,
                                            color = if (selected) EmeraldTurquoise else palette.borderSubtle,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            if (editingOnSound) onSelectSfxOn(preset)
                                            else onSelectSfxOff(preset)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.code,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                            color = if (selected) EmeraldTurquoise else palette.textMuted
                                        )
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) EmeraldTurquoise else palette.borderSubtle)
                                            .clickable { onPreviewSfx(preset) }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) Icons.Rounded.Check else Icons.Rounded.PlayArrow,
                                            contentDescription = title,
                                            tint = if (selected) Color(0xFF041D18) else palette.textPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Session, Reset & About Card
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
                    Column {
                        Text(
                            text = strings.versionInfoTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                            color = palette.textPrimary
                        )
                        Text(
                            text = strings.versionInfoValue,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan
                        )
                        Text(
                            text = strings.credits,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ElectricViolet.copy(alpha = 0.20f))
                            .border(1.dp, ElectricViolet, RoundedCornerShape(14.dp))
                            .testTag("lock_session_button")
                            .clickable(onClick = onLockSession)
                            .padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = ElectricViolet,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.lockSessionBtn,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CrimsonError.copy(alpha = 0.16f))
                            .border(1.dp, CrimsonError.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                            .testTag("reset_config_button")
                            .clickable { showResetDialog = true }
                            .padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = CrimsonError,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.resetConfigBtn,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = palette.glassElevated,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = { Text(strings.resetDialogTitle) },
            text = { Text(strings.resetDialogDesc) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetConfig()
                    }
                ) {
                    Text(strings.confirm, color = CrimsonError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(strings.cancel, color = palette.textPrimary)
                }
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val palette = LocalGlassPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                color = palette.textPrimary
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EmeraldTurquoise,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = palette.textMuted.copy(alpha = 0.45f)
            )
        )
    }
}
