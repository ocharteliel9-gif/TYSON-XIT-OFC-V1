package com.example.overlay

import com.example.core.model.FloatingButtonConfig
import com.example.core.model.SfxPreset
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface OverlayEvent {
    data class PositionChanged(val id: String, val x: Int, val y: Int) : OverlayEvent
    data class ButtonToggled(val id: String, val isActive: Boolean) : OverlayEvent
}

object OverlayStateBus {
    private val _isServiceRunning = MutableStateFlow(false)
    val isServiceRunning: StateFlow<Boolean> = _isServiceRunning.asStateFlow()

    private val _buttons = MutableStateFlow<List<FloatingButtonConfig>>(emptyList())
    val buttons: StateFlow<List<FloatingButtonConfig>> = _buttons.asStateFlow()

    private val _soundsEnabled = MutableStateFlow(true)
    val soundsEnabled: StateFlow<Boolean> = _soundsEnabled.asStateFlow()

    private val _animationsEnabled = MutableStateFlow(true)
    val animationsEnabled: StateFlow<Boolean> = _animationsEnabled.asStateFlow()

    private val _sfxOn = MutableStateFlow(SfxPreset.FREEZE_CHIME)
    val sfxOn: StateFlow<SfxPreset> = _sfxOn.asStateFlow()

    private val _sfxOff = MutableStateFlow(SfxPreset.BEEP_OFF)
    val sfxOff: StateFlow<SfxPreset> = _sfxOff.asStateFlow()

    private val _events = MutableSharedFlow<OverlayEvent>(extraBufferCapacity = 32)
    val events: SharedFlow<OverlayEvent> = _events.asSharedFlow()

    fun setServiceRunning(running: Boolean) {
        _isServiceRunning.value = running
    }

    fun pushButtons(list: List<FloatingButtonConfig>) {
        _buttons.value = list
    }

    fun pushFeedbackSettings(
        soundsEnabled: Boolean,
        animationsEnabled: Boolean,
        sfxOn: SfxPreset,
        sfxOff: SfxPreset
    ) {
        _soundsEnabled.value = soundsEnabled
        _animationsEnabled.value = animationsEnabled
        _sfxOn.value = sfxOn
        _sfxOff.value = sfxOff
    }

    fun emitPosition(id: String, x: Int, y: Int) {
        _events.tryEmit(OverlayEvent.PositionChanged(id, x, y))
    }

    fun emitToggle(id: String, isActive: Boolean) {
        _events.tryEmit(OverlayEvent.ButtonToggled(id, isActive))
    }
}
