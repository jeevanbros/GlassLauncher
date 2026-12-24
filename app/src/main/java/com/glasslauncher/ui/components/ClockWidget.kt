package com.glasslauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.R
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.GlassSettings
import com.glasslauncher.data.model.SystemStatus
import com.glasslauncher.ui.theme.GlassPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ClockHeader(
    status: SystemStatus,
    clockStyle: ClockStyle = ClockStyle.MINIMAL,
    weatherLabel: String = "",
    glassSettings: GlassSettings? = null,
    accentColor: Color = GlassPalette.AccentDefault,
    modifier: Modifier = Modifier
) {
    val date = remember(status.timeMillis) { Date(status.timeMillis) }
    val cal = remember(status.timeMillis) { Calendar.getInstance().apply { time = date } }
    val timeText = remember(status.timeMillis) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(date) }
    val hourText = remember(status.timeMillis) { SimpleDateFormat("HH", Locale.getDefault()).format(date) }
    val minText = remember(status.timeMillis) { SimpleDateFormat("mm", Locale.getDefault()).format(date) }
    val dateText = remember(status.timeMillis) { SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(date) }
    val alarmText = remember(status.nextAlarmMillis) {
        status.nextAlarmMillis?.let { SimpleDateFormat("EEE HH:mm", Locale.getDefault()).format(Date(it)) }
    }

    val primaryColor = if (status.isLightWallpaper) GlassPalette.DarkInk else GlassPalette.LightInk
    val secondaryColor = if (status.isLightWallpaper) GlassPalette.DarkInkMuted else GlassPalette.LightInkMuted
    val shadowColor = if (status.isLightWallpaper) Color.White.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.48f)

    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        when (clockStyle) {
            ClockStyle.MINIMAL -> Text(
                text = timeText,
                style = TextStyle(
                    color = primaryColor,
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-2).sp,
                    shadow = Shadow(shadowColor, Offset(0f, 3f), 10f)
                )
            )
            ClockStyle.STACKED -> Column {
                Text(
                    text = hourText,
                    style = TextStyle(
                        color = primaryColor,
                        fontSize = 54.sp,
                        lineHeight = 52.sp,
                        fontWeight = FontWeight.SemiBold,
                        shadow = Shadow(shadowColor, Offset(0f, 3f), 10f)
                    )
                )
                Text(
                    text = minText,
                    style = TextStyle(
                        color = accentColor,
                        fontSize = 54.sp,
                        lineHeight = 50.sp,
                        fontWeight = FontWeight.Light,
                        shadow = Shadow(shadowColor, Offset(0f, 3f), 10f)
                    )
                )
            }
            ClockStyle.ANALOG -> AnalogGlassClock(
                hour = cal.get(Calendar.HOUR),
                minute = cal.get(Calendar.MINUTE),
                color = primaryColor,
                accentColor = accentColor
            )
            ClockStyle.WORD -> Text(
                text = timeToWords(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE)),
                style = TextStyle(
                    color = primaryColor,
                    fontSize = 34.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.Light,
                    shadow = Shadow(shadowColor, Offset(0f, 2f), 8f)
                )
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        GlassSurface(
            isLightBackdrop = status.isLightWallpaper,
            shape = RoundedCornerShape(16.dp),
            alpha = 0.22f,
            elevation = 6.dp,
            glassSettings = glassSettings,
            accentColor = accentColor
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = dateText,
                    color = primaryColor,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (status.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = null,
                        tint = secondaryColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(text = "${status.batteryPercent}%", color = secondaryColor, fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = null,
                        tint = secondaryColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(text = alarmText ?: stringResource(R.string.no_alarm), color = secondaryColor, fontSize = 12.sp)
                }
                if (weatherLabel.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(text = weatherLabel, color = secondaryColor, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalogGlassClock(hour: Int, minute: Int, color: Color, accentColor: Color) {
    Canvas(modifier = Modifier.size(88.dp)) {
        val radius = size.minDimension / 2f
        val center = Offset(radius, radius)
        drawCircle(color = color.copy(alpha = 0.35f), radius = radius - 2f, style = Stroke(2.5f))
        val hourAngle = Math.toRadians(((hour % 12) + minute / 60.0) * 30.0 - 90.0)
        val minAngle = Math.toRadians(minute * 6.0 - 90.0)
        drawLine(
            color = color,
            start = center,
            end = Offset(
                center.x + (radius * 0.48f * cos(hourAngle)).toFloat(),
                center.y + (radius * 0.48f * sin(hourAngle)).toFloat()
            ),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = accentColor,
            start = center,
            end = Offset(
                center.x + (radius * 0.72f * cos(minAngle)).toFloat(),
                center.y + (radius * 0.72f * sin(minAngle)).toFloat()
            ),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
        drawCircle(color = color, radius = 4f, center = center)
    }
}

private fun timeToWords(hour24: Int, minute: Int): String {
    val words = listOf(
        "twelve", "one", "two", "three", "four", "five",
        "six", "seven", "eight", "nine", "ten", "eleven"
    )
    val h = words[hour24 % 12].replaceFirstChar { it.uppercase() }
    val next = words[(hour24 + 1) % 12]
    return when {
        minute < 5 -> "$h o'clock"
        minute < 15 -> "Ten past $h"
        minute < 25 -> "Quarter past $h"
        minute < 35 -> "Half past $h"
        minute < 45 -> "Twenty to $next"
        minute < 55 -> "Quarter to $next"
        else -> "Almost $next"
    }
}
