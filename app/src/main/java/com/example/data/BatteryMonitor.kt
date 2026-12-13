package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.example.model.BatteryTelemetry
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Streams real Android battery telemetry (API 24 / Android 7.0+ compatible)
 * using the sticky ACTION_BATTERY_CHANGED broadcast — no special permissions needed.
 */
fun observeBatteryTelemetry(context: Context): Flow<BatteryTelemetry> = callbackFlow {
  fun parseIntent(intent: Intent?): BatteryTelemetry {
    if (intent == null) return BatteryTelemetry()
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 82)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
    val pct = ((level * 100f) / scale).toInt().coerceIn(0, 100)

    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val isCharging =
      status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL

    val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
    val pluggedLabel =
      when (plugged) {
        BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
        BatteryManager.BATTERY_PLUGGED_USB -> "USB Power"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
        else -> if (isCharging) "Fast Charge" else "Battery"
      }

    val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4250).coerceAtLeast(3000)
    val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 310)
    val temperatureC = tempTenths / 10f

    return BatteryTelemetry(
      level = pct,
      isCharging = isCharging,
      pluggedLabel = pluggedLabel,
      voltageMv = voltageMv,
      temperatureC = temperatureC,
    )
  }

  val receiver =
    object : BroadcastReceiver() {
      override fun onReceive(ctx: Context?, intent: Intent?) {
        trySend(parseIntent(intent))
      }
    }

  val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
  val sticky = runCatching { context.registerReceiver(receiver, filter) }.getOrNull()
  trySend(parseIntent(sticky))

  awaitClose { runCatching { context.unregisterReceiver(receiver) } }
}
