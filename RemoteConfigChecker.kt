package com.example.jeenysmartcaptain.remote

import com.example.jeenysmartcaptain.config.AppConfigManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class RemoteStatus(
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "",
    val latestVersionCode: Int = 1,
    val forceUpdate: Boolean = false,
    val updateUrl: String = ""
)

object RemoteConfigChecker {
    suspend fun fetchRemoteStatus(config: AppConfigManager): RemoteStatus = withContext(Dispatchers.IO) {
        val urlStr = config.remoteConfigUrl.trim()
        if (urlStr.isEmpty()) return@withContext RemoteStatus(maintenanceMode = config.isMaintenanceMode)

        try {
            val connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 3000
                readTimeout = 3000
                requestMethod = "GET"
            }
            if (connection.responseCode == 200) {
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val maintenance = json.optBoolean("maintenance_mode", false)
                config.isMaintenanceMode = maintenance
                return@withContext RemoteStatus(
                    maintenanceMode = maintenance,
                    maintenanceMessage = json.optString("maintenance_message", "التطبيق في وضع الصيانة حالياً."),
                    latestVersionCode = json.optInt("latest_version_code", 1),
                    forceUpdate = json.optBoolean("force_update", false),
                    updateUrl = json.optString("update_url", "")
                )
            }
        } catch (_: Exception) {
        }
        return@withContext RemoteStatus(maintenanceMode = config.isMaintenanceMode)
    }
}
