package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.AppStrings
import com.example.core.model.PermissionStatus
import com.example.core.permissions.PermissionHelper
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldButtonEnd
import com.example.ui.theme.EmeraldButtonStart
import com.example.ui.theme.EmeraldTurquoise
import com.example.ui.theme.LocalGlassPalette

@Composable
fun ProtectionTabScreen(
    strings: AppStrings,
    permissions: PermissionStatus,
    onCheckPermissions: () -> Unit,
    onStartService: () -> Unit,
    onStopService: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalGlassPalette.current

    val notifyLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onCheckPermissions()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = strings.protectionTag,
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.protectionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
            }
        }

        // Honest disclaimer banner (no fake VPN / no fake anti-ban)
        item {
            GlassCard(
                borderColor = EmeraldTurquoise.copy(alpha = 0.55f),
                backgroundColor = EmeraldTurquoise.copy(alpha = if (palette.isDark) 0.10f else 0.14f),
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = EmeraldTurquoise,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.protectionHonestNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textPrimary
                    )
                }
            }
        }

        // Permissions List Card
        item {
            GlassCard(
                borderColor = palette.borderViolet,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${permissions.grantedCount}/3 ${strings.permGranted}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (permissions.grantedCount == 3) EmeraldTurquoise else AmberPending
                    )
                    StatusPill(
                        label = if (permissions.serviceRunning) strings.serviceRunningLabel else strings.serviceStoppedLabel,
                        active = permissions.serviceRunning,
                        accentColor = if (permissions.serviceRunning) EmeraldTurquoise else AmberPending
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                PermissionStatusRow(
                    icon = Icons.Rounded.Layers,
                    title = strings.permOverlayTitle,
                    description = strings.permOverlayDesc,
                    granted = permissions.overlayGranted,
                    grantedLabel = strings.permGranted,
                    pendingLabel = strings.permPending,
                    actionLabel = strings.configure,
                    onAction = { PermissionHelper.openOverlaySettings(context) },
                    testTag = "configure_overlay_button"
                )

                Spacer(modifier = Modifier.height(10.dp))

                PermissionStatusRow(
                    icon = Icons.Rounded.Notifications,
                    title = strings.permNotifyTitle,
                    description = strings.permNotifyDesc,
                    granted = permissions.notificationsGranted,
                    grantedLabel = strings.permGranted,
                    pendingLabel = strings.permPending,
                    actionLabel = strings.configure,
                    onAction = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissions.notificationsGranted) {
                            notifyLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            PermissionHelper.openAppNotificationSettings(context)
                        }
                    },
                    testTag = "configure_notifications_button"
                )

                Spacer(modifier = Modifier.height(10.dp))

                PermissionStatusRow(
                    icon = Icons.Rounded.SettingsApplications,
                    title = strings.permServiceTitle,
                    description = strings.permServiceDesc,
                    granted = permissions.serviceRunning,
                    grantedLabel = strings.serviceRunningLabel,
                    pendingLabel = strings.serviceStoppedLabel,
                    actionLabel = if (permissions.serviceRunning) strings.stopServiceBtn else strings.startServiceBtn,
                    onAction = {
                        if (permissions.serviceRunning) onStopService() else onStartService()
                    },
                    testTag = "configure_service_button"
                )
            }
        }

        // Recheck Permissions Button
        item {
            GradientActionButton(
                text = strings.checkPermissions,
                onClick = onCheckPermissions,
                colors = listOf(EmeraldButtonStart, EmeraldButtonEnd),
                leadingIcon = Icons.Rounded.Refresh,
                contentColor = Color(0xFF04221C),
                testTag = "check_permissions_button"
            )
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun PermissionStatusRow(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    grantedLabel: String,
    pendingLabel: String,
    actionLabel: String,
    onAction: () -> Unit,
    testTag: String
) {
    val palette = LocalGlassPalette.current
    val accent = if (granted) EmeraldTurquoise else AmberPending

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.glassSubtle)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = if (granted) Icons.Rounded.CheckCircle else icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = palette.textPrimary
                )
                Text(
                    text = if (granted) grantedLabel else pendingLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                    .testTag(testTag)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (palette.isDark) accent else palette.textPrimary
                )
            }
        }
    }
}
