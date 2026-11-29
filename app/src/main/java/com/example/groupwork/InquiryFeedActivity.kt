package com.example.groupwork

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.groupwork.room.AppDatabase
import com.example.groupwork.room.User
import com.example.groupwork.repository.AskNGetRepository
import com.google.android.material.bottomnavigation.BottomNavigationView

class InquiryFeedActivity : AppCompatActivity() {
    private lateinit var repository: AskNGetRepository
    private lateinit var adapter: InquiryAdapter
    private var userId: Long = 1L
    private var userRole: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inquiry_feed)

        supportActionBar?.title = "Ask & Get - Inquiry Feed"

        repository = AskNGetRepository(AppDatabase.getInstance(this))
        userId = intent.getLongExtra("USER_ID", 1L)
        userRole = intent.getStringExtra("USER_ROLE") ?: ""

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewInquiries)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = InquiryAdapter(emptyList()) { inquiry ->
            val intent = Intent(this, InquiryDetailActivity::class.java).apply {
                putExtra("INQUIRY_ID", inquiry.inquiryId)
                putExtra("USER_ID", userId)
                putExtra("USER_ROLE", userRole)
            }
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        repository.inquiryFeed().observe(this) { inquiries ->
            adapter.updateData(inquiries)
        }

        val btnPostInquiry = findViewById<Button>(R.id.btnPostInquiry)
        btnPostInquiry.visibility = if (userRole == User.ROLE_BUYER) View.VISIBLE else View.GONE
        btnPostInquiry.setOnClickListener {
            val intent = Intent(this, PostInquiryActivity::class.java).apply {
                putExtra("USER_ID", userId)
            }
            startActivity(intent)
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_posts
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_posts -> true
                R.id.nav_recommendations -> {
                    startActivity(Intent(this, RecommendationsActivity::class.java).apply {
                        putExtra("USER_ID", userId)
                        putExtra("USER_ROLE", userRole)
                    })
                    finish()
                    true
                }
                R.id.nav_offers -> {
                    startActivity(Intent(this, OffersActivity::class.java).apply {
                        putExtra("USER_ID", userId)
                        putExtra("USER_ROLE", userRole)
                    })
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java).apply {
                        putExtra("USER_ID", userId)
                        putExtra("USER_ROLE", userRole)
                    })
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}
