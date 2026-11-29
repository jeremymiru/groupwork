package com.example.groupwork.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [User::class, Category::class, Inquiry::class, Recommendation::class, Offer::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun inquiryDao(): InquiryDao
    abstract fun recommendationDao(): RecommendationDao
    abstract fun offerDao(): OfferDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "groupwork.db"
                ).addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        insertDefaultCategories()
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        insertDefaultCategories()
                    }
                }).build().also { INSTANCE = it }
            }

        private fun insertDefaultCategories() {
            CoroutineScope(Dispatchers.IO).launch {
                INSTANCE?.let { database ->
                    val dao = database.categoryDao()
                    dao.insert(Category(categoryId = 1L, name = "General"))
                    dao.insert(Category(categoryId = 2L, name = "Electronics"))
                    dao.insert(Category(categoryId = 3L, name = "Services"))
                    dao.insert(Category(categoryId = 4L, name = "Clothing & Fashion"))
                    dao.insert(Category(categoryId = 5L, name = "Home & Furniture"))
                }
            }
        }
    }
}
