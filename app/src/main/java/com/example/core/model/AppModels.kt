package com.example.core.model

enum class AppLanguage(val code: String, val label: String) {
    ES("es", "ESPAÑOL"),
    EN("en", "ENGLISH");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ES
    }
}

enum class AppScreen {
    LANGUAGE,
    KEY_ACCESS,
    MAIN_PANEL
}

enum class MainTab {
    HOME,
    CHEATS,
    FLOATING,
    PROTECTION,
    SETTINGS
}

enum class FloatingShape(val id: String) {
    CIRCLE("circle"),
    SQUARE("square"),
    CUSTOM("custom");

    companion object {
        fun fromId(id: String?): FloatingShape =
            entries.firstOrNull { it.id == id } ?: CIRCLE
    }
}

enum class FloatingIconType(val id: String) {
    FREEZE("freeze"),
    GHOST("ghost"),
    TELEPORT("teleport"),
    BOLT("bolt"),
    SHIELD("shield"),
    TARGET("target"),
    TIMER("timer"),
    EYE("eye");

    companion object {
        fun fromId(id: String?): FloatingIconType =
            entries.firstOrNull { it.id == id } ?: BOLT
    }
}

enum class ColorStyleMode(val id: String) {
    ANIMATED_RGB("rgb"),
    STATIC_IRIDESCENT("static");

    companion object {
        fun fromId(id: String?): ColorStyleMode =
            entries.firstOrNull { it.id == id } ?: ANIMATED_RGB
    }
}

enum class CheatModuleId(val id: String) {
    FAKE_LAG("fake_lag"),
    TELEPORT("teleport"),
    ESP("esp"),
    ANTI_BAN("anti_ban"),
    ANTI_BLACKLIST("anti_blacklist"),
    GHOST_MOVE("ghost_move"),
    FREEZE_TIME("freeze_time");

    companion object {
        fun fromId(id: String?): CheatModuleId? =
            entries.firstOrNull { it.id == id }
    }
}

enum class SfxPreset(val id: String, val code: String, val titleEs: String, val titleEn: String) {
    BEEP_ON("beep_on", "SFX 01", "BEEP ON", "BEEP ON"),
    BEEP_OFF("beep_off", "SFX 02", "BEEP OFF", "BEEP OFF"),
    BUBBLE("bubble", "SFX 03", "BURBUJA", "BUBBLE"),
    CYBER_PULSE("cyber_pulse", "SFX 04", "PULSO CYBER", "CYBER PULSE"),
    LASER_PING("laser_ping", "SFX 05", "PING LÁSER", "LASER PING"),
    RELOAD_CLICK("reload_click", "SFX 06", "CLICK TÁCTICO", "TACTICAL CLICK"),
    CLASSIC_BEEP("classic_beep", "SFX 07", "BEEP CLÁSICO", "CLASSIC BEEP"),
    SOFT_UI("soft_ui", "SFX 08", "UI SUAVE", "SOFT UI"),
    SUCCESS("success", "SFX 09", "ÉXITO", "SUCCESS"),
    CONFIRM("confirm", "SFX 10", "CONFIRMAR", "CONFIRM"),
    FUTURE_CLICK("future_click", "SFX 11", "CLICK FUTURO", "FUTURE CLICK"),
    FREEZE_CHIME("freeze_chime", "SFX 12", "FREEZE BEEP", "FREEZE BEEP");

    companion object {
        fun fromId(id: String?): SfxPreset =
            entries.firstOrNull { it.id == id } ?: FREEZE_CHIME
    }
}

data class FloatingButtonConfig(
    val id: String,
    val label: String,
    val visible: Boolean = true,
    val isActive: Boolean = false,
    val sizeDp: Float = 64f,
    val opacity: Float = 0.96f,
    val colorRgb: Int = 0x00E5FF,
    val colorMode: ColorStyleMode = ColorStyleMode.ANIMATED_RGB,
    val shape: FloatingShape = FloatingShape.CIRCLE,
    val icon: FloatingIconType = FloatingIconType.FREEZE,
    val posX: Int = 40,
    val posY: Int = 260,
    val isCustom: Boolean = false
)

data class PermissionStatus(
    val overlayGranted: Boolean = false,
    val notificationsGranted: Boolean = false,
    val serviceRunning: Boolean = false
) {
    val grantedCount: Int
        get() = (if (overlayGranted) 1 else 0) +
            (if (notificationsGranted) 1 else 0) +
            (if (serviceRunning) 1 else 0)
}

data class MainUiState(
    val isLoading: Boolean = true,
    val currentScreen: AppScreen = AppScreen.LANGUAGE,
    val currentTab: MainTab = MainTab.HOME,
    val language: AppLanguage = AppLanguage.ES,
    val rememberLanguage: Boolean = false,
    val savedKey: String = "",
    val isUnlocked: Boolean = false,
    val keyError: Boolean = false,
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
    val floatingButtons: List<FloatingButtonConfig> = defaultFloatingButtons(),
    val selectedFloatingButtonId: String = "btn_freeze",
    val permissions: PermissionStatus = PermissionStatus(),
    val statusLog: String = ""
)

fun defaultFloatingButtons(): List<FloatingButtonConfig> = listOf(
    FloatingButtonConfig(
        id = "btn_freeze",
        label = "FREEZE",
        visible = true,
        isActive = false,
        sizeDp = 64f,
        opacity = 1.0f,
        colorRgb = 0x1EE6B5,
        colorMode = ColorStyleMode.ANIMATED_RGB,
        shape = FloatingShape.CIRCLE,
        icon = FloatingIconType.FREEZE,
        posX = 36,
        posY = 260,
        isCustom = false
    ),
    FloatingButtonConfig(
        id = "btn_ghost",
        label = "GHOST",
        visible = true,
        isActive = false,
        sizeDp = 64f,
        opacity = 1.0f,
        colorRgb = 0x9C6BFF,
        colorMode = ColorStyleMode.STATIC_IRIDESCENT,
        shape = FloatingShape.SQUARE,
        icon = FloatingIconType.GHOST,
        posX = 36,
        posY = 440,
        isCustom = false
    ),
    FloatingButtonConfig(
        id = "btn_teleport",
        label = "TELEPORT",
        visible = true,
        isActive = false,
        sizeDp = 64f,
        opacity = 1.0f,
        colorRgb = 0x00E5FF,
        colorMode = ColorStyleMode.ANIMATED_RGB,
        shape = FloatingShape.CUSTOM,
        icon = FloatingIconType.TELEPORT,
        posX = 36,
        posY = 620,
        isCustom = false
    )
)
