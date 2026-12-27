package com.abdurrahman.arguardian.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

data class DeviceStatus(val batteryPercent: Int = 0, val isCharging: Boolean = false, val isDeviceOnline: Boolean = false)

fun readCurrentDeviceStatus(context: Context): DeviceStatus {
    val bi = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val lvl = bi?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val sc = bi?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val pct = if (lvl >= 0 && sc > 0) (lvl * 100) / sc else 0
    val st = bi?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val chg = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val caps = cm.activeNetwork?.let { cm.getNetworkCapabilities(it) }
    val online = caps != null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
    return DeviceStatus(pct, chg, online)
}

@Composable
fun rememberDeviceStatus(): DeviceStatus {
    val context = LocalContext.current
    var status by remember { mutableStateOf(readCurrentDeviceStatus(context)) }
    DisposableEffect(context) {
        val r = object : BroadcastReceiver() { override fun onReceive(c: Context?, i: Intent?) { status = readCurrentDeviceStatus(context) } }
        context.registerReceiver(r, IntentFilter(Intent.ACTION_BATTERY_CHANGED).apply { addAction(Intent.ACTION_POWER_CONNECTED); addAction(Intent.ACTION_POWER_DISCONNECTED) })
        onDispose { try { context.unregisterReceiver(r) } catch (_: Exception) {} }
    }
    return status
}
