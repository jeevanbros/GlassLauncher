package com.glasslauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.glasslauncher.ui.components.FolderDialog
import com.glasslauncher.ui.components.GlassLensDialog
import com.glasslauncher.ui.components.GlassSurface
import com.glasslauncher.ui.components.OrbitDockOverlay
import com.glasslauncher.ui.drawer.AppDrawer
import com.glasslauncher.ui.gestures.LetterGesturePadDialog
import com.glasslauncher.ui.home.HomeScreen
import com.glasslauncher.ui.search.SearchOverlay
import com.glasslauncher.ui.settings.SettingsSheet
import com.glasslauncher.ui.theme.GlassPalette

@Composable
fun LauncherRoot(
    viewModel: LauncherViewModel,
    onRequestContactsPermission: () -> Unit,
    onRequestBiometricUnlock: (() -> Unit) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val accentColor = if (state.prefs.useWallpaperAccent && state.status.wallpaperAccentArgb != null) {
        Color(state.status.wallpaperAccentArgb!!)
    } else {
        Color(state.prefs.manualAccentArgb.toInt())
    }

    val anyOverlay = state.isDrawerOpen || state.isSearchOpen || state.isSettingsOpen ||
        state.isOrbitDockOpen || state.isGesturePadOpen || state.lensApp != null || state.openFolder != null

    BackHandler(enabled = anyOverlay) {
        viewModel.returnToHome()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HomeScreen(
            apps = state.apps,
            dockApps = state.dockApps,
            prefs = state.prefs,
            status = state.status,
            accentColor = accentColor,
            badgeCounts = state.badgeCounts,
            tiltOffset = state.tiltOffset,
            editMode = state.editMode,
            onLaunchApp = viewModel::launchApp,
            onLongPressApp = viewModel::openGlassLens,
            onOpenFolder = viewModel::openFolder,
            onLongPressDock = viewModel::openOrbitDock,
            onTriggerGesture = viewModel::onTriggerGesture,
            onOpenSettings = viewModel::openSettings,
            onToggleEditMode = viewModel::toggleEditMode,
            onOpenSearch = viewModel::openSearch,
            onToggleFocus = viewModel::toggleFocus,
            onAddTodo = viewModel::addTodo,
            onToggleTodo = viewModel::toggleTodo,
            onDeleteTodo = viewModel::deleteTodo,
            onResizeWidget = viewModel::resizeWidget,
            onRemoveWidget = viewModel::removeWidget
        )

        if (state.isOrbitDockOpen) {
            Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 86.dp)) {
                OrbitDockOverlay(
                    favorites = state.dockApps,
                    iconShape = state.prefs.iconShape,
                    isLightWallpaper = state.status.isLightWallpaper,
                    onLaunchApp = viewModel::launchApp,
                    onDismiss = viewModel::closeOrbitDock
                )
            }
        }

        AnimatedVisibility(
            visible = state.isDrawerOpen,
            enter = slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = spring<IntOffset>(stiffness = Spring.StiffnessMedium)
            ) + fadeOut()
        ) {
            AppDrawer(
                apps = state.apps,
                customTabs = state.prefs.drawerTabs,
                hiddenAppIds = state.prefs.hiddenAppIds,
                sort = state.prefs.drawerSort,
                isLightWallpaper = state.status.isLightWallpaper,
                onSelectSort = viewModel::onSortSelected,
                onLaunchApp = viewModel::launchApp,
                onClose = viewModel::closeDrawer
            )
        }

        AnimatedVisibility(
            visible = state.isSearchOpen,
            enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium))
        ) {
            SearchOverlay(
                query = state.searchQuery,
                results = state.searchResults,
                hasContactsPermission = state.hasContactsPermission,
                isLightWallpaper = state.status.isLightWallpaper,
                onQueryChange = viewModel::onSearchQueryChange,
                onResultClick = viewModel::onSearchResultClick,
                onRequestContactsPermission = onRequestContactsPermission,
                onClose = viewModel::closeSearch
            )
        }

        AnimatedVisibility(
            visible = state.isSettingsOpen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            SettingsSheet(
                prefs = state.prefs,
                isLightWallpaper = state.status.isLightWallpaper,
                accentColor = accentColor,
                updateStatusText = state.updateStatusText,
                onUpdatePrefs = viewModel::updatePrefs,
                onToggleWidget = viewModel::toggleWidget,
                onResetLayout = viewModel::resetLayout,
                onExportBackup = viewModel::exportBackupToClipboard,
                onImportBackupFromClipboard = viewModel::importBackupFromClipboard,
                onCheckUpdates = viewModel::checkForUpdates,
                onOpenHiddenApps = {
                    if (state.prefs.lockHiddenAppsWithBiometric) {
                        onRequestBiometricUnlock { viewModel.openHiddenApps() }
                    } else {
                        viewModel.openHiddenApps()
                    }
                },
                onFetchWeatherNow = viewModel::fetchWeatherIfEnabled,
                onToggleEditMode = viewModel::toggleEditMode,
                onClose = viewModel::closeSettings
            )
        }

        state.lensApp?.let { app ->
            GlassLensDialog(
                app = app,
                shortcuts = state.lensShortcuts,
                currentLabel = state.prefs.customAppLabels[app.id] ?: app.label,
                isLightWallpaper = state.status.isLightWallpaper,
                accentColor = accentColor,
                onLaunchShortcut = viewModel::launchShortcut,
                onOpenAppInfo = { viewModel.openAppInfo(app) },
                onHideApp = { viewModel.hideApp(app.id) },
                onRenameApp = { name -> viewModel.renameApp(app.id, name) },
                onDismiss = viewModel::closeGlassLens
            )
        }

        state.openFolder?.let { folder ->
            val appsById = state.apps.associateBy { it.id }
            FolderDialog(
                folder = folder,
                apps = folder.appIds.mapNotNull { appsById[it] },
                iconShape = state.prefs.iconShape,
                isLightWallpaper = state.status.isLightWallpaper,
                onLaunchApp = viewModel::launchApp,
                onDismiss = viewModel::closeFolder
            )
        }

        if (state.isGesturePadOpen) {
            LetterGesturePadDialog(
                apps = state.apps,
                letterShortcuts = state.prefs.letterShortcuts,
                isLightWallpaper = state.status.isLightWallpaper,
                accentColor = accentColor,
                onLaunchApp = viewModel::launchApp,
                onDismiss = viewModel::closeGesturePad
            )
        }

        if (state.isHiddenAppsOpen) {
            val hiddenApps = state.apps.filter { it.id in state.prefs.hiddenAppIds }
            val ink = if (state.status.isLightWallpaper) GlassPalette.DarkInk else GlassPalette.LightInk
            Dialog(onDismissRequest = viewModel::closeHiddenApps) {
                GlassSurface(
                    shape = RoundedCornerShape(26.dp),
                    isLightBackdrop = state.status.isLightWallpaper,
                    alpha = 0.68f,
                    accentColor = accentColor
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Hidden Apps", color = ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        if (hiddenApps.isEmpty()) {
                            Text("No hidden apps", color = ink.copy(alpha = 0.7f), fontSize = 13.sp)
                        } else {
                            hiddenApps.forEach { app ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        viewModel.launchApp(app)
                                        viewModel.closeHiddenApps()
                                    },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(app.label, color = ink, fontSize = 14.sp)
                                    TextButton(onClick = { viewModel.unhideApp(app.id) }) {
                                        Text("Unhide", color = accentColor)
                                    }
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = viewModel::closeHiddenApps) {
                                Text("Close", color = accentColor)
                            }
                        }
                    }
                }
            }
        }
    }
}
