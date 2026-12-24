package com.glasslauncher.data.repository

import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import android.os.Process
import com.glasslauncher.data.model.SystemStatus
import java.util.Calendar

class SystemStatusRepository(private val context: Context) {

    fun snapshot(stepsToday: Int = 0): SystemStatus {
        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) (level * 100f / scale).toInt() else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val nextAlarm = alarmManager.nextAlarmClock?.triggerTime

        val wallpaperManager = WallpaperManager.getInstance(context)
        val colors = runCatching {
            wallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        }.getOrNull()

        val isLight = if (colors != null) {
            (colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
        } else {
            false
        }

        return SystemStatus(
            timeMillis = System.currentTimeMillis(),
            batteryPercent = percent,
            isCharging = charging,
            isPowerSaveMode = powerManager.isPowerSaveMode,
            nextAlarmMillis = nextAlarm,
            isLightWallpaper = isLight,
            wallpaperAccentArgb = colors?.primaryColor?.toArgb(),
            stepsToday = stepsToday,
            screenTimeMinutesToday = loadTodayScreenTimeMinutes()
        )
    }

    private fun loadTodayScreenTimeMinutes(): Int {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        if (mode != AppOpsManager.MODE_ALLOWED) return 0
        return runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val stats = usm.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                cal.timeInMillis,
                System.currentTimeMillis()
            )
            val totalMs = stats.sumOf { it.totalTimeInForeground }
            (totalMs / 60_000L).toInt()
        }.getOrDefault(0)
    }
}
