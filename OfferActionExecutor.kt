package com.example.jeenysmartcaptain.executor

import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import com.example.jeenysmartcaptain.config.AppConfigManager
import com.example.jeenysmartcaptain.service.ParsedOffer
import java.util.concurrent.ConcurrentHashMap

class OfferActionExecutor(private val config: AppConfigManager) {

    companion object {
        private const val TAG = "SmartCaptainExec"
        private const val MAX_RETRIES_PER_OFFER = 3
        private const val COOLDOWN_MS = 90L
    }

    private val attemptCounters = ConcurrentHashMap<String, Int>()
    private val lastAttemptTimestamps = ConcurrentHashMap<String, Long>()

    fun evaluateAndExecute(offer: ParsedOffer) {
        val now = System.currentTimeMillis()
        val lastTime = lastAttemptTimestamps[offer.fingerprint] ?: 0L
        if (now - lastTime < COOLDOWN_MS) return

        val attempts = attemptCounters[offer.fingerprint] ?: 0
        if (attempts >= MAX_RETRIES_PER_OFFER) return

        if (attemptCounters.size > 40) {
            attemptCounters.clear()
            lastAttemptTimestamps.clear()
        }

        val price = offer.priceJod
        val minutes = offer.arrivalMinutes
        val distance = offer.distanceKm

        if (price == null || minutes == null) {
            Log.d(TAG, "Incomplete offer data: price=$price, min=$minutes")
            return
        }

        val matchesPrice = price >= config.minPriceJod
        val matchesMinutes = minutes <= config.maxArrivalMinutes
        val matchesDistance = distance == null || distance <= config.maxDistanceKm

        attemptCounters[offer.fingerprint] = attempts + 1
        lastAttemptTimestamps[offer.fingerprint] = now

        if (matchesPrice && matchesMinutes && matchesDistance) {
            val clicked = performDeterministicClick(offer.acceptNode)
            Log.i(TAG, "ACCEPT attempt=${attempts + 1} clicked=$clicked | JOD=$price, min=$minutes, km=$distance")
            if (clicked) {
                attemptCounters[offer.fingerprint] = MAX_RETRIES_PER_OFFER
                config.acceptedCount += 1
                config.appendLog("قبول فوري: $price JOD | $minutes د | ${distance ?: "-"} كم")
            }
        } else {
            val reason = buildString {
                if (!matchesPrice) append("السعر($price < ${config.minPriceJod}) ")
                if (!matchesMinutes) append("الوقت($minutes > ${config.maxArrivalMinutes}) ")
                if (!matchesDistance) append("المسافة($distance > ${config.maxDistanceKm})")
            }.trim()

            if (config.isAutoRejectEnabled && offer.rejectNode != null) {
                val rejected = performDeterministicClick(offer.rejectNode)
                Log.i(TAG, "REJECT attempt=${attempts + 1} clicked=$rejected | $reason")
                if (rejected) {
                    attemptCounters[offer.fingerprint] = MAX_RETRIES_PER_OFFER
                    config.rejectedCount += 1
                    config.appendLog("رفض تلقائي: $reason")
                }
            } else {
                attemptCounters[offer.fingerprint] = MAX_RETRIES_PER_OFFER
                config.rejectedCount += 1
                config.appendLog("تخطي: $reason")
            }
        }
    }

    private fun performDeterministicClick(node: AccessibilityNodeInfo?): Boolean {
        if (node == null || !node.isEnabled || !node.isVisibleToUser) return false
        return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }
}
