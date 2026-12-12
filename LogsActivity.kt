package com.example.jeenysmartcaptain.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.jeenysmartcaptain.config.AppConfigManager
import com.example.jeenysmartcaptain.databinding.ActivityLogsBinding

class LogsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLogsBinding
    private lateinit var config: AppConfigManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        config = AppConfigManager(this)
        binding.tvFullLogs.text = config.getLogs(limit = 50)

        binding.btnClearLogs.setOnClickListener {
            config.clearLogs()
            binding.tvFullLogs.text = config.getLogs(limit = 50)
        }
    }
}
