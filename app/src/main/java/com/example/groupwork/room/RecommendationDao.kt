package com.example.groupwork.room

import androidx.room.*

@Dao
interface RecommendationDao {
    @Insert
    suspend fun insert(recommendation: Recommendation): Long

    @Update
    suspend fun update(recommendation: Recommendation)

    @Delete
    suspend fun delete(recommendation: Recommendation)

    @Query("SELECT * FROM recommendations WHERE recommendation_id = :id")
    suspend fun getById(id: Long): Recommendation?

    @Query("SELECT * FROM recommendations ORDER BY created_at DESC")
    suspend fun getAll(): List<Recommendation>

    @Query("SELECT * FROM recommendations WHERE inquiry_id = :inquiryId ORDER BY created_at DESC")
    suspend fun getForInquiry(inquiryId: Long): List<Recommendation>

    @Query("SELECT COUNT(*) FROM recommendations WHERE inquiry_id = :inquiryId")
    suspend fun countForInquiry(inquiryId: Long): Int
}
