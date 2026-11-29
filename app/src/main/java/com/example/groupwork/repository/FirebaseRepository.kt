package com.example.groupwork.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    val currentUser: FirebaseUser?
        get() = try { auth.currentUser } catch (_: Exception) { null }

    // --- Firebase Authentication ---

    suspend fun registerUser(
        email: String,
        pass: String,
        fullName: String,
        role: String,
        phone: String? = null,
        location: String? = null
    ): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            val user = result.user ?: return Result.failure(Exception("User creation failed"))

            val userMap = hashMapOf(
                "userId" to user.uid,
                "fullName" to fullName,
                "email" to email,
                "role" to role,
                "phone" to phone,
                "location" to location,
                "createdAt" to System.currentTimeMillis()
            )

            db.collection("users").document(user.uid).set(userMap).await()
            Log.d("FirebaseRepo", "User registered successfully in Firestore: ${user.uid}")
            Result.success(user)
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "registerUser failed", e)
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, pass: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, pass).await()
            val user = result.user ?: return Result.failure(Exception("Login failed"))
            Log.d("FirebaseRepo", "User logged in successfully: ${user.uid}")
            Result.success(user)
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "loginUser failed", e)
            Result.failure(e)
        }
    }

    fun signOut() {
        try {
            auth.signOut()
        } catch (_: Exception) {}
    }

    suspend fun getUserProfile(uid: String): Map<String, Any>? {
        return try {
            val snapshot = db.collection("users").document(uid).get().await()
            snapshot.data
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "getUserProfile failed", e)
            null
        }
    }

    // --- Firestore Data Operations ---

    suspend fun postInquiry(
        title: String,
        description: String,
        categoryId: Long,
        budgetMin: Double,
        budgetMax: Double
    ): Result<String> {
        return try {
            val uid = currentUser?.uid ?: "anonymous"
            val inquiryMap = hashMapOf(
                "buyerId" to uid,
                "title" to title,
                "description" to description,
                "categoryId" to categoryId,
                "budgetMin" to budgetMin,
                "budgetMax" to budgetMax,
                "status" to "OPEN",
                "createdAt" to System.currentTimeMillis()
            )
            val docRef = db.collection("inquiries").add(inquiryMap).await()
            Log.d("FirebaseRepo", "Inquiry posted successfully in Firestore: ${docRef.id}")
            Result.success(docRef.id)
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "postInquiry failed", e)
            Result.failure(e)
        }
    }

    suspend fun getInquiries(): List<Map<String, Any>> {
        return try {
            val snapshot = db.collection("inquiries")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                doc.data?.also { it["id"] = doc.id }
            }
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "getInquiries failed", e)
            emptyList()
        }
    }

    suspend fun resolveInquiry(inquiryDocId: String): Boolean {
        return try {
            db.collection("inquiries").document(inquiryDocId)
                .update("status", "RESOLVED")
                .await()
            Log.d("FirebaseRepo", "Inquiry resolved in Firestore: $inquiryDocId")
            true
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "resolveInquiry failed", e)
            false
        }
    }

    suspend fun submitOffer(inquiryId: String, providerId: String, price: Double, note: String?): Result<String> {
        return try {
            val offerMap = hashMapOf(
                "inquiryId" to inquiryId,
                "providerId" to providerId,
                "price" to price,
                "note" to note,
                "status" to "AVAILABLE",
                "createdAt" to System.currentTimeMillis()
            )
            val docRef = db.collection("offers").add(offerMap).await()
            Log.d("FirebaseRepo", "Offer submitted successfully in Firestore: ${docRef.id}")
            Result.success(docRef.id)
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "submitOffer failed", e)
            Result.failure(e)
        }
    }

    suspend fun fulfilOffer(offerDocId: String): Boolean {
        return try {
            db.collection("offers").document(offerDocId)
                .update("status", "FULFILLED")
                .await()
            Log.d("FirebaseRepo", "Offer fulfilled in Firestore: $offerDocId")
            true
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "fulfilOffer failed", e)
            false
        }
    }

    suspend fun getOffers(inquiryId: String): List<Map<String, Any>> {
        return try {
            val snapshot = db.collection("offers")
                .whereEqualTo("inquiryId", inquiryId)
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                doc.data?.also { it["id"] = doc.id }
            }
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "getOffers failed", e)
            emptyList()
        }
    }

    suspend fun submitRecommendation(
        inquiryId: String,
        recommenderId: String,
        storeName: String,
        location: String,
        priceRange: String,
        note: String?
    ): Result<String> {
        return try {
            val recMap = hashMapOf(
                "inquiryId" to inquiryId,
                "recommenderId" to recommenderId,
                "storeName" to storeName,
                "location" to location,
                "priceRange" to priceRange,
                "note" to note,
                "createdAt" to System.currentTimeMillis()
            )
            val docRef = db.collection("recommendations").add(recMap).await()
            Log.d("FirebaseRepo", "Recommendation submitted successfully in Firestore: ${docRef.id}")
            Result.success(docRef.id)
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "submitRecommendation failed", e)
            Result.failure(e)
        }
    }

    suspend fun getRecommendations(inquiryId: String): List<Map<String, Any>> {
        return try {
            val snapshot = db.collection("recommendations")
                .whereEqualTo("inquiryId", inquiryId)
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                doc.data?.also { it["id"] = doc.id }
            }
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "getRecommendations failed", e)
            emptyList()
        }
    }
}
