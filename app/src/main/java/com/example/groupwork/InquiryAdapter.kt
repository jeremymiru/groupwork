package com.example.groupwork

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.groupwork.room.Inquiry

class InquiryAdapter(
    private var inquiries: List<Inquiry>,
    private val onClick: (Inquiry) -> Unit
) : RecyclerView.Adapter<InquiryAdapter.InquiryViewHolder>() {

    class InquiryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvInquiryTitle)
        val tvDescription: TextView = view.findViewById(R.id.tvInquiryDescription)
        val tvBudget: TextView = view.findViewById(R.id.tvBudget)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InquiryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_inquiry, parent, false)
        return InquiryViewHolder(view)
    }

    override fun onBindViewHolder(holder: InquiryViewHolder, position: Int) {
        val inquiry = inquiries[position]
        holder.tvTitle.text = inquiry.title
        holder.tvDescription.text = inquiry.description
        holder.tvBudget.text = "Budget: \$${inquiry.budgetMin} - \$${inquiry.budgetMax}"
        holder.tvStatus.text = inquiry.status
        holder.itemView.setOnClickListener { onClick(inquiry) }
    }

    override fun getItemCount(): Int = inquiries.size

    fun updateData(newInquiries: List<Inquiry>) {
        inquiries = newInquiries
        notifyDataSetChanged()
    }
}
