package com.example.groupwork.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "offers",
    foreignKeys = [
        ForeignKey(entity = Inquiry::class, parentColumns = ["inquiry_id"],
            childColumns = ["inquiry_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = User::class, parentColumns = ["user_id"],
            childColumns = ["provider_id"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("inquiry_id"), Index("provider_id")]
)
data class Offer(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "offer_id") val offerId: Long = 0,
    @ColumnInfo(name = "inquiry_id") val inquiryId: Long,
    @ColumnInfo(name = "provider_id") val providerId: Long,
    val price: Double,
    val note: String? = null,
    val status: String = STATUS_AVAILABLE,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_AVAILABLE = "AVAILABLE"
        const val STATUS_FULFILLED = "FULFILLED"
    }
}
