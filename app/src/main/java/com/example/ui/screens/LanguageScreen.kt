package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.AppStrings
import com.example.core.model.AppLanguage
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StatusPill
import com.example.ui.components.TysonLogoBadge
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldButtonEnd
import com.example.ui.theme.EmeraldButtonStart
import com.example.ui.theme.EmeraldTurquoise
import com.example.ui.theme.LocalGlassPalette

@Composable
fun LanguageScreen(
    strings: AppStrings,
    selectedLanguage: AppLanguage,
    rememberLanguage: Boolean,
    canNavigateBack: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleRemember: (Boolean) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(enabled = canNavigateBack, onBack = onBack)
    val palette = LocalGlassPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Brand Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TysonLogoBadge(size = 38.dp, cornerRadius = 10.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${strings.appBrand} ${strings.versionTag}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.textPrimary
                )
                Text(
                    text = strings.credits,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted
                )
            }
            StatusPill(
                label = strings.online,
                active = true,
                accentColor = EmeraldTurquoise
            )
        }

        Spacer(modifier = Modifier.height(52.dp))

        // Main Title
        Text(
            text = strings.selectLanguageTitle,
            style = MaterialTheme.typography.displaySmall.copy(fontSize = 26.sp),
            color = palette.textPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = strings.selectLanguageBadge,
            style = MaterialTheme.typography.labelMedium,
            color = ElectricViolet,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = strings.selectLanguageSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(34.dp))

        // ES / EN Selection Cards
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            LanguageOptionCard(
                index = "01",
                code = "ES",
                title = "ESPAÑOL",
                subtitle = strings.spanishSubtitle,
                accent = AmberPending,
                selected = selectedLanguage == AppLanguage.ES,
                onClick = { onSelectLanguage(AppLanguage.ES) },
                testTag = "lang_es_card",
                modifier = Modifier.weight(1f)
            )
            LanguageOptionCard(
                index = "02",
                code = "EN",
                title = "ENGLISH",
                subtitle = strings.englishSubtitle,
                accent = CyberCyan,
                selected = selectedLanguage == AppLanguage.EN,
                onClick = { onSelectLanguage(AppLanguage.EN) },
                testTag = "lang_en_card",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(38.dp))

        // Remember Language Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(palette.glassSurface)
                .border(1.dp, palette.borderSubtle, RoundedCornerShape(18.dp))
                .testTag("remember_language_toggle")
                .clickable { onToggleRemember(!rememberLanguage) }
                .padding(start = 6.dp, end = 16.dp, top = 2.dp, bottom = 2.dp)
        ) {
            Checkbox(
                checked = rememberLanguage,
                onCheckedChange = onToggleRemember,
                colors = CheckboxDefaults.colors(
                    checkedColor = EmeraldTurquoise,
                    uncheckedColor = palette.textMuted,
                    checkmarkColor = Color(0xFF041D18)
                )
            )
            Text(
                text = strings.rememberLanguage,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        GradientActionButton(
            text = strings.continueBtn,
            onClick = onContinue,
            colors = listOf(EmeraldButtonStart, EmeraldButtonEnd),
            leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
            testTag = "language_continue_button"
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = strings.credits,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMuted
        )
    }
}

@Composable
private fun LanguageOptionCard(
    index: String,
    code: String,
    title: String,
    subtitle: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent else palette.borderSubtle,
        animationSpec = tween(220),
        label = "langBorder"
    )
    val bgBrush = if (selected) {
        Brush.verticalGradient(
            listOf(accent.copy(alpha = 0.22f), palette.glassElevated)
        )
    } else {
        Brush.verticalGradient(
            listOf(palette.glassSurface, palette.glassSubtle)
        )
    }

    Column(
        modifier = modifier
            .heightIn(min = 152.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bgBrush)
            .border(width = if (selected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(22.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(13.dp))
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent
                )
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = index,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMuted
                )
            }
        }

        Column {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 2
            )
        }
    }
}
