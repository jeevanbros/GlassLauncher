package com.glasslauncher.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.BuildConfig
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.GestureAction
import com.glasslauncher.data.model.GestureTrigger
import com.glasslauncher.data.model.GlassStyle
import com.glasslauncher.data.model.GlassWidgetType
import com.glasslauncher.data.model.HomeProfileType
import com.glasslauncher.data.model.IconShape
import com.glasslauncher.data.model.LauncherPrefs
import com.glasslauncher.data.model.ThemeMode
import com.glasslauncher.ui.components.GlassSurface
import com.glasslauncher.ui.theme.GlassPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    prefs: LauncherPrefs,
    isLightWallpaper: Boolean,
    accentColor: Color,
    updateStatusText: String?,
    onUpdatePrefs: ((LauncherPrefs) -> LauncherPrefs) -> Unit,
    onToggleWidget: (GlassWidgetType) -> Unit,
    onResetLayout: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackupFromClipboard: () -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenHiddenApps: () -> Unit,
    onFetchWeatherNow: () -> Unit,
    onToggleEditMode: () -> Unit,
    onClose: () -> Unit
) {
    val ctx = LocalContext.current
    val ink = if (isLightWallpaper) GlassPalette.DarkInk else GlassPalette.LightInk
    val inkMuted = if (isLightWallpaper) GlassPalette.DarkInkMuted else GlassPalette.LightInkMuted

    GlassSurface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        isLightBackdrop = isLightWallpaper,
        alpha = 0.68f,
        glassSettings = prefs.glass,
        accentColor = accentColor,
        amoledDark = prefs.amoledDark,
        highContrast = prefs.highContrast,
        elevation = 24.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Glass Launcher", color = ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text("v${BuildConfig.VERSION_NAME} · Offline-first", color = inkMuted, fontSize = 11.5.sp)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, "Close", tint = ink)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SectionCard("Home Profiles", ink, isLightWallpaper, accentColor) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HomeProfileType.entries.forEach { profile ->
                            ChoiceChip(
                                label = profile.label,
                                selected = prefs.activeProfile == profile,
                                accentColor = accentColor,
                                ink = ink
                            ) {
                                onUpdatePrefs { it.copy(activeProfile = profile) }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onToggleEditMode(); onClose() }) {
                            Text("Edit Widgets", color = ink)
                        }
                        OutlinedButton(onClick = onOpenHiddenApps) {
                            Text("Hidden Apps (${prefs.hiddenAppIds.size})", color = ink)
                        }
                    }
                }

                SectionCard("Glass Engine", ink, isLightWallpaper, accentColor) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassStyle.entries.forEach { style ->
                            ChoiceChip(style.label, prefs.glass.style == style, accentColor, ink) {
                                onUpdatePrefs { it.copy(glass = it.glass.copy(style = style)) }
                            }
                        }
                    }
                    LabeledSlider("Opacity", prefs.glass.opacity, 0.1f..0.85f, ink, inkMuted) { v ->
                        onUpdatePrefs { it.copy(glass = it.glass.copy(opacity = v)) }
                    }
                    LabeledSlider("Edge Border", prefs.glass.borderWidthDp, 0f..3f, ink, inkMuted) { v ->
                        onUpdatePrefs { it.copy(glass = it.glass.copy(borderWidthDp = v)) }
                    }
                    LabeledSlider("Shadow", prefs.glass.shadowDp, 0f..24f, ink, inkMuted) { v ->
                        onUpdatePrefs { it.copy(glass = it.glass.copy(shadowDp = v)) }
                    }
                    ToggleRow("Living Glass (tilt highlight)", prefs.glass.livingGlassTilt, ink) { checked ->
                        onUpdatePrefs { it.copy(glass = it.glass.copy(livingGlassTilt = checked)) }
                    }
                    ToggleRow("Calm Fade (rare apps softer)", prefs.glass.calmFade, ink) { checked ->
                        onUpdatePrefs { it.copy(glass = it.glass.copy(calmFade = checked)) }
                    }
                    ToggleRow("Peek Folders (swipe up on folder)", prefs.glass.peekFolders, ink) { checked ->
                        onUpdatePrefs { it.copy(glass = it.glass.copy(peekFolders = checked)) }
                    }
                    ToggleRow("Orbit Dock (hold dock for arc)", prefs.glass.orbitDock, ink) { checked ->
                        onUpdatePrefs { it.copy(glass = it.glass.copy(orbitDock = checked)) }
                    }
                }

                SectionCard("Color, Clock & Icons", ink, isLightWallpaper, accentColor) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            ChoiceChip(mode.label, prefs.themeMode == mode, accentColor, ink) {
                                onUpdatePrefs { it.copy(themeMode = mode) }
                            }
                        }
                    }
                    ToggleRow("Wallpaper accent color", prefs.useWallpaperAccent, ink) { checked ->
                        onUpdatePrefs { it.copy(useWallpaperAccent = checked) }
                    }
                    ToggleRow("AMOLED pure black dark glass", prefs.amoledDark, ink) { checked ->
                        onUpdatePrefs { it.copy(amoledDark = checked) }
                    }
                    ToggleRow("High contrast accessibility", prefs.highContrast, ink) { checked ->
                        onUpdatePrefs { it.copy(highContrast = checked) }
                    }
                    Text("Clock style", color = inkMuted, fontSize = 12.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClockStyle.entries.forEach { cs ->
                            ChoiceChip(cs.label, prefs.clockStyle == cs, accentColor, ink) {
                                onUpdatePrefs { it.copy(clockStyle = cs) }
                            }
                        }
                    }
                    Text("Icon shape", color = inkMuted, fontSize = 12.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconShape.entries.forEach { shape ->
                            ChoiceChip(shape.label, prefs.iconShape == shape, accentColor, ink) {
                                onUpdatePrefs { it.copy(iconShape = shape) }
                            }
                        }
                    }
                }

                SectionCard("Layout & Sizing", ink, isLightWallpaper, accentColor) {
                    LabeledSlider("Columns (${prefs.columns})", prefs.columns.toFloat(), 3f..6f, ink, inkMuted) { v ->
                        onUpdatePrefs { it.copy(columns = v.toInt()) }
                    }
                    LabeledSlider("Side Margin (${prefs.sideMarginDp}dp)", prefs.sideMarginDp.toFloat(), 8f..36f, ink, inkMuted) { v ->
                        onUpdatePrefs { it.copy(sideMarginDp = v.toInt()) }
                    }
                    LabeledSlider("Dock Width", prefs.dockWidthFraction, 0.7f..1f, ink, inkMuted) { v ->
                        onUpdatePrefs { it.copy(dockWidthFraction = v) }
                    }
                    LabeledSlider("Search Width", prefs.searchWidthFraction, 0.7f..1f, ink, inkMuted) { v ->
                        onUpdatePrefs { it.copy(searchWidthFraction = v) }
                    }
                    LabeledSlider("Corner Radius (${prefs.cornerRadiusDp}dp)", prefs.cornerRadiusDp.toFloat(), 10f..36f, ink, inkMuted) { v ->
                        onUpdatePrefs { it.copy(cornerRadiusDp = v.toInt()) }
                    }
                    ToggleRow("Show app labels", prefs.showLabels, ink) { checked ->
                        onUpdatePrefs { it.copy(showLabels = checked) }
                    }
                    ToggleRow("One-hand mode", prefs.oneHandMode, ink) { checked ->
                        onUpdatePrefs { it.copy(oneHandMode = checked) }
                    }
                    ToggleRow("Reduce motion", prefs.reduceMotion, ink) { checked ->
                        onUpdatePrefs { it.copy(reduceMotion = checked) }
                    }
                    OutlinedButton(onClick = onResetLayout) {
                        Text("Reset Sizing & Layout", color = ink)
                    }
                }

                SectionCard("Built-in Glass Widgets", ink, isLightWallpaper, accentColor) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GlassWidgetType.entries.forEach { type ->
                            val enabled = prefs.widgets.any { it.type == type }
                            ChoiceChip(type.label, enabled, accentColor, ink) {
                                onToggleWidget(type)
                            }
                        }
                    }
                    ToggleRow("Opt-in weather (Open-Meteo)", prefs.weatherEnabled, ink) { checked ->
                        onUpdatePrefs { it.copy(weatherEnabled = checked) }
                        if (checked) onFetchWeatherNow()
                    }
                }

                SectionCard("Gestures", ink, isLightWallpaper, accentColor) {
                    GestureTrigger.entries.forEach { trigger ->
                        GestureRow(
                            trigger = trigger,
                            action = prefs.gestures[trigger] ?: GestureAction.NONE,
                            ink = ink,
                            accentColor = accentColor
                        ) { newAction ->
                            onUpdatePrefs {
                                it.copy(gestures = it.gestures.toMutableMap().apply { put(trigger, newAction) })
                            }
                        }
                    }
                }

                SectionCard("Privacy, Backup & Updates", ink, isLightWallpaper, accentColor) {
                    ToggleRow("Biometric lock for hidden apps", prefs.lockHiddenAppsWithBiometric, ink) { checked ->
                        onUpdatePrefs { it.copy(lockHiddenAppsWithBiometric = checked) }
                    }
                    ToggleRow("Notification dots", prefs.notificationDotsEnabled, ink) { checked ->
                        onUpdatePrefs { it.copy(notificationDotsEnabled = checked) }
                    }
                    ToggleRow("Lower effects in Battery Saver", prefs.autoLowEffectsBatterySaver, ink) { checked ->
                        onUpdatePrefs { it.copy(autoLowEffectsBatterySaver = checked) }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            runCatching {
                                ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                            }
                        }) { Text("Notification Access", color = ink) }
                        OutlinedButton(onClick = {
                            runCatching {
                                ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            }
                        }) { Text("Usage Access", color = ink) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onExportBackup) { Text("Copy Backup", color = ink) }
                        OutlinedButton(onClick = onImportBackupFromClipboard) { Text("Restore Backup", color = ink) }
                    }
                    Button(
                        onClick = onCheckUpdates,
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color(0xFF0A1929))
                    ) {
                        Text("Check for Updates")
                    }
                    if (!updateStatusText.isNullOrBlank()) {
                        Text(updateStatusText, color = inkMuted, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    ink: Color,
    isLightWallpaper: Boolean,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        isLightBackdrop = isLightWallpaper,
        alpha = 0.24f,
        accentColor = accentColor,
        elevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, accentColor: Color, ink: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accentColor.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(label, color = ink, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, ink: Color, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = ink, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    ink: Color,
    inkMuted: Color,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = ink, fontSize = 12.5.sp)
            Text("%.2f".format(value), color = inkMuted, fontSize = 11.5.sp)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun GestureRow(
    trigger: GestureTrigger,
    action: GestureAction,
    ink: Color,
    accentColor: Color,
    onSelect: (GestureAction) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(trigger.label, color = ink, fontSize = 12.5.sp)
        Box {
            Text(
                text = action.label,
                color = accentColor,
                fontSize = 12.5.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable { open = true }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                GestureAction.entries.forEach { opt ->
                    DropdownMenuItem(
                        text = { Text(opt.label) },
                        onClick = { onSelect(opt); open = false }
                    )
                }
            }
        }
    }
}
