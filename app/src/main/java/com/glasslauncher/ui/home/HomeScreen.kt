package com.glasslauncher.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.AppFolder
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.GestureTrigger
import com.glasslauncher.data.model.LauncherPrefs
import com.glasslauncher.data.model.SystemStatus
import com.glasslauncher.data.repository.TiltOffset
import com.glasslauncher.ui.components.AppIconItem
import com.glasslauncher.ui.components.ClockHeader
import com.glasslauncher.ui.components.FolderIconItem
import com.glasslauncher.ui.components.GlassSurface
import com.glasslauncher.ui.components.SearchPill
import com.glasslauncher.ui.widgets.GlassWidgetCard

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    apps: List<AppInfo>,
    dockApps: List<AppInfo>,
    prefs: LauncherPrefs,
    status: SystemStatus,
    accentColor: Color,
    badgeCounts: Map<String, Int>,
    tiltOffset: TiltOffset,
    editMode: Boolean,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onOpenFolder: (AppFolder) -> Unit,
    onLongPressDock: () -> Unit,
    onTriggerGesture: (GestureTrigger) -> Unit,
    onOpenSettings: () -> Unit,
    onToggleEditMode: () -> Unit,
    onOpenSearch: () -> Unit,
    onToggleFocus: (Int) -> Unit,
    onAddTodo: (String) -> Unit,
    onToggleTodo: (String) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onResizeWidget: (String, Int) -> Unit,
    onRemoveWidget: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pageCount = prefs.pageCount.coerceAtLeast(1)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    val appsById = remember(apps) { apps.associateBy { it.id } }
    val lowEffects = prefs.autoLowEffectsBatterySaver && status.isPowerSaveMode
    val effectiveTilt = if (lowEffects) TiltOffset() else tiltOffset
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    val hiddenSet = remember(prefs.hiddenAppIds, prefs.focusMode) {
        if (prefs.focusMode.enabled) prefs.hiddenAppIds + prefs.focusMode.distractingAppIds
        else prefs.hiddenAppIds
    }

    val maxUsage = remember(apps) { apps.maxOfOrNull { it.usageTimeMillis }?.coerceAtLeast(1L) ?: 1L }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { onTriggerGesture(GestureTrigger.DOUBLE_TAP) }
                )
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccumulated = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccumulated += dragAmount
                        if (dragAccumulated < -90f) {
                            dragAccumulated = 0f
                            onTriggerGesture(GestureTrigger.SWIPE_UP)
                        } else if (dragAccumulated > 90f) {
                            dragAccumulated = 0f
                            onTriggerGesture(GestureTrigger.SWIPE_DOWN)
                        }
                    },
                    onDragEnd = { dragAccumulated = 0f },
                    onDragCancel = { dragAccumulated = 0f }
                )
            }
            .padding(horizontal = prefs.sideMarginDp.dp, vertical = 12.dp)
    ) {
        if (prefs.oneHandMode) {
            Spacer(modifier = Modifier.height(140.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            ClockHeader(
                status = status,
                clockStyle = prefs.clockStyle,
                weatherLabel = if (prefs.weatherEnabled) prefs.weatherLabel else "",
                glassSettings = prefs.glass,
                accentColor = accentColor,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
            )
            IconButton(onClick = { if (editMode) onToggleEditMode() else onOpenSettings() }) {
                Icon(
                    imageVector = if (editMode) Icons.Rounded.Done else Icons.Rounded.Tune,
                    contentDescription = if (editMode) "Done editing" else "Launcher settings",
                    tint = if (status.isLightWallpaper) Color(0xFF1A2230) else Color.White.copy(alpha = 0.85f)
                )
            }
        }

        if (prefs.widgets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                prefs.widgets.forEach { widget ->
                    GlassWidgetCard(
                        widget = widget,
                        status = status,
                        focusMode = prefs.focusMode,
                        todos = prefs.todos,
                        countdowns = prefs.countdowns,
                        weatherLabel = prefs.weatherLabel,
                        cornerRadiusDp = prefs.cornerRadiusDp,
                        glassSettings = prefs.glass,
                        accentColor = accentColor,
                        isLightWallpaper = status.isLightWallpaper,
                        amoledDark = prefs.amoledDark,
                        highContrast = prefs.highContrast,
                        tiltOffset = effectiveTilt,
                        editMode = editMode,
                        onToggleFocus = onToggleFocus,
                        onAddTodo = onAddTodo,
                        onToggleTodo = onToggleTodo,
                        onDeleteTodo = onDeleteTodo,
                        onResizeHeight = { newH -> onResizeWidget(widget.id, newH) },
                        onRemoveWidget = { onRemoveWidget(widget.id) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            val pageItems = remember(prefs.homePlacements, appsById, page, hiddenSet) {
                prefs.homePlacements
                    .filter { it.page == page }
                    .mapNotNull { placement ->
                        val app = appsById[placement.appId]
                        if (app != null && app.id !in hiddenSet) placement to app else null
                    }
            }
            val pageFolders = remember(prefs.folders, page) {
                prefs.folders.filter { it.page == page }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                for (row in 0 until prefs.rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (col in 0 until prefs.columns) {
                            val folder = pageFolders.firstOrNull { it.row == row && it.column == col }
                            val item = pageItems.firstOrNull { (p, _) -> p.row == row && p.column == col }?.second
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(78.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    folder != null -> {
                                        val fApps = folder.appIds.mapNotNull { appsById[it] }
                                        FolderIconItem(
                                            folder = folder,
                                            folderApps = fApps,
                                            showLabel = prefs.showLabels,
                                            isLightWallpaper = status.isLightWallpaper,
                                            peekEnabled = prefs.glass.peekFolders,
                                            onOpen = { onOpenFolder(folder) },
                                            onPeekLaunchFirst = { fApps.firstOrNull()?.let(onLaunchApp) },
                                            onLongClick = { onOpenFolder(folder) }
                                        )
                                    }
                                    item != null -> {
                                        val calmAlpha = if (prefs.glass.calmFade) {
                                            val ratio = item.usageTimeMillis.toFloat() / maxUsage.toFloat()
                                            (0.55f + ratio * 0.45f).coerceIn(0.55f, 1f)
                                        } else 1f
                                        AppIconItem(
                                            app = item,
                                            showLabel = prefs.showLabels,
                                            isLightWallpaper = status.isLightWallpaper,
                                            labelOverride = prefs.customAppLabels[item.id],
                                            iconSize = prefs.iconSizeDp.dp,
                                            iconShape = prefs.iconShape,
                                            textScale = prefs.textScale,
                                            boldText = prefs.boldText,
                                            notificationCount = if (prefs.notificationDotsEnabled) {
                                                badgeCounts[item.packageName] ?: 0
                                            } else 0,
                                            calmFadeAlpha = calmAlpha,
                                            accentColor = accentColor,
                                            hapticsEnabled = prefs.hapticsEnabled,
                                            onClick = { onLaunchApp(item) },
                                            onLongClick = { onLongPressApp(item) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (pageCount > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pageCount) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = if (selected) 18.dp else 6.dp, height = 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (status.isLightWallpaper) Color.Black.copy(alpha = if (selected) 0.7f else 0.25f)
                                else Color.White.copy(alpha = if (selected) 0.9f else 0.35f)
                            )
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            SearchPill(
                isLightWallpaper = status.isLightWallpaper,
                onClick = onOpenSearch,
                modifier = Modifier
                    .fillMaxWidth(prefs.searchWidthFraction.coerceIn(0.65f, 1f))
                    .padding(bottom = 12.dp)
            )
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth(prefs.dockWidthFraction.coerceIn(0.65f, 1f))
                    .combinedClickable(
                        onClick = {},
                        onLongClick = { if (prefs.glass.orbitDock) onLongPressDock() }
                    ),
                shape = RoundedCornerShape((prefs.cornerRadiusDp + 4).dp),
                isLightBackdrop = status.isLightWallpaper,
                alpha = prefs.glass.opacity,
                glassSettings = prefs.glass,
                accentColor = accentColor,
                amoledDark = prefs.amoledDark,
                highContrast = prefs.highContrast,
                tiltOffset = effectiveTilt,
                elevation = 14.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.take(prefs.dockSize).forEach { app ->
                        AppIconItem(
                            app = app,
                            showLabel = false,
                            isLightWallpaper = status.isLightWallpaper,
                            iconSize = (prefs.iconSizeDp - 2).coerceAtLeast(42).dp,
                            iconShape = prefs.iconShape,
                            notificationCount = if (prefs.notificationDotsEnabled) {
                                badgeCounts[app.packageName] ?: 0
                            } else 0,
                            accentColor = accentColor,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
