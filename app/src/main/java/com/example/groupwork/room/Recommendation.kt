package com.example.groupwork.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recommendations",
    foreignKeys = [
        ForeignKey(entity = Inquiry::class, parentColumns = ["inquiry_id"],
            childColumns = ["inquiry_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = User::class, parentColumns = ["user_id"],
            childColumns = ["recommender_id"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("inquiry_id"), Index("recommender_id")]
)
data class Recommendation(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "recommendation_id") val recommendationId: Long = 0,
    @ColumnInfo(name = "inquiry_id") val inquiryId: Long,
    @ColumnInfo(name = "recommender_id") val recommenderId: Long,
    @ColumnInfo(name = "store_name") val storeName: String,
    val location: String,
    @ColumnInfo(name = "price_range") val priceRange: String,
    val note: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
