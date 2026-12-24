package com.glasslauncher.data.model

import android.content.ComponentName
import android.graphics.drawable.Drawable
import android.os.UserHandle
import kotlinx.serialization.Serializable

data class AppInfo(
    val id: String,
    val label: String,
    val packageName: String,
    val className: String,
    val componentName: ComponentName,
    val userHandle: UserHandle,
    val userSerialNumber: Long,
    val isWorkProfile: Boolean,
    val installTimeMillis: Long,
    val usageTimeMillis: Long = 0L,
    val icon: Drawable? = null
)

data class AppShortcutInfo(
    val id: String,
    val packageName: String,
    val shortLabel: String,
    val longLabel: String,
    val userHandle: UserHandle
)

@Serializable
data class HomePlacement(
    val appId: String,
    val page: Int,
    val row: Int,
    val column: Int
)

@Serializable
enum class FolderShape { ROUNDED, CIRCLE, SQUIRCLE, PILL }

@Serializable
data class AppFolder(
    val id: String,
    val name: String,
    val appIds: List<String>,
    val colorArgb: Long = 0x552A3A50,
    val shape: FolderShape = FolderShape.ROUNDED,
    val page: Int = 0,
    val row: Int = 0,
    val column: Int = 0
)

@Serializable
data class DrawerTab(
    val id: String,
    val title: String,
    val appIds: Set<String> = emptySet(),
    val isBuiltIn: Boolean = false
)

@Serializable
enum class DrawerSort { NAME, USAGE, INSTALL_DATE }

@Serializable
enum class GestureTrigger(val label: String) {
    SWIPE_UP("Swipe up"),
    SWIPE_DOWN("Swipe down"),
    SWIPE_LEFT("Swipe left"),
    SWIPE_RIGHT("Swipe right"),
    DOUBLE_TAP("Double tap"),
    TWO_FINGER_SWIPE_UP("Two-finger swipe up"),
    PINCH_IN("Pinch in")
}

@Serializable
enum class GestureAction(val label: String) {
    NONE("None"),
    OPEN_DRAWER("Open app drawer"),
    OPEN_SEARCH("Open search"),
    OPEN_SETTINGS("Launcher settings"),
    TOGGLE_ONE_HAND("Toggle one-hand mode"),
    TOGGLE_FOCUS("Toggle focus mode"),
    LOCK_SCREEN_HINT("Open system settings"),
    EXPAND_NOTIFICATIONS("Expand notifications"),
    OPEN_GESTURE_PAD("Draw letter to launch")
}

@Serializable
enum class GlassStyle(val label: String) {
    CLEAR("Clear"),
    FROSTED("Frosted"),
    TINTED("Tinted"),
    DARK("Dark")
}

@Serializable
enum class ThemeMode(val label: String) { LIGHT("Light"), DARK("Dark"), AUTO("Auto") }

@Serializable
enum class ClockStyle(val label: String) { MINIMAL("Minimal"), STACKED("Stacked"), ANALOG("Analog"), WORD("Word") }

@Serializable
enum class IconShape(val label: String) { ROUNDED("Rounded"), CIRCLE("Circle"), SQUIRCLE("Squircle"), TEARDROP("Teardrop") }

@Serializable
enum class MotionStyle(val label: String) { SPRING("Spring"), SMOOTH("Smooth"), CRISP("Crisp") }

@Serializable
enum class HomeProfileType(val label: String) { MORNING("Morning"), WORK("Work"), NIGHT("Night") }

@Serializable
enum class GlassWidgetType(val label: String) {
    GLANCE("Glance Card"),
    MUSIC("Music"),
    FOCUS_TIMER("Focus Timer"),
    QUICK_TOGGLES("Quick Toggles"),
    TODO("Notes & To-Do"),
    COUNTDOWN("Countdown"),
    STEPS("Steps"),
    SCREEN_TIME("Screen Time")
}

@Serializable
data class PlacedWidget(
    val id: String,
    val type: GlassWidgetType,
    val widthFraction: Float = 1f,
    val heightDp: Int = 116
)

@Serializable
data class TodoItem(
    val id: String,
    val text: String,
    val done: Boolean = false
)

@Serializable
data class CountdownItem(
    val id: String,
    val title: String,
    val targetEpochMillis: Long
)

@Serializable
data class GlassSettings(
    val style: GlassStyle = GlassStyle.FROSTED,
    val blurStrength: Float = 0.65f,
    val opacity: Float = 0.28f,
    val borderWidthDp: Float = 1f,
    val shadowDp: Float = 10f,
    val livingGlassTilt: Boolean = true,
    val calmFade: Boolean = false,
    val peekFolders: Boolean = true,
    val orbitDock: Boolean = true,
    val glassLens: Boolean = true
)

@Serializable
data class LookProfile(
    val name: String,
    val glass: GlassSettings = GlassSettings(),
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val useWallpaperAccent: Boolean = true,
    val manualAccentArgb: Long = 0xFF8EC5FF,
    val amoledDark: Boolean = false,
    val clockStyle: ClockStyle = ClockStyle.MINIMAL,
    val iconShape: IconShape = IconShape.ROUNDED,
    val cornerRadiusDp: Int = 26,
    val sideMarginDp: Int = 18,
    val dockWidthFraction: Float = 1f,
    val searchWidthFraction: Float = 1f
)

