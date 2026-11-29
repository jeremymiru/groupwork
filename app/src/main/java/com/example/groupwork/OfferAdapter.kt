package com.example.groupwork

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.groupwork.room.Offer

class OfferAdapter(private var offers: List<Offer>) :
    RecyclerView.Adapter<OfferAdapter.OfferHolder>() {

    class OfferHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPrice: TextView = itemView.findViewById(R.id.tvOfferPrice)
        val tvNote: TextView = itemView.findViewById(R.id.tvOfferNote)
        val tvStatus: TextView = itemView.findViewById(R.id.tvOfferStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfferHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_offer, parent, false)
        return OfferHolder(view)
    }

    override fun onBindViewHolder(holder: OfferHolder, position: Int) {
        val offer = offers[position]
        holder.tvPrice.text = "Offer Price: \$${offer.price}"
        holder.tvNote.text = if (!offer.note.isNullOrEmpty()) "Note: ${offer.note}" else "No additional notes"
        holder.tvStatus.text = "Status: ${offer.status}"
    }

    override fun getItemCount() = offers.size

    fun updateData(newOffers: List<Offer>) {
        offers = newOffers
        notifyDataSetChanged()
    }
}
