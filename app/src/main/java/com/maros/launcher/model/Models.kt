package com.maros.launcher.model

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color

enum class BuiltInApp(val id: String, val label: String) {
    SETTINGS("mar.settings", "Settings"),
    CALCULATOR("mar.calculator", "Calculator"),
    NOTES("mar.notes", "Notes"),
    CLOCK("mar.clock", "Clock"),
    MESSAGES("mar.messages", "Messages"),
    SAFARI("mar.safari", "Safari"),
    CAMERA("mar.camera", "Camera");

    companion object {
        fun fromId(id: String): BuiltInApp? = entries.firstOrNull { it.id == id }
    }
}

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val icon: Bitmap?
) {
    val key: String get() = "$packageName/$activityName"
}

enum class AppCategory(val title: String) {
    MAR_SUITE("Mar Suite"),
    COMMUNICATION("Social & Comms"),
    MEDIA("Media & Photo"),
    PRODUCTIVITY("Productivity"),
    UTILITIES("Tools & Utilities"),
    GAMES("Games"),
    OTHER("Other Apps")
}

enum class ThemeMode(val label: String) {
    AUTO("Match Wallpaper"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class IconStyle(val label: String) {
    MAR_GLASS("Mar Glass"),
    VIBRANT("Vibrant"),
    MONO("Minimal Mono")
}

enum class AccentPreset(val id: String, val label: String, val color: Color) {
    AZURE("azure", "Ice Azure", Color(0xFF3A8DFF)),
    OASIS("oasis", "Oasis Teal", Color(0xFF14B8A6)),
    AMBER("amber", "Atlas Amber", Color(0xFFF59E0B)),
    CORAL("coral", "Sand Coral", Color(0xFFE8635A)),
    GRAPHITE("graphite", "Titanium", Color(0xFF8E9AAF));

    companion object {
        fun fromId(id: String): AccentPreset = entries.firstOrNull { it.id == id } ?: OASIS
    }
}

enum class WallpaperPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val isLight: Boolean
) {
    OASIS("oasis", "Oasis Glass", "Deep slate & oceanic silk", false),
    DUSK("dusk", "Atlas Dusk", "Amber horizon & twilight", false),
    ARCTIC("arctic", "Pearl Mist", "Bright frosted ribbons", true),
    GRAPHITE("graphite", "Titanium Arc", "Smoked glass & steel", false),
    SYSTEM("system", "Device Wallpaper", "Use Android system background", false);

    companion object {
        fun fromId(id: String): WallpaperPreset = entries.firstOrNull { it.id == id } ?: OASIS
    }
}

enum class GridPreset(val id: String, val label: String, val columns: Int, val rows: Int) {
    GRID_4X5("4x5", "4 × 5  Classic", 4, 5),
    GRID_4X6("4x6", "4 × 6  Roomy", 4, 6),
    GRID_5X6("5x6", "5 × 6  Compact", 5, 6);

    companion object {
        fun fromId(id: String): GridPreset = entries.firstOrNull { it.id == id } ?: GRID_4X5
    }
}

data class LauncherSettings(
    val wallpaper: WallpaperPreset = WallpaperPreset.OASIS,
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val accent: AccentPreset = AccentPreset.OASIS,
    val iconStyle: IconStyle = IconStyle.MAR_GLASS,
    val grid: GridPreset = GridPreset.GRID_4X5,
    val showLabels: Boolean = true,
    val showDynamicPill: Boolean = true,
    val dockGlassAlpha: Float = 0.28f,
    val dockIds: List<String> = listOf(
        BuiltInApp.MESSAGES.id,
        BuiltInApp.SAFARI.id,
        BuiltInApp.CAMERA.id,
        BuiltInApp.SETTINGS.id
    ),
    val customOrder: List<String> = emptyList()
)

data class NoteItem(
    val id: String,
    val title: String,
    val body: String,
    val updatedAt: Long,
    val isPinned: Boolean = false,
    val tagColor: String = "oasis"
)

data class AlarmItem(
    val id: String,
    val hour: Int,
    val minute: Int,
    val label: String,
    val enabled: Boolean = true,
    val repeatDays: Set<Int> = emptySet() // 1=Mon .. 7=Sun
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromMe: Boolean,
    val timestamp: Long,
    val reaction: String? = null
)

data class ChatThread(
    val id: String,
    val contactName: String,
    val handle: String,
    val avatarTag: String,
    val unread: Int,
    val isAssistant: Boolean = false,
    val messages: List<ChatMessage>
)

data class BookmarkItem(
    val title: String,
    val url: String,
    val shortCode: String,
    val accentHex: Long
)

data class CalcHistoryItem(
    val expression: String,
    val result: String,
    val timestamp: Long
)

data class ActiveTimerState(
    val running: Boolean = false,
    val totalSeconds: Int = 300,
    val remainingSeconds: Int = 300
)

data class DeviceTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val wifiConnected: Boolean = false,
    val mobileConnected: Boolean = false,
    val ramUsedGb: Float = 0f,
    val ramTotalGb: Float = 0f,
    val storageUsedGb: Float = 0f,
    val storageTotalGb: Float = 0f,
    val volumePercent: Float = 0.6f,
    val isFlashlightOn: Boolean = false
)
