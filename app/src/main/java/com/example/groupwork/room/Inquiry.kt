package com.example.groupwork.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "inquiries",
    foreignKeys = [
        ForeignKey(entity = User::class, parentColumns = ["user_id"],
            childColumns = ["buyer_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Category::class, parentColumns = ["category_id"],
            childColumns = ["category_id"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index("buyer_id"), Index("category_id")]
)
data class Inquiry(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "inquiry_id") val inquiryId: Long = 0,
    @ColumnInfo(name = "buyer_id") val buyerId: Long,
    @ColumnInfo(name = "category_id") val categoryId: Long,
    val title: String,
    val description: String,
    @ColumnInfo(name = "budget_min") val budgetMin: Double = 0.0,
    @ColumnInfo(name = "budget_max") val budgetMax: Double = 0.0,
    val status: String = STATUS_OPEN,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_OPEN = "OPEN"
        const val STATUS_RESOLVED = "RESOLVED"
    }
}
