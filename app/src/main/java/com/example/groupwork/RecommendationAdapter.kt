package com.example.groupwork

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.groupwork.room.Recommendation

class RecommendationAdapter(private var recommendations: List<Recommendation>) :
    RecyclerView.Adapter<RecommendationAdapter.RecommendationViewHolder>() {

    class RecommendationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvStoreName: TextView = itemView.findViewById(R.id.tvStoreName)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvPriceRange: TextView = itemView.findViewById(R.id.tvPriceRange)
        val tvRecNote: TextView = itemView.findViewById(R.id.tvRecNote)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecommendationViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recommendation, parent, false)
        return RecommendationViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecommendationViewHolder, position: Int) {
        val rec = recommendations[position]
        holder.tvStoreName.text = "Store: ${rec.storeName}"
        holder.tvLocation.text = "Location: ${rec.location}"
        holder.tvPriceRange.text = "Price Range: ${rec.priceRange}"
        holder.tvRecNote.text = if (!rec.note.isNullOrEmpty()) "Note: ${rec.note}" else "No notes"
    }

    override fun getItemCount() = recommendations.size

    fun updateData(newRecs: List<Recommendation>) {
        recommendations = newRecs
        notifyDataSetChanged()
    }
}
