package com.example.groupwork.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class User(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "user_id") val userId: Long = 0,
    @ColumnInfo(name = "full_name") val fullName: String,
    val email: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String,
    val role: String,                       // BUYER, RECOMMENDER or PROVIDER
    val phone: String? = null,
    val location: String? = null,
    @ColumnInfo(name = "trust_score") val trustScore: Int = 0,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ROLE_BUYER = "BUYER"
        const val ROLE_RECOMMENDER = "RECOMMENDER"
        const val ROLE_PROVIDER = "PROVIDER"
    }
}
