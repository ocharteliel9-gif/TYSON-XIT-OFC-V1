package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.i18n.AppStrings
import com.example.core.model.MainTab
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTurquoise
import com.example.ui.theme.LocalGlassPalette

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = LocalGlassPalette.current.borderCyan,
    backgroundColor: Color = LocalGlassPalette.current.glassSurface,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(BorderStroke(1.dp, borderColor), shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun TysonLogoBadge(
    size: Dp = 44.dp,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_tyson_logo)
    } else {
        null
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(listOf(CyberCyan, ElectricViolet)),
                shape = RoundedCornerShape(cornerRadius)
            )
    ) {
        AsyncImage(
            model = R.drawable.img_tyson_logo,
            contentDescription = "TYSON XIT OFC V1 Logo",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size)
        )
    }
}

@Composable
fun StatusPill(
    label: String,
    active: Boolean,
    accentColor: Color = if (active) EmeraldTurquoise else AmberPending,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(accentColor.copy(alpha = if (palette.isDark) 0.14f else 0.18f))
            .border(1.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(accentColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (palette.isDark) accentColor else palette.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    contentColor: Color = Color(0xFF041A18),
    testTag: String? = null
) {
    val shape = RoundedCornerShape(16.dp)
    val baseModifier = modifier
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .clip(shape)
        .background(
            brush = if (enabled) Brush.horizontalGradient(colors)
            else Brush.horizontalGradient(listOf(Color.Gray.copy(0.4f), Color.Gray.copy(0.3f)))
        )
        .border(1.dp, Color.White.copy(alpha = 0.25f), shape)
        .let { if (testTag != null) it.testTag(testTag) else it }
        .clickable(enabled = enabled, onClick = onClick)

    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = baseModifier.padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TopPanelBar(
    strings: AppStrings,
    panelActive: Boolean,
    onMinimize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.glassSurface,
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(palette.borderCyan, palette.borderViolet))
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
        ) {
            TysonLogoBadge(size = 38.dp, cornerRadius = 10.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${strings.appBrand} ${strings.versionTag}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = strings.credits,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = palette.textMuted,
                    maxLines = 1
                )
            }
            StatusPill(
                label = if (panelActive) strings.online else strings.standby,
                active = panelActive,
                accentColor = if (panelActive) EmeraldTurquoise else CyberCyan
            )
            IconButton(
                onClick = onMinimize,
                modifier = Modifier.testTag("minimize_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Minimize,
                    contentDescription = strings.minimize,
                    tint = palette.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private data class NavTabItem(
    val tab: MainTab,
    val icon: ImageVector,
    val label: (AppStrings) -> String
)

private val panelTabs = listOf(
    NavTabItem(MainTab.HOME, Icons.Rounded.Home) { it.tabHome },
    NavTabItem(MainTab.CHEATS, Icons.Rounded.AutoAwesome) { it.tabCheats },
    NavTabItem(MainTab.FLOATING, Icons.Rounded.Tune) { it.tabFloating },
    NavTabItem(MainTab.PROTECTION, Icons.Rounded.Security) { it.tabProtection },
    NavTabItem(MainTab.SETTINGS, Icons.Rounded.Settings) { it.tabSettings }
)

@Composable
fun BottomPanelNavBar(
    strings: AppStrings,
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.glassElevated)
                .border(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(palette.borderViolet, palette.borderTurquoise, palette.borderCyan)
                    ),
                    RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            panelTabs.forEach { item ->
                val selected = currentTab == item.tab
                val bgColor by animateColorAsState(
                    targetValue = if (selected) ElectricViolet.copy(alpha = 0.24f) else Color.Transparent,
                    animationSpec = tween(220),
                    label = "tabBg"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (selected) ElectricViolet.copy(alpha = 0.85f) else Color.Transparent,
                    animationSpec = tween(220),
                    label = "tabBorder"
                )
                val contentTint by animateColorAsState(
                    targetValue = if (selected) EmeraldTurquoise else palette.textMuted,
                    animationSpec = tween(220),
                    label = "tabTint"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(18.dp))
                        .testTag("tab_${item.tab.name.lowercase()}")
                        .clickable { onSelectTab(item.tab) }
                        .padding(vertical = 6.dp, horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label(strings),
                        tint = contentTint,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label(strings),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 0.2.sp),
                        color = if (selected) palette.textPrimary else palette.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }
    }
}
