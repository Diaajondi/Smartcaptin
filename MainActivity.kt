package com.example.jeenysmartcaptain.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.jeenysmartcaptain.config.AppConfigManager
import com.example.jeenysmartcaptain.databinding.ActivityMainBinding
import com.example.jeenysmartcaptain.remote.RemoteConfigChecker
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var config: AppConfigManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        config = AppConfigManager(this)
        loadSavedValues()
        setupListeners()
        checkRemoteConfig()
    }

    override fun onResume() {
        super.onResume()
        refreshDashboard()
    }

    private fun loadSavedValues() {
        binding.switchAutoAccept.isChecked = config.isAutoAcceptEnabled
        binding.switchAutoReject.isChecked = config.isAutoRejectEnabled
        binding.etMinPrice.setText(config.minPriceJod.toString())
        binding.etMaxMinutes.setText(config.maxArrivalMinutes.toString())
        binding.etMaxDistanceKm.setText(config.maxDistanceKm.toString())
    }

    private fun setupListeners() {
        binding.btnOpenAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        binding.switchAutoAccept.setOnCheckedChangeListener { _, isChecked ->
            config.isAutoAcceptEnabled = isChecked
            refreshDashboard()
        }

        binding.switchAutoReject.setOnCheckedChangeListener { _, isChecked ->
            config.isAutoRejectEnabled = isChecked
        }

        binding.btnSaveRules.setOnClickListener {
            val minPrice = binding.etMinPrice.text?.toString()?.toDoubleOrNull() ?: 1.80
            val maxMin = binding.etMaxMinutes.text?.toString()?.toIntOrNull() ?: 6
            val maxDist = binding.etMaxDistanceKm.text?.toString()?.toDoubleOrNull() ?: 4.5

            config.minPriceJod = minPrice
            config.maxArrivalMinutes = maxMin
            config.maxDistanceKm = maxDist
            config.appendLog("تحديث المعايير: ≥ $minPrice JOD | ≤ $maxMin د | ≤ $maxDist كم")
            refreshDashboard()
            Toast.makeText(this, "تم حفظ المعايير بنجاح", Toast.LENGTH_SHORT).show()
        }

        binding.btnOpenLogs.setOnClickListener {
            startActivity(Intent(this, LogsActivity::class.java))
        }

        binding.btnOpenRemote.setOnClickListener {
            startActivity(Intent(this, RemoteSettingsActivity::class.java))
        }
    }

    private fun refreshDashboard() {
        binding.tvAcceptedCount.text = config.acceptedCount.toString()
        binding.tvRejectedCount.text = config.rejectedCount.toString()
        binding.tvLiveLogs.text = config.getLogs(limit = 8)

        if (config.isMaintenanceMode) {
            binding.tvServiceStatus.text = "الخدمة: متوقفة للصيانة"
            binding.tvServiceSubStatus.text = "تم تفعيل وضع الصيانة عن بُعد"
        } else if (config.isAutoAcceptEnabled) {
            binding.tvServiceStatus.text = "الخدمة: مفعّلة وجاهزة"
            binding.tvServiceSubStatus.text = "مراقب العروض الفوري نشط"
        } else {
            binding.tvServiceStatus.text = "الخدمة: متوقفة مؤقتاً"
            binding.tvServiceSubStatus.text = "فعّل المفتاح لبدء الالتقاط الفوري"
        }
    }

    private fun checkRemoteConfig() {
        lifecycleScope.launch {
            val status = RemoteConfigChecker.fetchRemoteStatus(config)
            if (status.maintenanceMode) {
                refreshDashboard()
                Toast.makeText(this@MainActivity, status.maintenanceMessage, Toast.LENGTH_LONG).show()
            }
        }
    }
}
