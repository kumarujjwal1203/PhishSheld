package com.phishshield.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.phishshield.data.model.ScanItem
import com.phishshield.utils.Constants
import com.phishshield.utils.Resource
import kotlinx.coroutines.tasks.await

class HistoryRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun getScans(): Resource<List<ScanItem>> {
        val uid = auth.currentUser?.uid ?: return Resource.Error("Not logged in")
        return try {
            val snapshot = firestore
                .collection(Constants.USERS_COLLECTION)
                .document(uid)
                .collection(Constants.SCANS_COLLECTION)
                .orderBy("date", Query.Direction.DESCENDING)
                .get()
                .await()
            val list = snapshot.documents.map { doc ->
                ScanItem.fromFirestore(doc.id, doc.data ?: emptyMap())
            }
            Resource.Success(list)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to load history")
        }
    }

    suspend fun deleteScan(scanId: String): Resource<Unit> {
        val uid = auth.currentUser?.uid ?: return Resource.Error("Not logged in")
        return try {
            firestore
                .collection(Constants.USERS_COLLECTION)
                .document(uid)
                .collection(Constants.SCANS_COLLECTION)
                .document(scanId)
                .delete()
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete")
        }
    }
}
