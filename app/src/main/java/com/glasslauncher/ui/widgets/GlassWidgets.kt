package com.glasslauncher.ui.widgets

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.CountdownItem
import com.glasslauncher.data.model.FocusModeState
import com.glasslauncher.data.model.GlassSettings
import com.glasslauncher.data.model.GlassWidgetType
import com.glasslauncher.data.model.PlacedWidget
import com.glasslauncher.data.model.SystemStatus
import com.glasslauncher.data.model.TodoItem
import com.glasslauncher.data.repository.TiltOffset
import com.glasslauncher.ui.components.GlassSurface
import com.glasslauncher.ui.theme.GlassPalette
import java.util.concurrent.TimeUnit
import android.view.KeyEvent

@Composable
fun GlassWidgetCard(
    widget: PlacedWidget,
    status: SystemStatus,
    focusMode: FocusModeState,
    todos: List<TodoItem>,
    countdowns: List<CountdownItem>,
    weatherLabel: String,
    cornerRadiusDp: Int,
    glassSettings: GlassSettings,
    accentColor: Color,
    isLightWallpaper: Boolean,
    amoledDark: Boolean,
    highContrast: Boolean,
    tiltOffset: TiltOffset,
    editMode: Boolean,
    onToggleFocus: (Int) -> Unit,
    onAddTodo: (String) -> Unit,
    onToggleTodo: (String) -> Unit,
    onDeleteTodo: (String) -> Unit,
    onResizeHeight: (Int) -> Unit,
    onRemoveWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    val ink = if (isLightWallpaper) GlassPalette.DarkInk else GlassPalette.LightInk
    val inkMuted = if (isLightWallpaper) GlassPalette.DarkInkMuted else GlassPalette.LightInkMuted

    GlassSurface(
        modifier = modifier
            .fillMaxWidth(widget.widthFraction.coerceIn(0.5f, 1f))
            .height(widget.heightDp.coerceIn(72, 240).dp),
        shape = RoundedCornerShape(cornerRadiusDp.dp),
        isLightBackdrop = isLightWallpaper,
        alpha = glassSettings.opacity,
        glassSettings = glassSettings,
        accentColor = accentColor,
        amoledDark = amoledDark,
        highContrast = highContrast,
        tiltOffset = tiltOffset
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp)) {
            when (widget.type) {
                GlassWidgetType.GLANCE -> Column(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (focusMode.enabled) "Focus Active" else "Ready for the day",
                        color = ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = buildString {
                            append("Battery ${status.batteryPercent}%")
                            if (status.isPowerSaveMode) append(" · Saver")
                            if (weatherLabel.isNotBlank()) append(" · $weatherLabel")
                        },
                        color = inkMuted,
                        fontSize = 12.sp
                    )
                }

                GlassWidgetType.MUSIC -> Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MusicNote, null, tint = accentColor, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Media Control", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Controls active player", color = inkMuted, fontSize = 11.sp)
                        }
                    }
                    Row {
                        IconButton(onClick = { dispatchMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_PREVIOUS) }) {
                            Icon(Icons.Rounded.SkipPrevious, "Previous", tint = ink)
                        }
                        IconButton(onClick = { dispatchMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) }) {
                            Icon(Icons.Rounded.PlayArrow, "Play/Pause", tint = accentColor)
                        }
                        IconButton(onClick = { dispatchMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_NEXT) }) {
                            Icon(Icons.Rounded.SkipNext, "Next", tint = ink)
                        }
                    }
                }

                GlassWidgetType.FOCUS_TIMER -> {
                    val remainingMin = if (focusMode.enabled && focusMode.endTimeMillis > status.timeMillis) {
                        TimeUnit.MILLISECONDS.toMinutes(focusMode.endTimeMillis - status.timeMillis).coerceAtLeast(1)
                    } else 0L
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Timer, null, tint = accentColor, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Focus Mode", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    if (focusMode.enabled) "${remainingMin}m remaining" else "Tap to start 25m",
                                    color = inkMuted,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                        TextButton(onClick = { onToggleFocus(25) }) {
                            Icon(
                                if (focusMode.enabled) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                null,
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (focusMode.enabled) "Stop" else "Start", color = accentColor)
                        }
                    }
                }

                GlassWidgetType.QUICK_TOGGLES -> QuickTogglesContent(ctx, ink, inkMuted, accentColor)

                GlassWidgetType.TODO -> TodoWidgetContent(
                    todos = todos,
                    ink = ink,
                    inkMuted = inkMuted,
                    accentColor = accentColor,
                    onAddTodo = onAddTodo,
                    onToggleTodo = onToggleTodo,
                    onDeleteTodo = onDeleteTodo
                )

                GlassWidgetType.COUNTDOWN -> {
                    val item = countdowns.firstOrNull()
                    val days = item?.let {
                        TimeUnit.MILLISECONDS.toDays((it.targetEpochMillis - status.timeMillis).coerceAtLeast(0L))
                    } ?: 0L
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(item?.title ?: "Countdown", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("On-device milestone", color = inkMuted, fontSize = 11.sp)
                        }
                        Text("${days}d", color = accentColor, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                GlassWidgetType.STEPS -> Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.DirectionsWalk, null, tint = accentColor, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Steps", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Since launcher start", color = inkMuted, fontSize = 11.sp)
                        }
                    }
                    Text("${status.stepsToday}", color = ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                }

                GlassWidgetType.SCREEN_TIME -> {
                    val h = status.screenTimeMinutesToday / 60
                    val m = status.screenTimeMinutesToday % 60
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.HourglassTop, null, tint = accentColor, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Screen Time", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    if (status.screenTimeMinutesToday > 0) "Today's usage" else "Grant Usage Access in Settings",
                                    color = inkMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Text("${h}h ${m}m", color = ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (editMode) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Remove widget",
                    tint = Color(0xFFFF7A7A),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .clickable(onClick = onRemoveWidget)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .width(44.dp)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.8f))
                        .pointerInput(widget.heightDp) {
                            detectVerticalDragGestures { _, dragAmount ->
                                onResizeHeight((widget.heightDp + (dragAmount * 0.45f).toInt()).coerceIn(72, 240))
                            }
                        }
                )
            }
        }
    }
}

