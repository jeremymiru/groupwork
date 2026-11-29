package com.example.groupwork.room

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface InquiryDao {
    @Insert
    suspend fun insert(inquiry: Inquiry): Long

    @Update
    suspend fun update(inquiry: Inquiry)

    @Delete
    suspend fun delete(inquiry: Inquiry)

    @Query("SELECT * FROM inquiries WHERE inquiry_id = :id")
    suspend fun getById(id: Long): Inquiry?

    @Query("SELECT * FROM inquiries ORDER BY created_at DESC")
    suspend fun getAll(): List<Inquiry>

    @Query("SELECT * FROM inquiries ORDER BY created_at DESC")
    fun observeAll(): LiveData<List<Inquiry>>

    @Query("SELECT * FROM inquiries WHERE category_id = :categoryId AND status = 'OPEN' ORDER BY created_at DESC")
    suspend fun getOpenByCategory(categoryId: Long): List<Inquiry>

    @Query("SELECT * FROM inquiries WHERE buyer_id = :buyerId ORDER BY created_at DESC")
    suspend fun getByBuyer(buyerId: Long): List<Inquiry>

    @Query("UPDATE inquiries SET status = 'RESOLVED' WHERE inquiry_id = :id")
    suspend fun markResolved(id: Long)
}
