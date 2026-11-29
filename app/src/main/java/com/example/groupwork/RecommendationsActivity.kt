package com.example.groupwork

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.groupwork.repository.AskNGetRepository
import com.example.groupwork.room.AppDatabase
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class RecommendationsActivity : AppCompatActivity() {
    private lateinit var repository: AskNGetRepository
    private lateinit var adapter: RecommendationAdapter
    private var userId: Long = 1L
    private var userRole: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recommendations)

        repository = AskNGetRepository(AppDatabase.getInstance(this))
        userId = intent.getLongExtra("USER_ID", 1L)
        userRole = intent.getStringExtra("USER_ROLE") ?: ""

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewRecommendations)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = RecommendationAdapter(emptyList())
        recyclerView.adapter = adapter

        lifecycleScope.launch {
            val recs = repository.allRecommendations()
            adapter.updateData(recs)
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_recommendations
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_posts -> {
                    startActivity(Intent(this, InquiryFeedActivity::class.java).apply {
                        putExtra("USER_ID", userId)
                        putExtra("USER_ROLE", userRole)
                    })
                    finish()
                    true
                }
                R.id.nav_recommendations -> true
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
