package com.example.groupwork.room

import androidx.room.*

@Dao
interface CategoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: Category): Long

    @Update
    suspend fun update(category: Category)

    @Delete
    suspend fun delete(category: Category)

    @Query("SELECT * FROM categories WHERE category_id = :id")
    suspend fun getById(id: Long): Category?

    @Query("SELECT * FROM categories ORDER BY name")
    suspend fun getAll(): List<Category>
}
