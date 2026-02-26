package com.phishshield.data.model

import com.google.firebase.Timestamp
import java.util.Date

data class ScanItem(
    val id: String = "",
    val text: String = "",
    val riskScore: Int = 0,
    val label: String = "", // "Safe", "Suspicious", or "Phishing"
    val reasons: List<String> = emptyList(),
    val date: Date? = null
) {
    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): ScanItem {
            val timestamp = data["date"] as? Timestamp
            return ScanItem(
                id = id,
                text = (data["text"] as? String).orEmpty(),
                riskScore = (data["riskScore"] as? Number)?.toInt() ?: 0,
                label = (data["label"] as? String).orEmpty(),
                reasons = (data["reasons"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                date = timestamp?.toDate()
            )
        }
    }
}
