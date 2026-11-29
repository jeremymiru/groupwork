package com.example.groupwork.room

import androidx.room.*

@Dao
interface OfferDao {
    @Insert
    suspend fun insert(offer: Offer): Long

    @Update
    suspend fun update(offer: Offer)

    @Delete
    suspend fun delete(offer: Offer)

    @Query("SELECT * FROM offers WHERE offer_id = :id")
    suspend fun getById(id: Long): Offer?

    @Query("SELECT * FROM offers ORDER BY created_at DESC")
    suspend fun getAll(): List<Offer>

    @Query("SELECT * FROM offers WHERE inquiry_id = :inquiryId ORDER BY price ASC, created_at DESC")
    suspend fun getForInquiryByPrice(inquiryId: Long): List<Offer>

    @Query("SELECT * FROM offers WHERE inquiry_id = :inquiryId AND status = 'AVAILABLE' ORDER BY price ASC LIMIT 1")
    suspend fun getLowestAvailable(inquiryId: Long): Offer?

    @Query("UPDATE offers SET status = :status WHERE offer_id = :id")
    suspend fun setStatus(id: Long, status: String)
}
