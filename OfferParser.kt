package com.example.jeenysmartcaptain.service

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

data class ParsedOffer(
    val fingerprint: String,
    val priceJod: Double?,
    val arrivalMinutes: Int?,
    val distanceKm: Double?,
    val acceptNode: AccessibilityNodeInfo?,
    val rejectNode: AccessibilityNodeInfo?
)

object OfferParser {

    private val minutesRegex = Regex("""يبعُد\s+(\d+)\s*دقيق""")
    private val distanceKmRegex = Regex("""يبعُد\s+([\d.,]+)\s*كم""")
    private val distanceMetersRegex = Regex("""يبعُد\s+([\d.,]+)\s*م\b""")
    private val priceRegex = Regex("""JOD\s*([\d.,]+)""", RegexOption.IGNORE_CASE)

    fun parseSinglePass(root: AccessibilityNodeInfo, screenHeight: Int): ParsedOffer? {
        var acceptNode: AccessibilityNodeInfo? = null
        var rejectNode: AccessibilityNodeInfo? = null
        var priceJod: Double? = null
        var arrivalMinutes: Int? = null
        var distanceKm: Double? = null
        val routeTexts = mutableListOf<String>()

        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        val rect = Rect()

        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            val rawText = node.text?.toString()?.trim().orEmpty()
            val desc = node.contentDescription?.toString()?.trim().orEmpty()
            val normalized = normalizeArabicDigits(rawText)

            if (normalized.isNotEmpty()) {
                if (normalized.contains("قبول العرض") || normalized.equals("Accept", ignoreCase = true)) {
                    acceptNode = findClickableParentOrSelf(node)
                }

                if (arrivalMinutes == null && normalized.contains("يبعُد") && normalized.contains("دقيق")) {
                    arrivalMinutes = minutesRegex.find(normalized)?.groupValues?.get(1)?.toIntOrNull()
                        ?: if (normalized.contains("دقيقة")) 1 else null
                }

                if (distanceKm == null && normalized.contains("يبعُد")) {
                    val kmMatch = distanceKmRegex.find(normalized)
                    if (kmMatch != null) {
                        distanceKm = kmMatch.groupValues[1].replace(",", ".").toDoubleOrNull()
                    } else {
                        val mMatch = distanceMetersRegex.find(normalized)
                        if (mMatch != null) {
                            val meters = mMatch.groupValues[1].replace(",", ".").toDoubleOrNull()
                            if (meters != null) distanceKm = meters / 1000.0
                        }
                    }
                }

                if (priceJod == null && normalized.contains("JOD", ignoreCase = true)) {
                    node.getBoundsInScreen(rect)
                    if (rect.top > (screenHeight * 0.25)) {
                        priceJod = priceRegex.find(normalized)?.groupValues?.get(1)
                            ?.replace(",", ".")?.toDoubleOrNull()
                    }
                }

                if (normalized.length in 5..50 && !normalized.contains("يبعُد") && !normalized.contains("JOD")) {
                    routeTexts.add(normalized)
                }
            }

            if (rejectNode == null && (normalized == "✕" || normalized == "×" || normalized == "X" ||
                        desc.contains("close", ignoreCase = true) || desc.contains("إغلاق"))
            ) {
                node.getBoundsInScreen(rect)
                if (rect.top > (screenHeight * 0.25)) {
                    rejectNode = findClickableParentOrSelf(node)
                }
            }

            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }

        if (acceptNode == null) return null

        val fingerprint = "${priceJod ?: -1}_${arrivalMinutes ?: -1}_${distanceKm ?: -1}_${routeTexts.take(2).joinToString("|")}"
        return ParsedOffer(
            fingerprint = fingerprint,
            priceJod = priceJod,
            arrivalMinutes = arrivalMinutes,
            distanceKm = distanceKm,
            acceptNode = acceptNode,
            rejectNode = rejectNode
        )
    }

    private fun findClickableParentOrSelf(node: AccessibilityNodeInfo): AccessibilityNodeInfo {
        var current: AccessibilityNodeInfo? = node
        var depth = 0
        while (current != null && depth < 5) {
            if (current.isClickable && current.isEnabled) return current
            current = current.parent
            depth++
        }
        return node
    }

    private fun normalizeArabicDigits(input: String): String {
        val arabic = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        val english = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
        var result = input
        for (i in arabic.indices) {
            result = result.replace(arabic[i], english[i])
        }
        return result
    }
}
