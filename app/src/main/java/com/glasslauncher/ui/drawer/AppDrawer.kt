package com.glasslauncher.ui.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.R
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.DrawerSort
import com.glasslauncher.data.model.DrawerTab
import com.glasslauncher.ui.components.AppIconItem
import com.glasslauncher.ui.components.GlassSurface
import com.glasslauncher.ui.theme.GlassPalette
import kotlinx.coroutines.launch

@Composable
fun AppDrawer(
    apps: List<AppInfo>,
    customTabs: List<DrawerTab>,
    hiddenAppIds: Set<String>,
    sort: DrawerSort,
    isLightWallpaper: Boolean,
    onSelectSort: (DrawerSort) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var selectedTabId by remember { mutableStateOf("all") }
    var sortMenuOpen by remember { mutableStateOf(false) }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    val hasWorkApps = remember(apps) { apps.any { it.isWorkProfile } }
    val allTabs = remember(customTabs, hasWorkApps) {
        buildList {
            add(DrawerTab(id = "all", title = "All", isBuiltIn = true))
            if (hasWorkApps) {
                add(DrawerTab(id = "personal", title = "Personal", isBuiltIn = true))
                add(DrawerTab(id = "work", title = "Work", isBuiltIn = true))
            }
            addAll(customTabs)
        }
    }

    val filteredApps = remember(apps, hiddenAppIds, query, selectedTabId, allTabs, sort) {
        val visible = apps.filter { it.id !in hiddenAppIds }
        val byTab = when (selectedTabId) {
            "all" -> visible
            "personal" -> visible.filter { !it.isWorkProfile }
            "work" -> visible.filter { it.isWorkProfile }
            else -> {
                val tab = allTabs.firstOrNull { it.id == selectedTabId }
                if (tab != null) visible.filter { it.id in tab.appIds } else visible
            }
        }
        val byQuery = if (query.isBlank()) {
            byTab
        } else {
            val q = query.trim().lowercase()
            byTab.filter { it.label.lowercase().contains(q) }
        }
        when (sort) {
            DrawerSort.NAME -> byQuery.sortedBy { it.label.lowercase() }
            DrawerSort.USAGE -> byQuery.sortedWith(
                compareByDescending<AppInfo> { it.usageTimeMillis }.thenBy { it.label.lowercase() }
            )
            DrawerSort.INSTALL_DATE -> byQuery.sortedByDescending { it.installTimeMillis }
        }
    }

    val letterIndex = remember(filteredApps, sort) {
        if (sort != DrawerSort.NAME) emptyList()
        else filteredApps
            .mapIndexed { idx, app -> (app.label.firstOrNull()?.uppercaseChar() ?: '#') to idx }
            .distinctBy { it.first }
    }

    val ink = if (isLightWallpaper) GlassPalette.DarkInk else GlassPalette.LightInk
    val inkMuted = if (isLightWallpaper) GlassPalette.DarkInkMuted else GlassPalette.LightInkMuted

    GlassSurface(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        isLightBackdrop = isLightWallpaper,
        alpha = 0.52f,
        elevation = 20.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(top = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount > 28f && !gridState.canScrollBackward) {
                                onClose()
                            }
                        }
                    }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 42.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(inkMuted.copy(alpha = 0.45f))
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassSurface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    isLightBackdrop = isLightWallpaper,
                    alpha = 0.25f,
                    elevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (query.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.all_apps),
                                    color = inkMuted,
                                    fontSize = 14.sp
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = TextStyle(color = ink, fontSize = 14.sp),
                                cursorBrush = SolidColor(ink),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (query.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = inkMuted,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { query = "" }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box {
                    IconButton(onClick = { sortMenuOpen = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Sort,
                            contentDescription = "Sort",
                            tint = ink
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { sortMenuOpen = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Name (A–Z)") },
                            onClick = {
                                onSelectSort(DrawerSort.NAME)
                                sortMenuOpen = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Most used") },
                            onClick = {
                                onSelectSort(DrawerSort.USAGE)
                                sortMenuOpen = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Install date") },
                            onClick = {
                                onSelectSort(DrawerSort.INSTALL_DATE)
                                sortMenuOpen = false
                            }
                        )
                    }
                }
            }

            if (allTabs.size > 1) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allTabs, key = { it.id }) { tab ->
                        val selected = tab.id == selectedTabId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (selected) ink.copy(alpha = 0.2f)
                                    else Color.Transparent
                                )
                                .clickable { selectedTabId = tab.id }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = tab.title,
                                color = if (selected) ink else inkMuted,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (filteredApps.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_results),
                            color = inkMuted,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        state = gridState,
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            end = if (letterIndex.isNotEmpty()) 30.dp else 12.dp,
                            top = 8.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredApps, key = { it.id }) { app ->
                            AppIconItem(
                                app = app,
                                showLabel = true,
                                isLightWallpaper = isLightWallpaper,
                                onClick = { onLaunchApp(app) },
                                iconSize = 52.dp
                            )
                        }
                    }
                }

                if (letterIndex.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .padding(end = 6.dp, top = 8.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        letterIndex.forEach { (letter, targetIdx) ->
                            Text(
                                text = letter.toString(),
                                color = inkMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clickable {
                                        scope.launch {
                                            gridState.animateScrollToItem(targetIdx)
                                        }
                                    }
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