@Serializable
data class FocusModeState(
    val enabled: Boolean = false,
    val endTimeMillis: Long = 0L,
    val distractingAppIds: Set<String> = emptySet()
)

@Serializable
data class LauncherPrefs(
    val columns: Int = 4,
    val rows: Int = 5,
    val dockSize: Int = 5,
    val pageCount: Int = 2,
    val showLabels: Boolean = true,
    val hideStatusBar: Boolean = false,
    val highContrast: Boolean = false,
    val iconSizeDp: Int = 54,
    val gridSpacingDp: Int = 8,
    val sideMarginDp: Int = 18,
    val dockWidthFraction: Float = 1f,
    val searchWidthFraction: Float = 1f,
    val cornerRadiusDp: Int = 26,
    val textScale: Float = 1f,
    val boldText: Boolean = false,
    val drawerSort: DrawerSort = DrawerSort.NAME,
    val hiddenAppIds: Set<String> = emptySet(),
    val lockHiddenAppsWithBiometric: Boolean = true,
    val dockAppIds: List<String> = emptyList(),
    val homePlacements: List<HomePlacement> = emptyList(),
    val folders: List<AppFolder> = emptyList(),
    val drawerTabs: List<DrawerTab> = emptyList(),
    val customAppLabels: Map<String, String> = emptyMap(),
    val gestures: Map<GestureTrigger, GestureAction> = defaultGestures(),
    val letterShortcuts: Map<String, String> = emptyMap(),
    val glass: GlassSettings = GlassSettings(),
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val useWallpaperAccent: Boolean = true,
    val manualAccentArgb: Long = 0xFF8EC5FF,
    val amoledDark: Boolean = false,
    val clockStyle: ClockStyle = ClockStyle.MINIMAL,
    val iconShape: IconShape = IconShape.ROUNDED,
    val motionStyle: MotionStyle = MotionStyle.SPRING,
    val reduceMotion: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val oneHandMode: Boolean = false,
    val activeProfile: HomeProfileType = HomeProfileType.MORNING,
    val focusMode: FocusModeState = FocusModeState(),
    val weatherEnabled: Boolean = false,
    val weatherLabel: String = "",
    val widgets: List<PlacedWidget> = defaultWidgets(),
    val todos: List<TodoItem> = emptyList(),
    val countdowns: List<CountdownItem> = listOf(
        CountdownItem(
            id = "default_new_year",
            title = "Next Weekend",
            targetEpochMillis = System.currentTimeMillis() + 5L * 86_400_000L
        )
    ),
    val savedLooks: List<LookProfile> = emptyList(),
    val notificationDotsEnabled: Boolean = true,
    val autoLowEffectsBatterySaver: Boolean = true
) {
    companion object {
        fun defaultGestures(): Map<GestureTrigger, GestureAction> = mapOf(
            GestureTrigger.SWIPE_UP to GestureAction.OPEN_DRAWER,
            GestureTrigger.SWIPE_DOWN to GestureAction.OPEN_SEARCH,
            GestureTrigger.SWIPE_LEFT to GestureAction.NONE,
            GestureTrigger.SWIPE_RIGHT to GestureAction.NONE,
            GestureTrigger.DOUBLE_TAP to GestureAction.OPEN_GESTURE_PAD,
            GestureTrigger.TWO_FINGER_SWIPE_UP to GestureAction.OPEN_SETTINGS,
            GestureTrigger.PINCH_IN to GestureAction.TOGGLE_ONE_HAND
        )

        fun defaultWidgets(): List<PlacedWidget> = listOf(
            PlacedWidget(id = "w_glance", type = GlassWidgetType.GLANCE, widthFraction = 1f, heightDp = 96),
            PlacedWidget(id = "w_focus", type = GlassWidgetType.FOCUS_TIMER, widthFraction = 1f, heightDp = 92)
        )
    }
}

data class SystemStatus(
    val timeMillis: Long = System.currentTimeMillis(),
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isPowerSaveMode: Boolean = false,
    val nextAlarmMillis: Long? = null,
    val isLightWallpaper: Boolean = false,
    val wallpaperAccentArgb: Int? = null,
    val stepsToday: Int = 0,
    val screenTimeMinutesToday: Int = 0
)

sealed interface SearchResult {
    val id: String

    data class AppResult(val app: AppInfo) : SearchResult {
        override val id: String = "app:${app.id}"
    }

    data class ContactResult(
        val contactId: Long,
        val name: String,
        val phone: String?,
        val lookupUri: String
    ) : SearchResult {
        override val id: String = "contact:$contactId"
    }

    data class SettingResult(
        val title: String,
        val subtitle: String,
        val action: String
    ) : SearchResult {
        override val id: String = "setting:$action"
    }

    data class CalculatorResult(
        val expression: String,
        val formattedResult: String
    ) : SearchResult {
        override val id: String = "calc:$expression"
    }

    data class WebSearchResult(
        val query: String
    ) : SearchResult {
        override val id: String = "web:$query"
    }
}

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val prefs: LauncherPrefs
)
