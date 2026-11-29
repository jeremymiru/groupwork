package com.example.groupwork.room

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    private lateinit var userDao: UserDao
    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        userDao = db.userDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun writeAndReadUser() = runBlocking {
        // 1. Insert
        val user = User(
            fullName = "Kariuki Jeremy",
            email = "jeremy@example.com",
            passwordHash = "hash123",
            role = User.ROLE_BUYER
        )
        val id = userDao.insert(user)
        assertTrue(id > 0)

        // 2. Select one record (getById)
        val fetched = userDao.getById(id)
        assertNotNull(fetched)
        assertEquals("Kariuki Jeremy", fetched?.fullName)

        // 3. Update
        val updatedUser = fetched!!.copy(fullName = "Jeremy Miru")
        userDao.update(updatedUser)
        val updatedFetched = userDao.getById(id)
        assertEquals("Jeremy Miru", updatedFetched?.fullName)

        // 4. Select all records
        val allUsers = userDao.getAll()
        assertEquals(1, allUsers.size)

        // 5. Delete
        userDao.delete(updatedFetched!!)
        val deletedFetched = userDao.getById(id)
        assertNull(deletedFetched)
    }
}
