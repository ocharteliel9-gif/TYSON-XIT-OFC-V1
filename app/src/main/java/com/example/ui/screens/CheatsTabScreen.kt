package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppStrings
import com.example.core.model.CheatModuleId
import com.example.ui.components.GlassCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTurquoise
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.NeonMagenta

private data class CheatCardSpec(
    val id: CheatModuleId,
    val icon: ImageVector,
    val accent: Color
)

private val cheatSpecs = listOf(
    CheatCardSpec(CheatModuleId.FAKE_LAG, Icons.Rounded.NetworkCheck, CyberCyan),
    CheatCardSpec(CheatModuleId.TELEPORT, Icons.Rounded.SwapHoriz, ElectricViolet),
    CheatCardSpec(CheatModuleId.ESP, Icons.Rounded.Visibility, EmeraldTurquoise),
    CheatCardSpec(CheatModuleId.ANTI_BAN, Icons.Rounded.Security, NeonMagenta),
    CheatCardSpec(CheatModuleId.ANTI_BLACKLIST, Icons.Rounded.Block, CyberCyan),
    CheatCardSpec(CheatModuleId.GHOST_MOVE, Icons.Rounded.Waves, ElectricViolet),
    CheatCardSpec(CheatModuleId.FREEZE_TIME, Icons.Rounded.AcUnit, EmeraldTurquoise)
)

@Composable
fun CheatsTabScreen(
    strings: AppStrings,
    activeCheats: Set<CheatModuleId>,
    onToggleCheat: (CheatModuleId) -> Unit
) {
    val palette = LocalGlassPalette.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = strings.cheatsTag,
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricViolet
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.cheatsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
            }
        }

        // Honest demo disclaimer banner
        item {
            GlassCard(
                borderColor = CyberCyan.copy(alpha = 0.55f),
                backgroundColor = CyberCyan.copy(alpha = if (palette.isDark) 0.10f else 0.14f),
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.cheatsDisclaimer,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textPrimary
                    )
                }
            }
        }

        items(cheatSpecs, key = { it.id.id }) { spec ->
            val enabled = spec.id in activeCheats
            CheatModuleCard(
                spec = spec,
                title = strings.cheatTitle(spec.id),
                description = strings.cheatDescription(spec.id),
                demoLabel = strings.demoBadge,
                statusLabel = if (enabled) strings.active else strings.inactive,
                enabled = enabled,
                onToggle = { onToggleCheat(spec.id) }
            )
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun CheatModuleCard(
    spec: CheatCardSpec,
    title: String,
    description: String,
    demoLabel: String,
    statusLabel: String,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    val palette = LocalGlassPalette.current
    val borderColor by animateColorAsState(
        targetValue = if (enabled) spec.accent else palette.borderSubtle,
        animationSpec = tween(240),
        label = "cheatBorder"
    )
    val bgBrush = if (enabled) {
        Brush.horizontalGradient(
            listOf(spec.accent.copy(alpha = 0.20f), palette.glassElevated)
        )
    } else {
        Brush.horizontalGradient(
            listOf(palette.glassSurface, palette.glassSubtle)
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(bgBrush)
            .border(width = if (enabled) 1.4.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(20.dp))
            .testTag("cheat_card_${spec.id.id}")
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(spec.accent.copy(alpha = if (enabled) 0.28f else 0.14f))
                .border(1.dp, spec.accent.copy(alpha = if (enabled) 0.9f else 0.45f), RoundedCornerShape(14.dp))
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = title,
                tint = if (enabled) Color.White else spec.accent,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(spec.accent.copy(alpha = 0.16f))
                        .border(1.dp, spec.accent.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = demoLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = spec.accent
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) spec.accent else palette.textMuted
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = enabled,
            onCheckedChange = { onToggle() },
            modifier = Modifier.testTag("cheat_switch_${spec.id.id}"),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = spec.accent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = palette.textMuted.copy(alpha = 0.4f)
            )
        )
    }
}
