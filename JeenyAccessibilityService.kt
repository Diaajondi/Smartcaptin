package com.example.jeenysmartcaptain.service

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.example.jeenysmartcaptain.config.AppConfigManager
import com.example.jeenysmartcaptain.executor.OfferActionExecutor

class JeenyAccessibilityService : AccessibilityService() {

    private lateinit var config: AppConfigManager
    private lateinit var executor: OfferActionExecutor

    override fun onServiceConnected() {
        super.onServiceConnected()
        config = AppConfigManager(this)
        executor = OfferActionExecutor(config)
        Log.i("SmartCaptainService", "Accessibility service connected and ready")
        config.appendLog("تم تفعيل خدمة المراقبة الفورية")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!::config.isInitialized) return
        if (!config.isLoggedIn || !config.isAutoAcceptEnabled || config.isMaintenanceMode) return

        val root = rootInActiveWindow ?: return
        val screenHeight = resources.displayMetrics.heightPixels

        val parsedOffer = OfferParser.parseSinglePass(root, screenHeight) ?: return
        executor.evaluateAndExecute(parsedOffer)
    }

    override fun onInterrupt() {
        Log.w("SmartCaptainService", "Accessibility service interrupted")
    }
}
