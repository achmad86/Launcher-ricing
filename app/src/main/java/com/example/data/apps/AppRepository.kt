package com.example.data.apps

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.data.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        resolveInfos
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != context.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val cls = info.activityInfo.name
                val label = runCatching { info.loadLabel(pm)?.toString().orEmpty() }
                    .getOrDefault(pkg)
                    .ifBlank { pkg }
                val icon = runCatching { info.loadIcon(pm) }.getOrNull()
                InstalledApp(
                    label = label,
                    packageName = pkg,
                    componentName = cls,
                    icon = icon
                )
            }
            .distinctBy { "${it.packageName}/${it.componentName}" }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun pickDefaultDockPackages(apps: List<InstalledApp>): List<String> {
        val preferredKeywords = listOf(
            listOf("dialer", "phone", "telecom"),
            listOf("messaging", "messages", "mms", "sms"),
            listOf("chrome", "browser", "firefox", "webview"),
            listOf("camera"),
            listOf("settings")
        )
        val picked = mutableListOf<String>()
        for (keywords in preferredKeywords) {
            val match = apps.firstOrNull { app ->
                app.packageName !in picked && keywords.any { kw ->
                    app.packageName.contains(kw, ignoreCase = true) ||
                        app.label.contains(kw, ignoreCase = true)
                }
            }
            if (match != null) picked.add(match.packageName)
        }
        if (picked.size < 4) {
            apps.forEach { app ->
                if (picked.size < 4 && app.packageName !in picked) {
                    picked.add(app.packageName)
                }
            }
        }
        return picked.take(4)
    }

    fun launchApp(app: InstalledApp): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.componentName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(fallback) }.isSuccess
            } else {
                false
            }
        } catch (_: SecurityException) {
            false
        }
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openDefaultHomeSettings() {
        val homeSettings = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(homeSettings) }.isFailure) {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
        }
    }

    fun openNotificationListenerSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openWifiSettings() {
        val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openBluetoothSettings() {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
