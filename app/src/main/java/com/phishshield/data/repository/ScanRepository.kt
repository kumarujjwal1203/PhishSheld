package com.phishshield.data.repository

import com.phishshield.data.model.ScanItem
import com.phishshield.data.remote.GeminiService
import com.phishshield.data.remote.PhishingResult
import com.phishshield.utils.Constants
import com.phishshield.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Date

class ScanRepository(
    private val geminiService: GeminiService
) {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun analyzeText(text: String): Resource<PhishingResult> {
        if (text.isBlank()) {
            return Resource.Error("Please enter some text or a URL to analyze")
        }
        return geminiService.analyzeForPhishing(text.trim())
    }

    suspend fun saveScan(
        text: String,
        riskScore: Int,
        label: String,
        reasons: List<String>
    ): Resource<String> {
        val uid = auth.currentUser?.uid ?: return Resource.Error("Not logged in")
        val scanRef = firestore
            .collection(Constants.USERS_COLLECTION)
            .document(uid)
            .collection(Constants.SCANS_COLLECTION)
            .document()
        val data = hashMapOf(
            "text" to text,
            "riskScore" to riskScore,
            "label" to label,
            "reasons" to reasons,
            "date" to Date()
        )
        return try {
            scanRef.set(data).await()
            Resource.Success(scanRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to save scan")
        }
    }
}
