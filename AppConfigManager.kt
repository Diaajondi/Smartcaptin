package com.example.jeenysmartcaptain.config

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppConfigManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("smart_captain_prefs", Context.MODE_PRIVATE)

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", false)
        set(value) = prefs.edit().putBoolean("is_logged_in", value).apply()

    var captainPhone: String
        get() = prefs.getString("captain_phone", "") ?: ""
        set(value) = prefs.edit().putString("captain_phone", value).apply()

    var isAutoAcceptEnabled: Boolean
        get() = prefs.getBoolean("auto_accept_enabled", true)
        set(value) = prefs.edit().putBoolean("auto_accept_enabled", value).apply()

    var isAutoRejectEnabled: Boolean
        get() = prefs.getBoolean("auto_reject_enabled", false)
        set(value) = prefs.edit().putBoolean("auto_reject_enabled", value).apply()

    var minPriceJod: Double
        get() = prefs.getFloat("min_price_jod", 1.80f).toDouble()
        set(value) = prefs.edit().putFloat("min_price_jod", value.toFloat()).apply()

    var maxArrivalMinutes: Int
        get() = prefs.getInt("max_arrival_minutes", 6)
        set(value) = prefs.edit().putInt("max_arrival_minutes", value).apply()

    var maxDistanceKm: Double
        get() = prefs.getFloat("max_distance_km", 4.5f).toDouble()
        set(value) = prefs.edit().putFloat("max_distance_km", value.toFloat()).apply()

    var acceptedCount: Int
        get() = prefs.getInt("accepted_count", 0)
        set(value) = prefs.edit().putInt("accepted_count", value).apply()

    var rejectedCount: Int
        get() = prefs.getInt("rejected_count", 0)
        set(value) = prefs.edit().putInt("rejected_count", value).apply()

    var isMaintenanceMode: Boolean
        get() = prefs.getBoolean("remote_maintenance", false)
        set(value) = prefs.edit().putBoolean("remote_maintenance", value).apply()

    var remoteConfigUrl: String
        get() = prefs.getString("remote_config_url", "") ?: ""
        set(value) = prefs.edit().putString("remote_config_url", value).apply()

    fun appendLog(message: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val line = "[$time] $message"
        val existing = prefs.getString("live_logs", "") ?: ""
        val lines = (listOf(line) + existing.lines().filter { it.isNotBlank() }).take(50)
        prefs.edit().putString("live_logs", lines.joinToString("\n")).apply()
    }

    fun clearLogs() {
        prefs.edit().putString("live_logs", "").apply()
    }

    fun getLogs(limit: Int = 50): String {
        val raw = prefs.getString("live_logs", "") ?: ""
        val lines = raw.lines().filter { it.isNotBlank() }.take(limit)
        return if (lines.isEmpty()) "بانتظار العروض..." else lines.joinToString("\n")
    }
}
