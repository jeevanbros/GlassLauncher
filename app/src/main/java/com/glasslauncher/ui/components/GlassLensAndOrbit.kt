package com.glasslauncher.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.AppShortcutInfo
import com.glasslauncher.data.model.IconShape
import com.glasslauncher.ui.theme.GlassPalette
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GlassLensDialog(
    app: AppInfo,
    shortcuts: List<AppShortcutInfo>,
    currentLabel: String,
    isLightWallpaper: Boolean,
    accentColor: Color,
    onLaunchShortcut: (AppShortcutInfo) -> Unit,
    onOpenAppInfo: () -> Unit,
    onHideApp: () -> Unit,
    onRenameApp: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ink = if (isLightWallpaper) GlassPalette.DarkInk else GlassPalette.LightInk
    val inkMuted = if (isLightWallpaper) GlassPalette.DarkInkMuted else GlassPalette.LightInkMuted
    var renaming by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf(currentLabel) }

    Dialog(onDismissRequest = onDismiss) {
        GlassSurface(
            shape = RoundedCornerShape(26.dp),
            isLightBackdrop = isLightWallpaper,
            alpha = 0.62f,
            accentColor = accentColor,
            elevation = 22.dp
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(currentLabel, color = ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)

                if (renaming) {
                    TextField(
                        value = draftName,
                        onValueChange = { draftName = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Save",
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                onRenameApp(draftName.trim())
                                renaming = false
                                onDismiss()
                            }.padding(8.dp)
                        )
                    }
                }

                if (shortcuts.isNotEmpty()) {
                    Text("Shortcuts", color = inkMuted, fontSize = 11.5.sp)
                    shortcuts.forEach { s ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLaunchShortcut(s)
                                    onDismiss()
                                }
                                .padding(vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = accentColor, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(s.shortLabel, color = ink, fontSize = 14.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().clickable { renaming = !renaming }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Edit, null, tint = inkMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Rename label", color = ink, fontSize = 14.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onHideApp(); onDismiss() }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.VisibilityOff, null, tint = inkMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Hide app", color = ink, fontSize = 14.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenAppInfo(); onDismiss() }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Info, null, tint = inkMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("App info", color = ink, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun OrbitDockOverlay(
    favorites: List<AppInfo>,
    iconShape: IconShape,
    isLightWallpaper: Boolean,
    onLaunchApp: (AppInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val shown = favorites.take(5)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        GlassSurface(
            modifier = Modifier
                .size(width = 320.dp, height = 180.dp),
            shape = RoundedCornerShape(90.dp),
            isLightBackdrop = isLightWallpaper,
            alpha = 0.44f,
            elevation = 16.dp
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.BottomCenter) {
                val count = shown.size.coerceAtLeast(1)
                shown.forEachIndexed { idx, app ->
                    val frac = if (count == 1) 0.5f else idx.toFloat() / (count - 1).toFloat()
                    val angleRad = Math.toRadians(160.0 - frac * 140.0)
                    val radiusPx = 280f
                    val ox = (cos(angleRad) * radiusPx).roundToInt()
                    val oy = -(sin(angleRad) * radiusPx * 0.72f).roundToInt()
                    AppIconItem(
                        app = app,
                        showLabel = false,
                        isLightWallpaper = isLightWallpaper,
                        iconShape = iconShape,
                        iconSize = 50.dp,
                        onClick = {
                            onLaunchApp(app)
                            onDismiss()
                        },
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .offset { IntOffset(ox, oy) }
                    )
                }
            }
        }
    }
}
