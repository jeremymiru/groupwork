package com.example.groupwork

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.groupwork.room.AppDatabase
import com.example.groupwork.room.Inquiry
import com.example.groupwork.room.Offer
import com.example.groupwork.room.Recommendation
import com.example.groupwork.room.User
import com.example.groupwork.repository.AskNGetRepository
import kotlinx.coroutines.launch

class InquiryDetailActivity : AppCompatActivity() {
    private lateinit var repository: AskNGetRepository
    private var inquiryId: Long = -1L
    private var userId: Long = 1L
    private var userRole: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inquiry_detail)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Inquiry Details"

        repository = AskNGetRepository(AppDatabase.getInstance(this))
        inquiryId = intent.getLongExtra("INQUIRY_ID", -1L)
        userId = intent.getLongExtra("USER_ID", 1L)
        userRole = intent.getStringExtra("USER_ROLE") ?: User.ROLE_BUYER

        val tvTitle = findViewById<TextView>(R.id.tvDetailTitle)
        val tvDescription = findViewById<TextView>(R.id.tvDetailDescription)
        val tvBudget = findViewById<TextView>(R.id.tvDetailBudget)

        val layoutProviderSection = findViewById<LinearLayout>(R.id.layoutProviderSection)
        val layoutRecommenderSection = findViewById<LinearLayout>(R.id.layoutRecommenderSection)

        val etPrice = findViewById<EditText>(R.id.etOfferPrice)
        val etNote = findViewById<EditText>(R.id.etOfferNote)
        val btnSubmitOffer = findViewById<Button>(R.id.btnSubmitOffer)

        val etStoreName = findViewById<EditText>(R.id.etStoreName)
        val etStoreLocation = findViewById<EditText>(R.id.etStoreLocation)
        val etPriceRange = findViewById<EditText>(R.id.etPriceRange)
        val btnSubmitRecommendation = findViewById<Button>(R.id.btnSubmitRecommendation)

        val tvOffersCount = findViewById<TextView>(R.id.tvOffersCount)
        val containerOffers = findViewById<LinearLayout>(R.id.containerOffers)
        val containerRecommendations = findViewById<LinearLayout>(R.id.containerRecommendations)

        // Show/Hide UI sections based on user role
        when (userRole) {
            User.ROLE_PROVIDER -> {
                layoutProviderSection.visibility = View.VISIBLE
                layoutRecommenderSection.visibility = View.GONE
            }
            User.ROLE_RECOMMENDER -> {
                layoutProviderSection.visibility = View.GONE
                layoutRecommenderSection.visibility = View.VISIBLE
            }
            else -> { // BUYER or default
                layoutProviderSection.visibility = View.GONE
                layoutRecommenderSection.visibility = View.GONE
            }
        }

        lifecycleScope.launch {
            val inquiry = repository.getInquiry(inquiryId)
            if (inquiry != null) {
                tvTitle.text = inquiry.title
                tvDescription.text = inquiry.description
                tvBudget.text = "Budget: \$${inquiry.budgetMin} - \$${inquiry.budgetMax} | Status: ${inquiry.status}"

                val offers = repository.offersByPrice(inquiryId)
                val recommendations = repository.recommendationsFor(inquiryId)
                tvOffersCount.text = "Offers: ${offers.size} | Recommendations: ${recommendations.size}"

                // Populate offers list
                containerOffers.removeAllViews()
                if (offers.isEmpty()) {
                    val tv = TextView(this@InquiryDetailActivity)
                    tv.text = "No offers yet."
                    tv.textSize = 14f
                    containerOffers.addView(tv)
                } else {
                    for (offer in offers) {
                        val offerLayout = LinearLayout(this@InquiryDetailActivity).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(0, 8, 0, 8)
                        }

                        val isFulfilled = offer.status == Offer.STATUS_FULFILLED
                        val noteText = if (!offer.note.isNullOrEmpty()) " (${offer.note})" else ""
                        val statusText = if (isFulfilled) " [ACCEPTED]" else ""
                        val tvOfferInfo = TextView(this@InquiryDetailActivity).apply {
                            text = "• Price: \$${offer.price}$noteText$statusText"
                            textSize = 14f
                        }
                        offerLayout.addView(tvOfferInfo)

                        val isBuyerOwner = (userRole == User.ROLE_BUYER && inquiry.buyerId == userId)
                        if (isBuyerOwner && inquiry.status == Inquiry.STATUS_OPEN && offer.status == Offer.STATUS_AVAILABLE) {
                            val btnAccept = Button(this@InquiryDetailActivity).apply {
                                text = "Accept Offer"
                                textSize = 12f
                                setOnClickListener {
                                    lifecycleScope.launch {
                                        repository.fulfilOffer(offer.offerId)
                                        repository.resolveInquiry(inquiryId)
                                        Toast.makeText(this@InquiryDetailActivity, "Offer accepted and inquiry resolved!", Toast.LENGTH_SHORT).show()
                                        recreate()
                                    }
                                }
                            }
                            offerLayout.addView(btnAccept)
                        }

                        containerOffers.addView(offerLayout)
                    }
                }

                // Populate recommendations list
                containerRecommendations.removeAllViews()
                if (recommendations.isEmpty()) {
                    val tv = TextView(this@InquiryDetailActivity)
                    tv.text = "No recommendations yet."
                    tv.textSize = 14f
                    containerRecommendations.addView(tv)
                } else {
                    for (rec in recommendations) {
                        val tv = TextView(this@InquiryDetailActivity)
                        tv.text = "• Store: ${rec.storeName} (${rec.location}) - Price: ${rec.priceRange}" + if (rec.note != null) "\n  Note: ${rec.note}" else ""
                        tv.textSize = 14f
                        tv.setPadding(0, 4, 0, 8)
                        containerRecommendations.addView(tv)
                    }
                }
            }
        }

        btnSubmitOffer.setOnClickListener {
            val priceStr = etPrice.text.toString().trim()
            val note = etNote.text.toString().trim().ifEmpty { null }

            if (priceStr.isEmpty()) {
                Toast.makeText(this, "Please enter an offer price", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceStr.toDoubleOrNull() ?: 0.0

            lifecycleScope.launch {
                val offer = Offer(
                    inquiryId = inquiryId,
                    providerId = userId,
                    price = price,
                    note = note
                )
                repository.makeOffer(offer)
                Toast.makeText(this@InquiryDetailActivity, "Offer submitted successfully!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        btnSubmitRecommendation.setOnClickListener {
            val storeName = etStoreName.text.toString().trim()
            val location = etStoreLocation.text.toString().trim()
            val priceRange = etPriceRange.text.toString().trim()

            if (storeName.isEmpty() || location.isEmpty() || priceRange.isEmpty()) {
                Toast.makeText(this, "Please fill in store name, location, and price range", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val recommendation = Recommendation(
                    inquiryId = inquiryId,
                    recommenderId = userId,
                    storeName = storeName,
                    location = location,
                    priceRange = priceRange
                )
                repository.recommend(recommendation)
                Toast.makeText(this@InquiryDetailActivity, "Recommendation submitted successfully!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
