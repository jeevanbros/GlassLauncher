package com.glasslauncher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.glasslauncher.data.model.AppFolder
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.FolderShape
import com.glasslauncher.data.model.IconShape
import com.glasslauncher.ui.theme.GlassPalette

fun FolderShape.toComposeShape(): Shape = when (this) {
    FolderShape.ROUNDED -> RoundedCornerShape(16.dp)
    FolderShape.CIRCLE -> CircleShape
    FolderShape.SQUIRCLE -> RoundedCornerShape(22.dp)
    FolderShape.PILL -> RoundedCornerShape(28.dp)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderIconItem(
    folder: AppFolder,
    folderApps: List<AppInfo>,
    showLabel: Boolean,
    isLightWallpaper: Boolean,
    peekEnabled: Boolean,
    onOpen: () -> Unit,
    onPeekLaunchFirst: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ink = if (isLightWallpaper) GlassPalette.DarkInk else GlassPalette.LightInk
    Column(
        modifier = modifier
            .pointerInput(peekEnabled, folderApps) {
                if (!peekEnabled) return@pointerInput
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -22f && folderApps.isNotEmpty()) {
                        onPeekLaunchFirst()
                    }
                }
            }
            .combinedClickable(onClick = onOpen, onLongClick = onLongClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(folder.shape.toComposeShape())
                .background(Color(folder.colorArgb.toInt())),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = folder.name,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(28.dp)
            )
        }
        if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = folder.name,
                color = ink,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FolderDialog(
    folder: AppFolder,
    apps: List<AppInfo>,
    iconShape: IconShape,
    isLightWallpaper: Boolean,
    onLaunchApp: (AppInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val ink = if (isLightWallpaper) GlassPalette.DarkInk else GlassPalette.LightInk
    Dialog(onDismissRequest = onDismiss) {
        GlassSurface(
            shape = RoundedCornerShape(28.dp),
            isLightBackdrop = isLightWallpaper,
            alpha = 0.56f,
            elevation = 20.dp
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(folder.name, color = ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("${apps.size}", color = ink.copy(alpha = 0.65f), fontSize = 13.sp)
                }
                Spacer(Modifier.height(14.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(apps, key = { it.id }) { app ->
                        AppIconItem(
                            app = app,
                            showLabel = true,
                            isLightWallpaper = isLightWallpaper,
                            iconShape = iconShape,
                            onClick = {
                                onLaunchApp(app)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}
