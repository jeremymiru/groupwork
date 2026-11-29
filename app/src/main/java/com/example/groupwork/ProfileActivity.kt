package com.example.groupwork

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class ProfileActivity : AppCompatActivity() {
    private var userId: Long = 1L
    private var userRole: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        userId = intent.getLongExtra("USER_ID", 1L)
        userRole = intent.getStringExtra("USER_ROLE") ?: ""

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_profile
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
                R.id.nav_profile -> true
                else -> false
            }
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
