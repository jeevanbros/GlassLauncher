package com.glasslauncher.data.repository

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.AppShortcutInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class AppRepository(private val context: Context) {

    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
    private val packageManager = context.packageManager

    suspend fun loadApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val usageMap = loadUsageMapIfPermitted()
        val myHandle = Process.myUserHandle()
        val results = mutableListOf<AppInfo>()

        val profiles = runCatching { userManager.userProfiles }.getOrDefault(listOf(myHandle))
        for (profile in profiles) {
            val serial = runCatching { userManager.getSerialNumberForUser(profile) }.getOrDefault(0L)
            val isWork = profile != myHandle
            val activities = runCatching {
                launcherApps.getActivityList(null, profile)
            }.getOrDefault(emptyList())

            for (info in activities) {
                val component = info.componentName
                if (component.packageName == context.packageName) continue
                val appId = "${component.flattenToShortString()}@$serial"
                val installTime = runCatching {
                    val infoPkg = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        packageManager.getPackageInfo(
                            component.packageName,
                            PackageManager.PackageInfoFlags.of(0)
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        packageManager.getPackageInfo(component.packageName, 0)
                    }
                    infoPkg.firstInstallTime
                }.getOrDefault(info.firstInstallTime)

                val icon = runCatching {
                    info.getBadgedIcon(0)
                }.getOrNull()

                results += AppInfo(
                    id = appId,
                    label = info.label?.toString().orEmpty().ifBlank { component.packageName },
                    packageName = component.packageName,
                    className = component.className,
                    componentName = component,
                    userHandle = profile,
                    userSerialNumber = serial,
                    isWorkProfile = isWork,
                    installTimeMillis = installTime,
                    usageTimeMillis = usageMap[component.packageName] ?: 0L,
                    icon = icon
                )
            }
        }

        results.sortedBy { it.label.lowercase() }
    }

    fun launchApp(app: AppInfo): Boolean {
        return runCatching {
            launcherApps.startMainActivity(app.componentName, app.userHandle, null, null)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(app: AppInfo): Boolean {
        return runCatching {
            launcherApps.startAppDetailsActivity(app.componentName, app.userHandle, null, null)
            true
        }.getOrDefault(false)
    }

    fun getAppShortcuts(app: AppInfo): List<AppShortcutInfo> {
        if (!launcherApps.hasShortcutHostPermission()) return emptyList()
        return runCatching {
            val query = LauncherApps.ShortcutQuery().apply {
                setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                )
                setPackage(app.packageName)
            }
            launcherApps.getShortcuts(query, app.userHandle)
                ?.take(5)
                ?.map { info ->
                    AppShortcutInfo(
                        id = info.id,
                        packageName = info.`package`,
                        shortLabel = info.shortLabel?.toString().orEmpty().ifBlank { info.id },
                        longLabel = info.longLabel?.toString().orEmpty(),
                        userHandle = info.userHandle
                    )
                } ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun launchShortcut(shortcut: AppShortcutInfo): Boolean {
        return runCatching {
            launcherApps.startShortcut(
                shortcut.packageName,
                shortcut.id,
                null,
                null,
                shortcut.userHandle
            )
            true
        }.getOrDefault(false)
    }

    fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun loadUsageMapIfPermitted(): Map<String, Long> {
        if (!hasUsageAccess()) return emptyMap()
        return runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val end = System.currentTimeMillis()
            val start = end - TimeUnit.DAYS.toMillis(30)
            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_MONTHLY, start, end)
            stats.groupBy { it.packageName }
                .mapValues { (_, list) -> list.sumOf { it.totalTimeInForeground } }
        }.getOrDefault(emptyMap())
    }
}
