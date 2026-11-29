package com.example.groupwork

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.groupwork.room.AppDatabase
import com.example.groupwork.room.Category
import com.example.groupwork.room.Inquiry
import com.example.groupwork.repository.AskNGetRepository
import kotlinx.coroutines.launch

class PostInquiryActivity : AppCompatActivity() {
    private lateinit var repository: AskNGetRepository
    private var buyerId: Long = 1L
    private var categories: List<Category> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post_inquiry)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Post Inquiry"

        repository = AskNGetRepository(AppDatabase.getInstance(this))
        buyerId = intent.getLongExtra("USER_ID", 1L)

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val spinnerCategory = findViewById<Spinner>(R.id.spinnerCategory)
        val etBudgetMin = findViewById<EditText>(R.id.etBudgetMin)
        val etBudgetMax = findViewById<EditText>(R.id.etBudgetMax)
        val btnSubmit = findViewById<Button>(R.id.btnSubmitInquiry)

        lifecycleScope.launch {
            categories = repository.allCategories()
            if (categories.size < 5) {
                try { repository.addCategory(Category(categoryId = 1L, name = "General")) } catch (_: Exception) {}
                try { repository.addCategory(Category(categoryId = 2L, name = "Electronics")) } catch (_: Exception) {}
                try { repository.addCategory(Category(categoryId = 3L, name = "Services")) } catch (_: Exception) {}
                try { repository.addCategory(Category(categoryId = 4L, name = "Clothing & Fashion")) } catch (_: Exception) {}
                try { repository.addCategory(Category(categoryId = 5L, name = "Home & Furniture")) } catch (_: Exception) {}
                categories = repository.allCategories()
            }
            val categoryNames = categories.map { it.name }
            val adapter = ArrayAdapter(this@PostInquiryActivity, android.R.layout.simple_spinner_dropdown_item, categoryNames)
            spinnerCategory.adapter = adapter
        }

        btnSubmit.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val minStr = etBudgetMin.text.toString().trim()
            val maxStr = etBudgetMax.text.toString().trim()

            if (title.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Please fill in title and description", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedCategoryIndex = spinnerCategory.selectedItemPosition
            val categoryId = if (selectedCategoryIndex >= 0 && selectedCategoryIndex < categories.size) {
                categories[selectedCategoryIndex].categoryId
            } else {
                1L
            }

            val min = minStr.toDoubleOrNull() ?: 0.0
            val max = maxStr.toDoubleOrNull() ?: 0.0

            lifecycleScope.launch {
                val inquiry = Inquiry(
                    buyerId = buyerId,
                    categoryId = categoryId,
                    title = title,
                    description = description,
                    budgetMin = min,
                    budgetMax = max
                )
                repository.postInquiry(inquiry)
                Toast.makeText(this@PostInquiryActivity, "Inquiry posted successfully!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
