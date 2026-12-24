package com.glasslauncher.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glasslauncher.BuildConfig
import com.glasslauncher.data.model.AppFolder
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.AppShortcutInfo
import com.glasslauncher.data.model.DrawerSort
import com.glasslauncher.data.model.GestureAction
import com.glasslauncher.data.model.GestureTrigger
import com.glasslauncher.data.model.GlassWidgetType
import com.glasslauncher.data.model.HomePlacement
import com.glasslauncher.data.model.LauncherPrefs
import com.glasslauncher.data.model.PlacedWidget
import com.glasslauncher.data.model.SearchResult
import com.glasslauncher.data.model.SystemStatus
import com.glasslauncher.data.model.TodoItem
import com.glasslauncher.data.repository.AppRepository
import com.glasslauncher.data.repository.PreferencesRepository
import com.glasslauncher.data.repository.SearchRepository
import com.glasslauncher.data.repository.SensorRepository
import com.glasslauncher.data.repository.SystemStatusRepository
import com.glasslauncher.data.repository.TiltOffset
import com.glasslauncher.data.repository.UpdateRepository
import com.glasslauncher.data.repository.WeatherRepository
import com.glasslauncher.service.GlassNotificationListener
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class LauncherUiState(
    val apps: List<AppInfo> = emptyList(),
    val dockApps: List<AppInfo> = emptyList(),
    val prefs: LauncherPrefs = LauncherPrefs(),
    val status: SystemStatus = SystemStatus(),
    val badgeCounts: Map<String, Int> = emptyMap(),
    val tiltOffset: TiltOffset = TiltOffset(),
    val isDrawerOpen: Boolean = false,
    val isSearchOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val isHiddenAppsOpen: Boolean = false,
    val isOrbitDockOpen: Boolean = false,
    val isGesturePadOpen: Boolean = false,
    val editMode: Boolean = false,
    val lensApp: AppInfo? = null,
    val lensShortcuts: List<AppShortcutInfo> = emptyList(),
    val openFolder: AppFolder? = null,
    val searchQuery: String = "",
    val searchResults: List<SearchResult> = emptyList(),
    val hasContactsPermission: Boolean = false,
    val updateStatusText: String? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepo = AppRepository(application)
    private val prefsRepo = PreferencesRepository(application)
    private val searchRepo = SearchRepository(application)
    private val statusRepo = SystemStatusRepository(application)
    private val sensorRepo = SensorRepository(application)
    private val updateRepo = UpdateRepository()
    private val weatherRepo = WeatherRepository()

    private val _uiState = MutableStateFlow(
        LauncherUiState(
            status = statusRepo.snapshot(),
            hasContactsPermission = searchRepo.hasContactsPermission()
        )
    )
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.prefsFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        prefs = prefs,
                        dockApps = resolveDockApps(state.apps, prefs)
                    )
                }
            }
        }
        viewModelScope.launch {
            GlassNotificationListener.badgeCounts.collect { counts ->
                _uiState.update { it.copy(badgeCounts = counts) }
            }
        }
        viewModelScope.launch {
            sensorRepo.tiltFlow(true).collect { tilt ->
                _uiState.update { it.copy(tiltOffset = tilt) }
            }
        }
        viewModelScope.launch {
            sensorRepo.stepsFlow(true).collect { steps ->
                _uiState.update { it.copy(status = it.status.copy(stepsToday = steps)) }
            }
        }
        refreshApps()
        startClockLoop()
    }

    private fun startClockLoop() {
        viewModelScope.launch {
            while (true) {
                refreshSystemStatus()
                val now = System.currentTimeMillis()
                val delayMs = 60_000L - (now % 60_000L)
                delay(delayMs.coerceAtLeast(1_000L))
            }
        }
    }

    fun refreshSystemStatus() {
        _uiState.update { it.copy(status = statusRepo.snapshot(it.status.stepsToday)) }
    }

    fun refreshApps() {
        viewModelScope.launch {
            val loaded = appRepo.loadApps()
            val prefs = _uiState.value.prefs

            var updatedPrefs = prefs
            if (prefs.dockAppIds.isEmpty() && loaded.isNotEmpty()) {
                val defaultDock = loaded.take(prefs.dockSize).map { it.id }
                prefsRepo.update { it.copy(dockAppIds = defaultDock) }
                updatedPrefs = updatedPrefs.copy(dockAppIds = defaultDock)
            }
            if (prefs.homePlacements.isEmpty() && loaded.isNotEmpty()) {
                val initial = loaded.take(updatedPrefs.columns * 2).mapIndexed { index, app ->
                    HomePlacement(
                        appId = app.id,
                        page = 0,
                        row = index / updatedPrefs.columns,
                        column = index % updatedPrefs.columns
                    )
                }
                prefsRepo.update { it.copy(homePlacements = initial) }
                updatedPrefs = updatedPrefs.copy(homePlacements = initial)
            }

            _uiState.update { state ->
                state.copy(
                    apps = loaded,
                    prefs = updatedPrefs,
                    dockApps = resolveDockApps(loaded, updatedPrefs)
                )
            }
        }
    }

    private fun resolveDockApps(apps: List<AppInfo>, prefs: LauncherPrefs): List<AppInfo> {
        if (apps.isEmpty()) return emptyList()
        val byId = apps.associateBy { it.id }
        val chosen = prefs.dockAppIds.mapNotNull { byId[it] }
        return if (chosen.isNotEmpty()) chosen else apps.take(prefs.dockSize)
    }

    fun updatePrefs(transform: (LauncherPrefs) -> LauncherPrefs) {
        viewModelScope.launch { prefsRepo.update(transform) }
    }

    fun launchApp(app: AppInfo) {
        appRepo.launchApp(app)
        returnToHome()
    }

    fun openGlassLens(app: AppInfo) {
        val shortcuts = appRepo.getAppShortcuts(app)
        _uiState.update { it.copy(lensApp = app, lensShortcuts = shortcuts) }
    }

    fun closeGlassLens() {
        _uiState.update { it.copy(lensApp = null, lensShortcuts = emptyList()) }
    }

    fun launchShortcut(shortcut: AppShortcutInfo) {
        appRepo.launchShortcut(shortcut)
    }

    fun openAppInfo(app: AppInfo) {
        appRepo.openAppInfo(app)
    }

    fun hideApp(appId: String) {
        updatePrefs { it.copy(hiddenAppIds = it.hiddenAppIds + appId) }
        showToast("App hidden")
    }

    fun unhideApp(appId: String) {
        updatePrefs { it.copy(hiddenAppIds = it.hiddenAppIds - appId) }
    }

    fun renameApp(appId: String, newName: String) {
        updatePrefs {
            val map = it.customAppLabels.toMutableMap()
            if (newName.isBlank()) map.remove(appId) else map[appId] = newName
            it.copy(customAppLabels = map)
        }
    }

    fun onTriggerGesture(trigger: GestureTrigger) {
        when (_uiState.value.prefs.gestures[trigger] ?: GestureAction.NONE) {
            GestureAction.OPEN_DRAWER -> openDrawer()
            GestureAction.OPEN_SEARCH -> openSearch()
            GestureAction.OPEN_SETTINGS -> openSettings()
            GestureAction.TOGGLE_ONE_HAND -> updatePrefs { it.copy(oneHandMode = !it.oneHandMode) }
            GestureAction.TOGGLE_FOCUS -> toggleFocus(25)
            GestureAction.OPEN_GESTURE_PAD -> _uiState.update { it.copy(isGesturePadOpen = true) }
            GestureAction.LOCK_SCREEN_HINT -> {
                val ctx = getApplication<Application>()
                runCatching {
                    ctx.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            GestureAction.EXPAND_NOTIFICATIONS -> showToast("Pull down from top bar for notifications")
            GestureAction.NONE -> Unit
        }
    }

    fun toggleFocus(minutes: Int) {
        updatePrefs { prefs ->
            if (prefs.focusMode.enabled) {
                prefs.copy(focusMode = prefs.focusMode.copy(enabled = false, endTimeMillis = 0L))
            } else {
                prefs.copy(
                    focusMode = prefs.focusMode.copy(
                        enabled = true,
                        endTimeMillis = System.currentTimeMillis() + minutes * 60_000L
                    )
                )
            }
        }
    }

    fun toggleWidget(type: GlassWidgetType) {
        updatePrefs { prefs ->
            val exists = prefs.widgets.any { it.type == type }
            val next = if (exists) {
                prefs.widgets.filterNot { it.type == type }
            } else {
                prefs.widgets + PlacedWidget(id = "w_${type.name.lowercase()}", type = type)
            }
            prefs.copy(widgets = next)
        }
    }

    fun resizeWidget(id: String, heightDp: Int) {
        updatePrefs { prefs ->
            prefs.copy(widgets = prefs.widgets.map { if (it.id == id) it.copy(heightDp = heightDp) else it })
        }
    }

    fun removeWidget(id: String) {
        updatePrefs { prefs -> prefs.copy(widgets = prefs.widgets.filterNot { it.id == id }) }
    }

    fun addTodo(text: String) {
        updatePrefs { prefs ->
            prefs.copy(todos = listOf(TodoItem(UUID.randomUUID().toString(), text, false)) + prefs.todos)
        }
    }

    fun toggleTodo(id: String) {
        updatePrefs { prefs ->
            prefs.copy(todos = prefs.todos.map { if (it.id == id) it.copy(done = !it.done) else it })
        }
    }

    fun deleteTodo(id: String) {
        updatePrefs { prefs -> prefs.copy(todos = prefs.todos.filterNot { it.id == id }) }
    }

    fun fetchWeatherIfEnabled() {
        viewModelScope.launch {
            if (!_uiState.value.prefs.weatherEnabled) return@launch
            weatherRepo.fetchSimpleWeather().onSuccess { label ->
                updatePrefs { it.copy(weatherLabel = label) }
            }.onFailure {
                showToast("Weather unavailable offline")
            }
        }
    }

    fun resetLayout() {
        viewModelScope.launch {
            prefsRepo.resetLayoutOnly()
            showToast("Layout reset")
        }
    }

    fun exportBackupToClipboard() {
        viewModelScope.launch {
            val json = prefsRepo.exportBackupJson()
            val ctx = getApplication<Application>()
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("GlassLauncherBackup", json))
            showToast("Backup JSON copied to clipboard")
        }
    }

    fun importBackupFromClipboard() {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val text = cm.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.toString().orEmpty()
            if (text.isBlank()) {
                showToast("Clipboard is empty")
                return@launch
            }
            prefsRepo.importBackupJson(text)
                .onSuccess { showToast("Backup restored") }
                .onFailure { showToast("Invalid backup JSON") }
        }
    }

    fun checkForUpdates() {
        _uiState.update { it.copy(updateStatusText = "Checking GitHub Releases…") }
        viewModelScope.launch {
            updateRepo.checkLatestRelease(BuildConfig.VERSION_NAME)
                .onSuccess { rel ->
                    if (rel == null) {
                        _uiState.update { it.copy(updateStatusText = "No published releases yet (v${BuildConfig.VERSION_NAME})") }
                    } else if (updateRepo.isNewerVersion(rel.tagName, BuildConfig.VERSION_NAME)) {
                        _uiState.update { it.copy(updateStatusText = "Update available: ${rel.tagName} — opening release") }
                        val ctx = getApplication<Application>()
                        runCatching {
                            ctx.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(rel.htmlUrl))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    } else {
                        _uiState.update { it.copy(updateStatusText = "Up to date (v${BuildConfig.VERSION_NAME})") }
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(updateStatusText = "Offline or repo not published yet") }
                }
        }
    }

    fun openDrawer() = _uiState.update { it.copy(isDrawerOpen = true, isSearchOpen = false, isSettingsOpen = false) }
    fun closeDrawer() = _uiState.update { it.copy(isDrawerOpen = false) }
    fun openSettings() = _uiState.update { it.copy(isSettingsOpen = true, isDrawerOpen = false, isSearchOpen = false) }
    fun closeSettings() = _uiState.update { it.copy(isSettingsOpen = false) }
    fun openHiddenApps() = _uiState.update { it.copy(isHiddenAppsOpen = true) }
    fun closeHiddenApps() = _uiState.update { it.copy(isHiddenAppsOpen = false) }
    fun openOrbitDock() = _uiState.update { it.copy(isOrbitDockOpen = true) }
    fun closeOrbitDock() = _uiState.update { it.copy(isOrbitDockOpen = false) }
    fun closeGesturePad() = _uiState.update { it.copy(isGesturePadOpen = false) }
    fun openFolder(folder: AppFolder) = _uiState.update { it.copy(openFolder = folder) }
    fun closeFolder() = _uiState.update { it.copy(openFolder = null) }
    fun toggleEditMode() = _uiState.update { it.copy(editMode = !it.editMode) }

    fun openSearch() {
        _uiState.update {
            it.copy(
                isSearchOpen = true,
                isDrawerOpen = false,
                isSettingsOpen = false,
                hasContactsPermission = searchRepo.hasContactsPermission()
            )
        }
    }

    fun closeSearch() {
        _uiState.update { it.copy(isSearchOpen = false, searchQuery = "", searchResults = emptyList()) }
    }

    fun returnToHome() {
        _uiState.update {
            it.copy(
                isDrawerOpen = false,
                isSearchOpen = false,
                isSettingsOpen = false,
                isOrbitDockOpen = false,
                isGesturePadOpen = false,
                lensApp = null,
                openFolder = null,
                searchQuery = "",
                searchResults = emptyList()
            )
        }
    }

    fun onSortSelected(sort: DrawerSort) {
        updatePrefs { it.copy(drawerSort = sort) }
    }

    fun onContactsPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(hasContactsPermission = granted) }
        if (granted && _uiState.value.searchQuery.isNotBlank()) {
            onSearchQueryChange(_uiState.value.searchQuery)
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        viewModelScope.launch {
            val state = _uiState.value
            val results = searchRepo.search(query, state.apps, state.prefs.hiddenAppIds)
            if (_uiState.value.searchQuery == query) {
                _uiState.update { it.copy(searchResults = results) }
            }
        }
    }

    fun onSearchResultClick(result: SearchResult) {
        val ctx = getApplication<Application>()
        when (result) {
            is SearchResult.AppResult -> launchApp(result.app)
            is SearchResult.SettingResult -> {
                runCatching { ctx.startActivity(Intent(result.action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                closeSearch()
            }
            is SearchResult.ContactResult -> {
                runCatching {
                    val intent = if (result.lookupUri.isNotEmpty()) {
                        Intent(Intent.ACTION_VIEW, Uri.parse(result.lookupUri))
                    } else {
                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${result.phone.orEmpty()}"))
                    }
                    ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                closeSearch()
            }
            is SearchResult.CalculatorResult -> {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Result", result.formattedResult))
                showToast("Copied ${result.formattedResult}")
            }
            is SearchResult.WebSearchResult -> {
                runCatching {
                    ctx.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://duckduckgo.com/?q=${Uri.encode(result.query)}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
                closeSearch()
            }
        }
    }

    fun showToast(message: String) {
        Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
    }
}
