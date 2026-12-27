package com.example.viewmodel

import android.app.Application
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.PreferencesRepository
import com.example.core.model.AppLanguage
import com.example.core.model.AppScreen
import com.example.core.model.CheatModuleId
import com.example.core.model.ColorStyleMode
import com.example.core.model.FloatingButtonConfig
import com.example.core.model.FloatingIconType
import com.example.core.model.FloatingShape
import com.example.core.model.MainTab
import com.example.core.model.MainUiState
import com.example.core.model.SfxPreset
import com.example.core.model.defaultFloatingButtons
import com.example.core.permissions.PermissionHelper
import com.example.core.sound.SfxPlayer
import com.example.overlay.OverlayControlService
import com.example.overlay.OverlayEvent
import com.example.overlay.OverlayStateBus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PreferencesRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    companion object {
        const val DEFAULT_LOCAL_KEY = "Tyson OFC"
    }

    init {
        viewModelScope.launch {
            val initial = repo.snapshotFlow.first()
            val startScreen = when {
                initial.rememberLanguage && initial.isUnlocked -> AppScreen.MAIN_PANEL
                initial.rememberLanguage -> AppScreen.KEY_ACCESS
                else -> AppScreen.LANGUAGE
            }
            val selectedId = initial.floatingButtons.firstOrNull()?.id ?: "btn_freeze"
            _uiState.value = MainUiState(
                isLoading = false,
                currentScreen = startScreen,
                currentTab = MainTab.HOME,
                language = initial.language,
                rememberLanguage = initial.rememberLanguage,
                savedKey = initial.savedKey,
                isUnlocked = initial.isUnlocked,
                panelActive = initial.panelActive,
                demoInjected = initial.demoInjected,
                lastInjectTimestamp = initial.lastInjectTimestamp,
                runInBackground = initial.runInBackground,
                hideMatchBanner = initial.hideMatchBanner,
                darkTheme = initial.darkTheme,
                animationsEnabled = initial.animationsEnabled,
                soundsEnabled = initial.soundsEnabled,
                effectIntensity = initial.effectIntensity,
                sfxOnPreset = initial.sfxOnPreset,
                sfxOffPreset = initial.sfxOffPreset,
                activeCheats = initial.activeCheats,
                floatingButtons = initial.floatingButtons,
                selectedFloatingButtonId = selectedId,
                permissions = PermissionHelper.getStatus(getApplication())
            )
            pushStateToOverlay()
        }

        // Keep permission service running state live
        viewModelScope.launch {
            OverlayStateBus.isServiceRunning.collect { running ->
                _uiState.update { state ->
                    state.copy(
                        permissions = state.permissions.copy(serviceRunning = running)
                    )
                }
            }
        }

        // Persist drag positions and tap toggles from WindowManager overlay
        viewModelScope.launch {
            OverlayStateBus.events.collect { event ->
                when (event) {
                    is OverlayEvent.PositionChanged -> {
                        val updated = _uiState.value.floatingButtons.map { btn ->
                            if (btn.id == event.id) btn.copy(posX = event.x, posY = event.y) else btn
                        }
                        _uiState.update { it.copy(floatingButtons = updated) }
                        repo.saveFloatingButtons(updated)
                        pushStateToOverlay()
                    }
                    is OverlayEvent.ButtonToggled -> {
                        handleOverlayToggle(event.id, event.isActive)
                    }
                }
            }
        }
    }

    private fun handleOverlayToggle(buttonId: String, isActive: Boolean) {
        val current = _uiState.value
        val updatedButtons = current.floatingButtons.map {
            if (it.id == buttonId) it.copy(isActive = isActive) else it
        }
        val linkedCheat = when (buttonId) {
            "btn_freeze" -> CheatModuleId.FREEZE_TIME
            "btn_ghost" -> CheatModuleId.GHOST_MOVE
            "btn_teleport" -> CheatModuleId.TELEPORT
            else -> null
        }
        val updatedCheats = if (linkedCheat != null) {
            if (isActive) current.activeCheats + linkedCheat else current.activeCheats - linkedCheat
        } else {
            current.activeCheats
        }
        _uiState.update {
            it.copy(
                floatingButtons = updatedButtons,
                activeCheats = updatedCheats
            )
        }
        viewModelScope.launch {
            repo.saveFloatingButtons(updatedButtons)
            if (linkedCheat != null) repo.saveActiveCheats(updatedCheats)
        }
        pushStateToOverlay()
    }

    private fun pushStateToOverlay() {
        val s = _uiState.value
        OverlayStateBus.pushButtons(s.floatingButtons)
        OverlayStateBus.pushFeedbackSettings(
            soundsEnabled = s.soundsEnabled,
            animationsEnabled = s.animationsEnabled,
            sfxOn = s.sfxOnPreset,
            sfxOff = s.sfxOffPreset
        )
    }

    private fun playFeedback(turnedOn: Boolean) {
        val s = _uiState.value
        if (s.soundsEnabled) {
            SfxPlayer.play(if (turnedOn) s.sfxOnPreset else s.sfxOffPreset)
        }
        runCatching {
            val ctx = getApplication<Application>()
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = ctx.getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Vibrator::class.java)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    fun refreshPermissions() {
        _uiState.update { it.copy(permissions = PermissionHelper.getStatus(getApplication())) }
    }

    // --- Language & Onboarding ---

    fun selectLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
        playFeedback(true)
        viewModelScope.launch {
            repo.saveLanguage(language, _uiState.value.rememberLanguage)
        }
    }

    fun setRememberLanguage(remember: Boolean) {
        _uiState.update { it.copy(rememberLanguage = remember) }
        viewModelScope.launch {
            repo.saveLanguage(_uiState.value.language, remember)
        }
    }

    fun continueFromLanguage() {
        val next = if (_uiState.value.isUnlocked) AppScreen.MAIN_PANEL else AppScreen.KEY_ACCESS
        _uiState.update { it.copy(currentScreen = next) }
        playFeedback(true)
        viewModelScope.launch {
            repo.saveLanguage(_uiState.value.language, _uiState.value.rememberLanguage)
        }
    }

    fun openLanguageSelector() {
        _uiState.update { it.copy(currentScreen = AppScreen.LANGUAGE) }
    }

    // --- Local Key License ---

    fun clearKeyError() {
        _uiState.update { it.copy(keyError = false) }
    }

    fun verifyAndUnlock(inputKey: String) {
        val normalized = inputKey.trim()
        if (normalized == DEFAULT_LOCAL_KEY) {
            playFeedback(true)
            _uiState.update {
                it.copy(
                    savedKey = normalized,
                    isUnlocked = true,
                    keyError = false,
                    currentScreen = AppScreen.MAIN_PANEL
                )
            }
            viewModelScope.launch {
                repo.saveLicense(normalized, true)
            }
        } else {
            playFeedback(false)
            _uiState.update { it.copy(keyError = true) }
        }
    }

    fun lockKeySession() {
        playFeedback(false)
        _uiState.update {
            it.copy(
                isUnlocked = false,
                currentScreen = AppScreen.KEY_ACCESS
            )
        }
        viewModelScope.launch {
            repo.saveLicense(_uiState.value.savedKey, false)
        }
    }

    // --- Navigation ---

    fun selectTab(tab: MainTab) {
        if (_uiState.value.currentTab != tab) {
            _uiState.update { it.copy(currentTab = tab) }
        }
    }

    fun handleBack(): Boolean {
        val s = _uiState.value
        return when (s.currentScreen) {
            AppScreen.MAIN_PANEL -> {
                if (s.currentTab != MainTab.HOME) {
                    _uiState.update { it.copy(currentTab = MainTab.HOME) }
                    true
                } else {
                    false
                }
            }
            AppScreen.KEY_ACCESS -> {
                _uiState.update { it.copy(currentScreen = AppScreen.LANGUAGE) }
                true
            }
            AppScreen.LANGUAGE -> {
                if (s.isUnlocked) {
                    _uiState.update { it.copy(currentScreen = AppScreen.MAIN_PANEL) }
                    true
                } else {
                    false
                }
            }
        }
    }

    // --- Home Panel Controls ---

    fun activatePanel() {
        playFeedback(true)
        _uiState.update { it.copy(panelActive = true) }
        viewModelScope.launch { repo.savePanelActive(true) }
        if (PermissionHelper.hasOverlayPermission(getApplication())) {
            OverlayControlService.start(getApplication())
        }
        refreshPermissions()
    }

    fun deactivatePanel() {
        playFeedback(false)
        _uiState.update { it.copy(panelActive = false) }
        viewModelScope.launch { repo.savePanelActive(false) }
        OverlayControlService.stop(getApplication())
        refreshPermissions()
    }

    fun runDemoInject(successLabel: String) {
        val now = System.currentTimeMillis()
        playFeedback(true)
        _uiState.update {
            it.copy(
                panelActive = true,
                demoInjected = true,
                lastInjectTimestamp = now,
                statusLog = successLabel
            )
        }
        viewModelScope.launch {
            repo.savePanelActive(true)
            repo.saveDemoInjected(true, now)
        }
        pushStateToOverlay()
    }

    fun setRunInBackground(enabled: Boolean) {
        _uiState.update { it.copy(runInBackground = enabled) }
        viewModelScope.launch { repo.saveRunInBackground(enabled) }
    }

    fun setHideMatchBanner(enabled: Boolean) {
        _uiState.update { it.copy(hideMatchBanner = enabled) }
        viewModelScope.launch { repo.saveHideMatchBanner(enabled) }
    }

    // --- Cheats Demo Modules ---

    fun toggleCheat(id: CheatModuleId) {
        val current = _uiState.value
        val turningOn = id !in current.activeCheats
        val nextCheats = if (turningOn) current.activeCheats + id else current.activeCheats - id
        val linkedButtonId = when (id) {
            CheatModuleId.FREEZE_TIME -> "btn_freeze"
            CheatModuleId.GHOST_MOVE -> "btn_ghost"
            CheatModuleId.TELEPORT -> "btn_teleport"
            else -> null
        }
        val nextButtons = if (linkedButtonId != null) {
            current.floatingButtons.map {
                if (it.id == linkedButtonId) it.copy(isActive = turningOn) else it
            }
        } else {
            current.floatingButtons
        }
        playFeedback(turningOn)
        _uiState.update {
            it.copy(
                activeCheats = nextCheats,
                floatingButtons = nextButtons
            )
        }
        viewModelScope.launch {
            repo.saveActiveCheats(nextCheats)
            if (linkedButtonId != null) repo.saveFloatingButtons(nextButtons)
        }
        pushStateToOverlay()
    }

    // --- Floating Buttons Lab ---

    fun selectFloatingButton(id: String) {
        _uiState.update { it.copy(selectedFloatingButtonId = id) }
    }

    fun updateSelectedButton(transform: (FloatingButtonConfig) -> FloatingButtonConfig) {
        val s = _uiState.value
        val next = s.floatingButtons.map { btn ->
            if (btn.id == s.selectedFloatingButtonId) transform(btn) else btn
        }
        _uiState.update { it.copy(floatingButtons = next) }
        pushStateToOverlay()
        viewModelScope.launch { repo.saveFloatingButtons(next) }
    }

    fun addFloatingButton(labelPrefix: String) {
        val s = _uiState.value
        val nextIndex = s.floatingButtons.size + 1
        val newBtn = FloatingButtonConfig(
            id = "btn_custom_${System.currentTimeMillis()}",
            label = "$labelPrefix $nextIndex",
            visible = true,
            isActive = false,
            sizeDp = 60f,
            opacity = 0.95f,
            colorRgb = listOf(0x00E5FF, 0x9C6BFF, 0x1EE6B5, 0xFF5CB8)[nextIndex % 4],
            colorMode = ColorStyleMode.ANIMATED_RGB,
            shape = FloatingShape.CIRCLE,
            icon = FloatingIconType.BOLT,
            posX = 160 + (nextIndex % 3) * 44,
            posY = 260 + (nextIndex % 4) * 90,
            isCustom = true
        )
        val next = s.floatingButtons + newBtn
        playFeedback(true)
        _uiState.update {
            it.copy(
                floatingButtons = next,
                selectedFloatingButtonId = newBtn.id
            )
        }
        pushStateToOverlay()
        viewModelScope.launch { repo.saveFloatingButtons(next) }
    }

    fun deleteSelectedFloatingButton() {
        val s = _uiState.value
        if (s.floatingButtons.size <= 1) return
        val target = s.floatingButtons.firstOrNull { it.id == s.selectedFloatingButtonId } ?: return
        val next = s.floatingButtons.filterNot { it.id == target.id }
        playFeedback(false)
        _uiState.update {
            it.copy(
                floatingButtons = next,
                selectedFloatingButtonId = next.first().id
            )
        }
        pushStateToOverlay()
        viewModelScope.launch { repo.saveFloatingButtons(next) }
    }

    fun restoreDefaultFloatingButtons() {
        val defaults = defaultFloatingButtons()
        playFeedback(true)
        _uiState.update {
            it.copy(
                floatingButtons = defaults,
                selectedFloatingButtonId = defaults.first().id
            )
        }
        pushStateToOverlay()
        viewModelScope.launch { repo.saveFloatingButtons(defaults) }
    }

    fun startOverlayService() {
        val ctx = getApplication<Application>()
        if (PermissionHelper.hasOverlayPermission(ctx)) {
            pushStateToOverlay()
            OverlayControlService.start(ctx)
            playFeedback(true)
            refreshPermissions()
        } else {
            PermissionHelper.openOverlaySettings(ctx)
        }
    }

    fun stopOverlayService() {
        OverlayControlService.stop(getApplication())
        playFeedback(false)
        refreshPermissions()
    }

    // --- Settings ---

    fun setDarkTheme(enabled: Boolean) {
        _uiState.update { it.copy(darkTheme = enabled) }
        viewModelScope.launch { repo.saveDarkTheme(enabled) }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(animationsEnabled = enabled) }
        pushStateToOverlay()
        viewModelScope.launch { repo.saveAnimations(enabled) }
    }

    fun setSoundsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(soundsEnabled = enabled) }
        pushStateToOverlay()
        viewModelScope.launch { repo.saveSounds(enabled) }
    }

    fun setEffectIntensity(value: Float) {
        _uiState.update { it.copy(effectIntensity = value) }
        viewModelScope.launch { repo.saveEffectIntensity(value) }
    }

    fun selectSfxOn(preset: SfxPreset) {
        _uiState.update { it.copy(sfxOnPreset = preset) }
        SfxPlayer.play(preset)
        pushStateToOverlay()
        viewModelScope.launch { repo.saveSfxOn(preset) }
    }

    fun selectSfxOff(preset: SfxPreset) {
        _uiState.update { it.copy(sfxOffPreset = preset) }
        SfxPlayer.play(preset)
        pushStateToOverlay()
        viewModelScope.launch { repo.saveSfxOff(preset) }
    }

    fun previewSfx(preset: SfxPreset) {
        SfxPlayer.play(preset)
    }

    fun resetConfiguration() {
        playFeedback(false)
        val defaults = defaultFloatingButtons()
        OverlayControlService.stop(getApplication())
        _uiState.update { state ->
            state.copy(
                panelActive = false,
                demoInjected = false,
                lastInjectTimestamp = 0L,
                runInBackground = true,
                hideMatchBanner = false,
                darkTheme = true,
                animationsEnabled = true,
                soundsEnabled = true,
                effectIntensity = 0.78f,
                sfxOnPreset = SfxPreset.FREEZE_CHIME,
                sfxOffPreset = SfxPreset.BEEP_OFF,
                activeCheats = emptySet(),
                floatingButtons = defaults,
                selectedFloatingButtonId = defaults.first().id,
                statusLog = ""
            )
        }
        pushStateToOverlay()
        viewModelScope.launch {
            repo.resetAllKeepingLanguageAndKey()
        }
    }
}
