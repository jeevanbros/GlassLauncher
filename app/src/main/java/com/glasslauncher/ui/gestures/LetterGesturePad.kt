package com.glasslauncher.ui.gestures

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.ui.components.GlassSurface
import com.glasslauncher.ui.theme.GlassPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LetterGesturePadDialog(
    apps: List<AppInfo>,
    letterShortcuts: Map<String, String>,
    isLightWallpaper: Boolean,
    accentColor: Color,
    onLaunchApp: (AppInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val points = remember { mutableStateListOf<Offset>() }
    var matchedLetter by remember { mutableStateOf<String?>(null) }
    val ink = if (isLightWallpaper) GlassPalette.DarkInk else GlassPalette.LightInk
    val inkMuted = if (isLightWallpaper) GlassPalette.DarkInkMuted else GlassPalette.LightInkMuted

    Dialog(onDismissRequest = onDismiss) {
        GlassSurface(
            shape = RoundedCornerShape(28.dp),
            isLightBackdrop = isLightWallpaper,
            alpha = 0.62f,
            accentColor = accentColor
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Draw a letter or tap", color = ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = matchedLetter?.let { "Matched: $it" } ?: "Matches assigned app or first letter",
                    color = inkMuted,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(10.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = {
                                    points.clear()
                                    points.add(it)
                                },
                                onDrag = { change, _ -> points.add(change.position) },
                                onDragEnd = {
                                    val letter = classifyStroke(points.toList())
                                    matchedLetter = letter
                                    val assignedId = letterShortcuts[letter]
                                    val target = apps.firstOrNull { it.id == assignedId }
                                        ?: apps.firstOrNull { it.label.startsWith(letter, ignoreCase = true) }
                                    if (target != null) {
                                        onLaunchApp(target)
                                        onDismiss()
                                    }
                                }
                            )
                        }
                ) {
                    if (points.size > 1) {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            points.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = path,
                            color = accentColor,
                            style = Stroke(width = 8f, cap = StrokeCap.Round)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ('A'..'Z').forEach { ch ->
                        val s = ch.toString()
                        val hasApp = letterShortcuts.containsKey(s) ||
                            apps.any { it.label.startsWith(s, ignoreCase = true) }
                        if (hasApp) {
                            Text(
                                text = s,
                                color = if (letterShortcuts.containsKey(s)) accentColor else ink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.1f))
                                    .clickable {
                                        val assignedId = letterShortcuts[s]
                                        val target = apps.firstOrNull { it.id == assignedId }
                                            ?: apps.firstOrNull { it.label.startsWith(s, ignoreCase = true) }
                                        if (target != null) {
                                            onLaunchApp(target)
                                            onDismiss()
                                        }
                                    }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Close", color = accentColor) }
                }
            }
        }
    }
}

private fun classifyStroke(points: List<Offset>): String {
    if (points.size < 4) return "A"
    val minX = points.minOf { it.x }
    val maxX = points.maxOf { it.x }
    val minY = points.minOf { it.y }
    val maxY = points.maxOf { it.y }
    val w = (maxX - minX).coerceAtLeast(1f)
    val h = (maxY - minY).coerceAtLeast(1f)
    val ratio = w / h
    val start = points.first()
    val end = points.last()
    val closed = kotlin.math.hypot((start.x - end.x).toDouble(), (start.y - end.y).toDouble()) < minOf(w, h) * 0.45
    return when {
        closed -> "O"
        ratio < 0.35f -> "I"
        ratio > 2.2f -> "M"
        start.y < end.y && start.x < end.x -> "L"
        start.y > end.y && start.x < end.x -> "V"
        else -> "C"
    }
}
