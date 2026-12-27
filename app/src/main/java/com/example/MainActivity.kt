package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.i18n.strings
import com.example.core.model.AppScreen
import com.example.core.model.MainTab
import com.example.core.model.MainUiState
import com.example.ui.components.BottomPanelNavBar
import com.example.ui.components.NebulaBackground
import com.example.ui.components.TopPanelBar
import com.example.ui.screens.CheatsTabScreen
import com.example.ui.screens.FloatingLabTabScreen
import com.example.ui.screens.HomeTabScreen
import com.example.ui.screens.KeyAccessScreen
import com.example.ui.screens.LanguageScreen
import com.example.ui.screens.ProtectionTabScreen
import com.example.ui.screens.SettingsTabScreen
import com.example.ui.theme.EmeraldTurquoise
import com.example.ui.theme.TysonXitTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val vm: MainViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            // Re-check overlay & notification permissions whenever user returns from Settings
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        vm.refreshPermissions()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            TysonXitTheme(darkTheme = state.darkTheme) {
                NebulaBackground(
                    animationsEnabled = state.animationsEnabled,
                    effectIntensity = state.effectIntensity
                ) {
                    TysonRootHost(
                        state = state,
                        vm = vm,
                        onMinimize = { moveTaskToBack(true) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TysonRootHost(
    state: MainUiState,
    vm: MainViewModel,
    onMinimize: () -> Unit
) {
    val strings = state.language.strings()

    if (state.isLoading) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            CircularProgressIndicator(color = EmeraldTurquoise)
        }
        return
    }

    AnimatedContent(
        targetState = state.currentScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "screenTransition"
    ) { screen ->
        when (screen) {
            AppScreen.LANGUAGE -> {
                LanguageScreen(
                    strings = strings,
                    selectedLanguage = state.language,
                    rememberLanguage = state.rememberLanguage,
                    canNavigateBack = state.isUnlocked,
                    onSelectLanguage = vm::selectLanguage,
                    onToggleRemember = vm::setRememberLanguage,
                    onContinue = vm::continueFromLanguage,
                    onBack = { vm.handleBack() }
                )
            }

            AppScreen.KEY_ACCESS -> {
                KeyAccessScreen(
                    strings = strings,
                    language = state.language,
                    savedKey = state.savedKey,
                    keyError = state.keyError,
                    onKeyChanged = vm::clearKeyError,
                    onSubmitKey = vm::verifyAndUnlock,
                    onOpenLanguage = vm::openLanguageSelector
                )
            }

            AppScreen.MAIN_PANEL -> {
                BackHandler(enabled = state.currentTab != MainTab.HOME) {
                    vm.selectTab(MainTab.HOME)
                }

                Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                    TopPanelBar(
                        strings = strings,
                        panelActive = state.panelActive,
                        onMinimize = onMinimize
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = state.currentTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tabTransition"
                        ) { tab ->
                            when (tab) {
                                MainTab.HOME -> HomeTabScreen(
                                    strings = strings,
                                    state = state,
                                    onActivatePanel = vm::activatePanel,
                                    onDeactivatePanel = vm::deactivatePanel,
                                    onInjectDemo = { vm.runDemoInject(strings.injectSuccess) },
                                    onToggleRunInBg = vm::setRunInBackground,
                                    onToggleBanner = vm::setHideMatchBanner,
                                    onNavigateTab = vm::selectTab
                                )

                                MainTab.CHEATS -> CheatsTabScreen(
                                    strings = strings,
                                    activeCheats = state.activeCheats,
                                    onToggleCheat = vm::toggleCheat
                                )

                                MainTab.FLOATING -> FloatingLabTabScreen(
                                    strings = strings,
                                    state = state,
                                    onSelectButton = vm::selectFloatingButton,
                                    onUpdateButton = vm::updateSelectedButton,
                                    onAddButton = { vm.addFloatingButton(strings.newButtonPrefix) },
                                    onDeleteButton = vm::deleteSelectedFloatingButton,
                                    onRestoreDefaults = vm::restoreDefaultFloatingButtons,
                                    onStartOverlay = vm::startOverlayService,
                                    onStopOverlay = vm::stopOverlayService
                                )

                                MainTab.PROTECTION -> ProtectionTabScreen(
                                    strings = strings,
                                    permissions = state.permissions,
                                    onCheckPermissions = vm::refreshPermissions,
                                    onStartService = vm::startOverlayService,
                                    onStopService = vm::stopOverlayService
                                )

                                MainTab.SETTINGS -> SettingsTabScreen(
                                    strings = strings,
                                    state = state,
                                    onSelectLanguage = vm::selectLanguage,
                                    onToggleDarkTheme = vm::setDarkTheme,
                                    onToggleAnimations = vm::setAnimationsEnabled,
                                    onToggleSounds = vm::setSoundsEnabled,
                                    onChangeIntensity = vm::setEffectIntensity,
                                    onSelectSfxOn = vm::selectSfxOn,
                                    onSelectSfxOff = vm::selectSfxOff,
                                    onPreviewSfx = vm::previewSfx,
                                    onResetConfig = vm::resetConfiguration,
                                    onLockSession = vm::lockKeySession
                                )
                            }
                        }
                    }

                    BottomPanelNavBar(
                        strings = strings,
                        currentTab = state.currentTab,
                        onSelectTab = vm::selectTab
                    )
                }
            }
        }
    }
}
