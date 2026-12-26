package com.example.data.system

import android.Manifest
import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.example.data.model.SystemStats
import java.util.Locale

class SystemStatsRepository(private val context: Context) {

    fun snapshot(): SystemStats {
        val battery = readBattery()
        val (ramUsed, ramTotal) = readRam()
        val (storageUsed, storageTotal) = readStorage()
        val (wifiConnected, netLabel) = readNetwork()
        val (btEnabled, hasBtPerm) = readBluetooth()

        val manufacturer = Build.MANUFACTURER.orEmpty()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        val rawModel = Build.MODEL.orEmpty()
        val fullModel = if (rawModel.startsWith(manufacturer, ignoreCase = true)) {
            rawModel
        } else {
            "$manufacturer $rawModel".trim()
        }

        val kernel = System.getProperty("os.version").orEmpty().ifBlank { Build.DISPLAY.orEmpty() }

        return SystemStats(
            deviceModel = fullModel.ifBlank { "Android Device" },
            androidVersion = Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT.toString(),
            sdkInt = Build.VERSION.SDK_INT,
            kernelVersion = kernel.take(24),
            buildId = Build.DISPLAY.orEmpty().take(20),
            uptimeFormatted = formatUptime(SystemClock.elapsedRealtime()),
            batteryPercent = battery.first,
            isCharging = battery.second,
            ramUsedBytes = ramUsed,
            ramTotalBytes = ramTotal,
            storageUsedBytes = storageUsed,
            storageTotalBytes = storageTotal,
            isWifiConnected = wifiConnected,
            isBluetoothEnabled = btEnabled,
            hasBluetoothPermission = hasBtPerm,
            activeNetworkLabel = netLabel
        )
    }

    private fun readBattery(): Pair<Int, Boolean> {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return pct to charging
    }

    private fun readRam(): Pair<Long, Long> {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                ?: return 0L to 1L
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            val total = info.totalMem.coerceAtLeast(1L)
            val used = (total - info.availMem).coerceAtLeast(0L)
            used to total
        } catch (_: Throwable) {
            0L to 1L
        }
    }

    private fun readStorage(): Pair<Long, Long> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes.coerceAtLeast(1L)
            val available = stat.availableBytes.coerceAtLeast(0L)
            val used = (total - available).coerceAtLeast(0L)
            used to total
        } catch (_: Throwable) {
            0L to 1L
        }
    }

    private fun readNetwork(): Pair<Boolean, String> {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false to "offline"
            val network = cm.activeNetwork ?: return false to "offline"
            val caps = cm.getNetworkCapabilities(network) ?: return false to "offline"
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true to "wlan0"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> false to "lte0"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true to "eth0"
                else -> false to "online"
            }
        } catch (_: Throwable) {
            false to "offline"
        }
    }

    private fun readBluetooth(): Pair<Boolean, Boolean> {
        val hasPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        if (!hasPerm) return false to false

        return try {
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val enabled = bm?.adapter?.isEnabled == true
            enabled to true
        } catch (_: SecurityException) {
            false to false
        } catch (_: Throwable) {
            false to true
        }
    }

    companion object {
        fun formatUptime(elapsedMs: Long): String {
            val totalMinutes = (elapsedMs / 60_000L).coerceAtLeast(0L)
            val days = totalMinutes / (60 * 24)
            val hours = (totalMinutes % (60 * 24)) / 60
            val minutes = totalMinutes % 60
            return buildString {
                if (days > 0) append("${days}d ")
                if (hours > 0 || days > 0) append("${hours}h ")
                append("${minutes}m")
            }.trim()
        }

        fun formatGigabytes(bytes: Long): String {
            val gb = bytes / (1024.0 * 1024.0 * 1024.0)
            return String.format(Locale.US, "%.1fG", gb)
        }
    }
}
