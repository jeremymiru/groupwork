package com.example.groupwork.repository

import androidx.lifecycle.LiveData
import com.example.groupwork.room.AppDatabase
import com.example.groupwork.room.Category
import com.example.groupwork.room.Inquiry
import com.example.groupwork.room.Offer
import com.example.groupwork.room.Recommendation
import com.example.groupwork.room.User

class AskNGetRepository(private val db: AppDatabase) {

    private val firebaseRepo = FirebaseRepository()

    private val users = db.userDao()
    private val categories = db.categoryDao()
    private val inquiries = db.inquiryDao()
    private val recommendations = db.recommendationDao()
    private val offers = db.offerDao()

    // users
    suspend fun register(user: User): Long {
        try {
            firebaseRepo.registerUser(
                email = user.email,
                pass = user.passwordHash,
                fullName = user.fullName,
                role = user.role,
                phone = user.phone,
                location = user.location
            )
        } catch (_: Exception) {}
        return users.insert(user)
    }

    suspend fun login(email: String, passwordHash: String): User? {
        try {
            val authResult = firebaseRepo.loginUser(email, passwordHash)
            if (authResult.isSuccess) {
                val fbUser = authResult.getOrNull()
                if (fbUser != null) {
                    val profile = firebaseRepo.getUserProfile(fbUser.uid)
                    val role = profile?.get("role")?.toString() ?: User.ROLE_BUYER
                    val fullName = profile?.get("fullName")?.toString() ?: fbUser.email ?: "User"

                    var localUser = users.getByEmail(email)
                    if (localUser == null) {
                        val newUser = User(
                            fullName = fullName,
                            email = email,
                            passwordHash = passwordHash,
                            role = role
                        )
                        val id = users.insert(newUser)
                        localUser = users.getById(id)
                    }
                    return localUser
                }
            }
        } catch (_: Exception) {}
        return users.getByEmail(email)?.takeIf { it.passwordHash == passwordHash }
    }

    // categories
    suspend fun addCategory(category: Category) = categories.insert(category)
    suspend fun allCategories() = categories.getAll()

    // inquiries
    suspend fun postInquiry(inquiry: Inquiry): Long {
        try {
            firebaseRepo.postInquiry(
                title = inquiry.title,
                description = inquiry.description,
                categoryId = inquiry.categoryId,
                budgetMin = inquiry.budgetMin,
                budgetMax = inquiry.budgetMax
            )
        } catch (_: Exception) {}
        return inquiries.insert(inquiry)
    }

    fun inquiryFeed(): LiveData<List<Inquiry>> = inquiries.observeAll()
    suspend fun getInquiry(id: Long) = inquiries.getById(id)

    suspend fun resolveInquiry(id: Long) {
        try {
            firebaseRepo.resolveInquiry(id.toString())
        } catch (_: Exception) {}
        inquiries.markResolved(id)
    }

    suspend fun deleteInquiry(inquiry: Inquiry) = inquiries.delete(inquiry)

    // recommendations
    suspend fun recommend(r: Recommendation): Long {
        try {
            firebaseRepo.submitRecommendation(
                inquiryId = r.inquiryId.toString(),
                recommenderId = r.recommenderId.toString(),
                storeName = r.storeName,
                location = r.location,
                priceRange = r.priceRange,
                note = r.note
            )
        } catch (_: Exception) {}
        return recommendations.insert(r)
    }

    suspend fun recommendationsFor(inquiryId: Long) = recommendations.getForInquiry(inquiryId)
    suspend fun recommendationCount(inquiryId: Long) = recommendations.countForInquiry(inquiryId)
    suspend fun allRecommendations() = recommendations.getAll()

    // offers
    suspend fun makeOffer(o: Offer): Long {
        try {
            firebaseRepo.submitOffer(
                inquiryId = o.inquiryId.toString(),
                providerId = o.providerId.toString(),
                price = o.price,
                note = o.note
            )
        } catch (_: Exception) {}
        return offers.insert(o)
    }

    suspend fun offersByPrice(inquiryId: Long) = offers.getForInquiryByPrice(inquiryId)
    suspend fun bestOffer(inquiryId: Long) = offers.getLowestAvailable(inquiryId)

    suspend fun fulfilOffer(id: Long) {
        try {
            firebaseRepo.fulfilOffer(id.toString())
        } catch (_: Exception) {}
        offers.setStatus(id, Offer.STATUS_FULFILLED)
    }

    suspend fun allOffers() = offers.getAll()
}
