package com.example.jeenysmartcaptain.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.jeenysmartcaptain.config.AppConfigManager
import com.example.jeenysmartcaptain.databinding.ActivityRemoteSettingsBinding
import com.example.jeenysmartcaptain.remote.RemoteConfigChecker
import kotlinx.coroutines.launch

class RemoteSettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRemoteSettingsBinding
    private lateinit var config: AppConfigManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRemoteSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        config = AppConfigManager(this)
        binding.etRemoteUrl.setText(config.remoteConfigUrl)

        binding.btnSaveRemote.setOnClickListener {
            config.remoteConfigUrl = binding.etRemoteUrl.text?.toString()?.trim().orEmpty()
            lifecycleScope.launch {
                val status = RemoteConfigChecker.fetchRemoteStatus(config)
                binding.tvRemoteResult.text =
                    "الصيانة: ${status.maintenanceMode} | أحدث إصدار: ${status.latestVersionCode} | إجبار التحديث: ${status.forceUpdate}"
                Toast.makeText(this@RemoteSettingsActivity, "تم تحديث إعدادات التحكم عن بُعد", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