@Composable
private fun QuickTogglesContent(ctx: Context, ink: Color, inkMuted: Color, accentColor: Color) {
    var torchOn by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuickTogglePill("Wi-Fi", Icons.Rounded.Wifi, false, ink, inkMuted, accentColor) {
            runCatching {
                ctx.startActivity(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
        QuickTogglePill("BT", Icons.Rounded.Bluetooth, false, ink, inkMuted, accentColor) {
            runCatching {
                ctx.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
        QuickTogglePill("Torch", Icons.Rounded.FlashlightOn, torchOn, ink, inkMuted, accentColor) {
            val next = !torchOn
            runCatching {
                val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
                val id = cm.cameraIdList.firstOrNull()
                if (id != null) {
                    cm.setTorchMode(id, next)
                    torchOn = next
                }
            }
        }
        QuickTogglePill("Sound", Icons.Rounded.VolumeUp, false, ink, inkMuted, accentColor) {
            runCatching {
                ctx.startActivity(Intent(Settings.Panel.ACTION_VOLUME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }
}

@Composable
private fun QuickTogglePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    ink: Color,
    inkMuted: Color,
    accentColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) accentColor.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(icon, label, tint = if (active) accentColor else ink, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, color = if (active) ink else inkMuted, fontSize = 10.5.sp)
    }
}

@Composable
private fun TodoWidgetContent(
    todos: List<TodoItem>,
    ink: Color,
    inkMuted: Color,
    accentColor: Color,
    onAddTodo: (String) -> Unit,
    onToggleTodo: (String) -> Unit,
    onDeleteTodo: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = draft,
                onValueChange = { draft = it },
                singleLine = true,
                textStyle = TextStyle(color = ink, fontSize = 12.5.sp),
                cursorBrush = SolidColor(accentColor),
                decorationBox = { inner ->
                    Box(modifier = Modifier.weight(1f)) {
                        if (draft.isEmpty()) Text("Add note / task…", color = inkMuted, fontSize = 12.5.sp)
                        inner()
                    }
                },
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Rounded.Add,
                "Add",
                tint = accentColor,
                modifier = Modifier
                    .size(20.dp)
                    .clickable {
                        if (draft.isNotBlank()) {
                            onAddTodo(draft.trim())
                            draft = ""
                        }
                    }
            )
        }
        todos.take(3).forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    if (item.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    null,
                    tint = if (item.done) accentColor else inkMuted,
                    modifier = Modifier.size(16.dp).clickable { onToggleTodo(item.id) }
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = item.text,
                    color = if (item.done) inkMuted else ink,
                    fontSize = 12.sp,
                    textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Rounded.Delete,
                    null,
                    tint = inkMuted.copy(alpha = 0.7f),
                    modifier = Modifier.size(14.dp).clickable { onDeleteTodo(item.id) }
                )
            }
        }
    }
}

private fun dispatchMediaKey(ctx: Context, keyCode: Int) {
    runCatching {
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }
}
