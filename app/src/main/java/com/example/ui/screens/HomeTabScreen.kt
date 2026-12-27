package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.AppStrings
import com.example.core.model.MainTab
import com.example.core.model.MainUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StatusPill
import com.example.ui.components.TysonLogoBadge
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldButtonEnd
import com.example.ui.theme.EmeraldButtonStart
import com.example.ui.theme.EmeraldTurquoise
import com.example.ui.theme.LocalGlassPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeTabScreen(
    strings: AppStrings,
    state: MainUiState,
    onActivatePanel: () -> Unit,
    onDeactivatePanel: () -> Unit,
    onInjectDemo: () -> Unit,
    onToggleRunInBg: (Boolean) -> Unit,
    onToggleBanner: (Boolean) -> Unit,
    onNavigateTab: (MainTab) -> Unit
) {
    val palette = LocalGlassPalette.current
    val activeControls = state.activeCheats.size
    val totalControls = 7
    val lastTime = if (state.lastInjectTimestamp > 0L) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(state.lastInjectTimestamp))
    } else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section Heading
        item {
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = strings.homeHeaderTag,
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.homeHeaderTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
            }
        }

        // Optional compact status banner
        item {
            AnimatedVisibility(visible = state.hideMatchBanner) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EmeraldTurquoise.copy(alpha = 0.14f))
                        .border(1.dp, EmeraldTurquoise.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${strings.appBrand} ${strings.versionTag} · ${if (state.panelActive) strings.online else strings.standby}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldTurquoise
                    )
                    Text(
                        text = "${activeControls}/$totalControls DEMO",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textPrimary
                    )
                }
            }
        }

        // Hero Main Card
        item {
            GlassCard(
                borderColor = if (state.panelActive) EmeraldTurquoise else palette.borderCyan,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.homeCardStatus.uppercase()} · ${strings.credits.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${strings.appBrand} ${strings.versionTag}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp),
                            color = palette.textPrimary
                        )
                    }
                    StatusPill(
                        label = if (state.panelActive) strings.active else strings.ready,
                        active = state.panelActive,
                        accentColor = if (state.panelActive) EmeraldTurquoise else AmberPending
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(116.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        (if (state.panelActive) EmeraldTurquoise else ElectricViolet).copy(alpha = 0.25f),
                                        Color.Transparent
                                    )
                                )
                            )
                    ) {
                        TysonLogoBadge(size = 96.dp, cornerRadius = 24.dp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (state.panelActive) strings.homeCardActiveDesc else strings.homeCardReadyDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )

                    if (state.demoInjected && lastTime != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        StatusPill(
                            label = "DEMO INIT · $lastTime",
                            active = true,
                            accentColor = CyberCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // ACTIVAR / DESACTIVAR ROW
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GradientActionButton(
                        text = strings.activatePanel,
                        onClick = onActivatePanel,
                        colors = listOf(EmeraldButtonStart, EmeraldButtonEnd),
                        leadingIcon = Icons.Rounded.PlayArrow,
                        contentColor = Color(0xFF031F1A),
                        testTag = "activate_panel_button",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // DESACTIVAR PANEL
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CrimsonError.copy(alpha = 0.16f))
                            .border(1.dp, CrimsonError.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .testTag("deactivate_panel_button")
                            .clickable(onClick = onDeactivatePanel)
                            .padding(horizontal = 10.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = null,
                            tint = CrimsonError,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.deactivatePanel,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // INYECTAR (Authorized Demo Initializer)
                    GradientActionButton(
                        text = strings.injectBtn,
                        onClick = onInjectDemo,
                        colors = listOf(ElectricViolet, CyberCyan),
                        leadingIcon = Icons.Rounded.Bolt,
                        contentColor = Color.White,
                        testTag = "inject_demo_button",
                        modifier = Modifier.weight(0.85f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = strings.injectNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Local Telemetry Grid
        item {
            GlassCard(
                borderColor = palette.borderViolet,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.telemetryTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "SYNC",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldTurquoise,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .border(1.dp, EmeraldTurquoise.copy(alpha = 0.6f), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TelemetryMiniCard(
                        label = strings.telemetryApp,
                        value = if (state.panelActive) strings.online else strings.standby,
                        accent = if (state.panelActive) EmeraldTurquoise else CyberCyan,
                        onClick = {},
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMiniCard(
                        label = strings.telemetryPermissions,
                        value = "${state.permissions.grantedCount}/3",
                        accent = if (state.permissions.grantedCount == 3) EmeraldTurquoise else AmberPending,
                        onClick = { onNavigateTab(MainTab.PROTECTION) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TelemetryMiniCard(
                        label = strings.telemetryOverlay,
                        value = if (state.permissions.serviceRunning) strings.active else if (state.permissions.overlayGranted) strings.ready else strings.configure,
                        accent = if (state.permissions.serviceRunning) EmeraldTurquoise else AmberPending,
                        onClick = { onNavigateTab(MainTab.FLOATING) },
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMiniCard(
                        label = strings.telemetryControls,
                        value = "$activeControls / $totalControls",
                        accent = if (activeControls > 0) CyberCyan else ElectricViolet,
                        onClick = { onNavigateTab(MainTab.CHEATS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // System Behavior Card
        item {
            GlassCard(
                borderColor = palette.borderTurquoise,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.behaviorTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.behaviorSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                BehaviorSwitchRow(
                    title = strings.runInBgTitle,
                    desc = strings.runInBgDesc,
                    checked = state.runInBackground,
                    onCheckedChange = onToggleRunInBg,
                    testTag = "switch_run_bg"
                )

                HorizontalDivider(
                    color = palette.borderSubtle,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                BehaviorSwitchRow(
                    title = strings.showBannerTitle,
                    desc = strings.showBannerDesc,
                    checked = state.hideMatchBanner,
                    onCheckedChange = onToggleBanner,
                    testTag = "switch_compact_banner"
                )
            }
        }

        // 4-Node Status Timeline
        item {
            GlassCard(
                borderColor = palette.borderSubtle,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimelineNode(label = strings.timelineEngine, active = state.panelActive)
                    TimelineConnector(active = state.permissions.overlayGranted)
                    TimelineNode(label = strings.timelineOverlay, active = state.permissions.overlayGranted)
                    TimelineConnector(active = state.permissions.notificationsGranted)
                    TimelineNode(label = strings.timelineNotify, active = state.permissions.notificationsGranted)
                    TimelineConnector(active = state.demoInjected)
                    TimelineNode(label = strings.timelineDemo, active = state.demoInjected)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun TelemetryMiniCard(
    label: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.glassSubtle)
            .border(1.dp, palette.borderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BehaviorSwitchRow(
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
        Spacer(modifier = Modifier.width(12.dp))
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

@Composable
private fun TimelineNode(label: String, active: Boolean) {
    val color = if (active) EmeraldTurquoise else LocalGlassPalette.current.textMuted
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.22f))
                .border(1.2.dp, color, CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
            color = color
        )
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.TimelineConnector(active: Boolean) {
    Box(
        modifier = Modifier
            .weight(1f)
            .padding(bottom = 14.dp)
            .height(1.5.dp)
            .background(
                if (active) EmeraldTurquoise.copy(alpha = 0.7f)
                else LocalGlassPalette.current.borderSubtle
            )
    )
}
