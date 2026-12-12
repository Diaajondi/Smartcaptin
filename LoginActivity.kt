package com.example.jeenysmartcaptain.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.jeenysmartcaptain.config.AppConfigManager
import com.example.jeenysmartcaptain.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var config: AppConfigManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        config = AppConfigManager(this)

        if (config.isLoggedIn) {
            goToMain()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val phone = binding.etPhone.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString()?.trim().orEmpty()

            if (phone.length < 9 || password.length < 4) {
                Toast.makeText(this, "يرجى إدخال رقم هاتف وكلمة مرور صحيحة", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            config.captainPhone = phone
            config.isLoggedIn = true
            config.appendLog("تسجيل دخول الكابتن: $phone")
            goToMain()
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
