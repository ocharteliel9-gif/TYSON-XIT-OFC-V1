package com.example.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.AppLanguage
import com.example.core.model.CheatModuleId
import com.example.core.model.ColorStyleMode
import com.example.core.model.FloatingButtonConfig
import com.example.core.model.FloatingIconType
import com.example.core.model.FloatingShape
import com.example.core.model.SfxPreset
import com.example.core.model.defaultFloatingButtons
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tysonDataStore: DataStore<Preferences> by preferencesDataStore(name = "tyson_xit_prefs")

data class StoredSnapshot(
    val language: AppLanguage = AppLanguage.ES,
    val rememberLanguage: Boolean = false,
    val savedKey: String = "",
    val isUnlocked: Boolean = false,
    val panelActive: Boolean = false,
    val demoInjected: Boolean = false,
    val lastInjectTimestamp: Long = 0L,
    val runInBackground: Boolean = true,
    val hideMatchBanner: Boolean = false,
    val darkTheme: Boolean = true,
    val animationsEnabled: Boolean = true,
    val soundsEnabled: Boolean = true,
    val effectIntensity: Float = 0.78f,
    val sfxOnPreset: SfxPreset = SfxPreset.FREEZE_CHIME,
    val sfxOffPreset: SfxPreset = SfxPreset.BEEP_OFF,
    val activeCheats: Set<CheatModuleId> = emptySet(),
    val floatingButtons: List<FloatingButtonConfig> = defaultFloatingButtons()
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val REMEMBER_LANGUAGE = booleanPreferencesKey("remember_language")
        val SAVED_KEY = stringPreferencesKey("saved_key")
        val IS_UNLOCKED = booleanPreferencesKey("is_unlocked")
        val PANEL_ACTIVE = booleanPreferencesKey("panel_active")
        val DEMO_INJECTED = booleanPreferencesKey("demo_injected")
        val LAST_INJECT_TS = longPreferencesKey("last_inject_ts")
        val RUN_IN_BG = booleanPreferencesKey("run_in_bg")
        val HIDE_BANNER = booleanPreferencesKey("hide_banner")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val ANIMATIONS = booleanPreferencesKey("animations")
        val SOUNDS = booleanPreferencesKey("sounds")
        val EFFECT_INTENSITY = floatPreferencesKey("effect_intensity")
        val SFX_ON = stringPreferencesKey("sfx_on")
        val SFX_OFF = stringPreferencesKey("sfx_off")
        val ACTIVE_CHEATS = stringSetPreferencesKey("active_cheats")
        val FLOATING_BUTTONS = stringPreferencesKey("floating_buttons_v1")
    }

    val snapshotFlow: Flow<StoredSnapshot> = context.tysonDataStore.data.map { prefs ->
        StoredSnapshot(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            rememberLanguage = prefs[Keys.REMEMBER_LANGUAGE] ?: false,
            savedKey = prefs[Keys.SAVED_KEY] ?: "",
            isUnlocked = prefs[Keys.IS_UNLOCKED] ?: false,
            panelActive = prefs[Keys.PANEL_ACTIVE] ?: false,
            demoInjected = prefs[Keys.DEMO_INJECTED] ?: false,
            lastInjectTimestamp = prefs[Keys.LAST_INJECT_TS] ?: 0L,
            runInBackground = prefs[Keys.RUN_IN_BG] ?: true,
            hideMatchBanner = prefs[Keys.HIDE_BANNER] ?: false,
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS] ?: true,
            soundsEnabled = prefs[Keys.SOUNDS] ?: true,
            effectIntensity = prefs[Keys.EFFECT_INTENSITY] ?: 0.78f,
            sfxOnPreset = SfxPreset.fromId(prefs[Keys.SFX_ON]),
            sfxOffPreset = SfxPreset.fromId(prefs[Keys.SFX_OFF]),
            activeCheats = (prefs[Keys.ACTIVE_CHEATS] ?: emptySet())
                .mapNotNull { CheatModuleId.fromId(it) }
                .toSet(),
            floatingButtons = decodeButtons(prefs[Keys.FLOATING_BUTTONS])
        )
    }

    suspend fun saveLanguage(language: AppLanguage, remember: Boolean) {
        context.tysonDataStore.edit {
            it[Keys.LANGUAGE] = language.code
            it[Keys.REMEMBER_LANGUAGE] = remember
        }
    }

    suspend fun saveLicense(key: String, unlocked: Boolean) {
        context.tysonDataStore.edit {
            it[Keys.SAVED_KEY] = key
            it[Keys.IS_UNLOCKED] = unlocked
        }
    }

    suspend fun savePanelActive(active: Boolean) {
        context.tysonDataStore.edit { it[Keys.PANEL_ACTIVE] = active }
    }

    suspend fun saveDemoInjected(injected: Boolean, timestamp: Long) {
        context.tysonDataStore.edit {
            it[Keys.DEMO_INJECTED] = injected
            it[Keys.LAST_INJECT_TS] = timestamp
        }
    }

    suspend fun saveRunInBackground(value: Boolean) {
        context.tysonDataStore.edit { it[Keys.RUN_IN_BG] = value }
    }

    suspend fun saveHideMatchBanner(value: Boolean) {
        context.tysonDataStore.edit { it[Keys.HIDE_BANNER] = value }
    }

    suspend fun saveDarkTheme(value: Boolean) {
        context.tysonDataStore.edit { it[Keys.DARK_THEME] = value }
    }

    suspend fun saveAnimations(value: Boolean) {
        context.tysonDataStore.edit { it[Keys.ANIMATIONS] = value }
    }

    suspend fun saveSounds(value: Boolean) {
        context.tysonDataStore.edit { it[Keys.SOUNDS] = value }
    }

    suspend fun saveEffectIntensity(value: Float) {
        context.tysonDataStore.edit { it[Keys.EFFECT_INTENSITY] = value.coerceIn(0.1f, 1.0f) }
    }

    suspend fun saveSfxOn(preset: SfxPreset) {
        context.tysonDataStore.edit { it[Keys.SFX_ON] = preset.id }
    }

    suspend fun saveSfxOff(preset: SfxPreset) {
        context.tysonDataStore.edit { it[Keys.SFX_OFF] = preset.id }
    }

    suspend fun saveActiveCheats(cheats: Set<CheatModuleId>) {
        context.tysonDataStore.edit {
            it[Keys.ACTIVE_CHEATS] = cheats.map { c -> c.id }.toSet()
        }
    }

    suspend fun saveFloatingButtons(buttons: List<FloatingButtonConfig>) {
        context.tysonDataStore.edit {
            it[Keys.FLOATING_BUTTONS] = encodeButtons(buttons)
        }
    }

    suspend fun resetAllKeepingLanguageAndKey() {
        context.tysonDataStore.edit { prefs ->
            val lang = prefs[Keys.LANGUAGE]
            val remember = prefs[Keys.REMEMBER_LANGUAGE]
            val savedKey = prefs[Keys.SAVED_KEY]
            val unlocked = prefs[Keys.IS_UNLOCKED]
            prefs.clear()
            if (lang != null) prefs[Keys.LANGUAGE] = lang
            if (remember != null) prefs[Keys.REMEMBER_LANGUAGE] = remember
            if (savedKey != null) prefs[Keys.SAVED_KEY] = savedKey
            if (unlocked != null) prefs[Keys.IS_UNLOCKED] = unlocked
            prefs[Keys.FLOATING_BUTTONS] = encodeButtons(defaultFloatingButtons())
        }
    }

    private fun encodeButtons(buttons: List<FloatingButtonConfig>): String {
        return buttons.joinToString(separator = "\n") { btn ->
            val safeLabel = btn.label.replace("|", "").replace("\n", "")
            listOf(
                btn.id,
                safeLabel,
                btn.visible,
                btn.isActive,
                btn.sizeDp,
                btn.opacity,
                btn.colorRgb,
                btn.colorMode.id,
                btn.shape.id,
                btn.icon.id,
                btn.posX,
                btn.posY,
                btn.isCustom
            ).joinToString("|")
        }
    }

    private fun decodeButtons(raw: String?): List<FloatingButtonConfig> {
        if (raw.isNullOrBlank()) return defaultFloatingButtons()
        val parsed = raw.lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size < 13) return@mapNotNull null
                runCatching {
                    FloatingButtonConfig(
                        id = parts[0],
                        label = parts[1],
                        visible = parts[2].toBooleanStrictOrNull() ?: true,
                        isActive = parts[3].toBooleanStrictOrNull() ?: false,
                        sizeDp = parts[4].toFloatOrNull() ?: 64f,
                        opacity = parts[5].toFloatOrNull() ?: 1f,
                        colorRgb = parts[6].toIntOrNull() ?: 0x00E5FF,
                        colorMode = ColorStyleMode.fromId(parts[7]),
                        shape = FloatingShape.fromId(parts[8]),
                        icon = FloatingIconType.fromId(parts[9]),
                        posX = parts[10].toIntOrNull() ?: 36,
                        posY = parts[11].toIntOrNull() ?: 260,
                        isCustom = parts[12].toBooleanStrictOrNull() ?: false
                    )
                }.getOrNull()
            }
            .toList()
        return parsed.ifEmpty { defaultFloatingButtons() }
    }
}
