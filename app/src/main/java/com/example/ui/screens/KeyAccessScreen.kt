package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.i18n.AppStrings
import com.example.core.model.AppLanguage
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StatusPill
import com.example.ui.components.TysonLogoBadge
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldTurquoise
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.SunsetButtonEnd
import com.example.ui.theme.SunsetButtonMid
import com.example.ui.theme.SunsetButtonStart

@Composable
fun KeyAccessScreen(
    strings: AppStrings,
    language: AppLanguage,
    savedKey: String,
    keyError: Boolean,
    onKeyChanged: () -> Unit,
    onSubmitKey: (String) -> Unit,
    onOpenLanguage: () -> Unit
) {
    BackHandler(onBack = onOpenLanguage)
    val context = LocalContext.current
    val palette = LocalGlassPalette.current
    val whatsappUrl = stringResource(R.string.whatsapp_channel_url)

    var keyInput by rememberSaveable { mutableStateOf(savedKey) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top-right quick language pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.glassSurface,
                border = BorderStroke(1.dp, palette.borderSubtle),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("key_lang_button")
                    .clickable(onClick = onOpenLanguage)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = strings.langSettingTitle,
                        tint = CyberCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = language.code.uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = palette.textPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        TysonLogoBadge(size = 92.dp, cornerRadius = 24.dp)

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = strings.appBrand,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(ElectricViolet.copy(alpha = 0.22f))
                    .border(1.dp, ElectricViolet, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = strings.versionTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "GAMING PANEL // ${strings.localLicenseTag}",
            style = MaterialTheme.typography.labelMedium,
            color = NeonMagenta
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Main Access Glass Card
        GlassCard(
            borderColor = palette.borderViolet,
            contentPadding = PaddingValues(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                StatusPill(
                    label = strings.systemReady,
                    active = true,
                    accentColor = EmeraldTurquoise
                )
                Text(
                    text = strings.localLicenseTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "${strings.appBrand} ${strings.versionTag}",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.keyScreenSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.glassSubtle)
                    .border(1.dp, palette.borderSubtle, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = EmeraldTurquoise,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.localLicenseNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.accessKeyLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = "DATASTORE",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricViolet
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = keyInput,
                onValueChange = {
                    keyInput = it
                    if (keyError) onKeyChanged()
                },
                placeholder = {
                    Text(
                        text = strings.accessKeyPlaceholder,
                        color = palette.textMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        tint = CyberCyan
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = { passwordVisible = !passwordVisible },
                        modifier = Modifier.testTag("toggle_key_visibility")
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (passwordVisible) strings.hideKey else strings.showKey,
                            tint = palette.textSecondary
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                isError = keyError,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmitKey(keyInput) }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.glassSubtle,
                    unfocusedContainerColor = palette.glassSubtle,
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = palette.borderSubtle,
                    errorBorderColor = CrimsonError,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    cursorColor = CyberCyan
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("access_key_input")
            )

            AnimatedVisibility(visible = keyError) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = CrimsonError,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.invalidKeyError,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonError
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            GradientActionButton(
                text = strings.openPanel,
                onClick = { onSubmitKey(keyInput) },
                colors = listOf(SunsetButtonStart, SunsetButtonMid, SunsetButtonEnd),
                contentColor = Color.White,
                testTag = "open_panel_button"
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = palette.borderSubtle)
                Text(
                    text = "  ${strings.orDivider}  ",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = palette.borderSubtle)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(ElectricViolet.copy(0.24f), CyberCyan.copy(0.16f))
                        )
                    )
                    .border(1.dp, palette.borderViolet, RoundedCornerShape(16.dp))
                    .testTag("get_key_button")
                    .clickable {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(whatsappUrl)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Key,
                    contentDescription = null,
                    tint = AmberPending,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.getKey,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "${strings.appBrand} ${strings.versionTag} · ${strings.credits}",
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}
