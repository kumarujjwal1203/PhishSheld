package com.phishshield.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.phishshield.R
import com.phishshield.data.model.ScanItem
import com.phishshield.databinding.ItemScanBinding
import java.text.SimpleDateFormat
import java.util.Locale

class HistoryAdapter(private val onItemClick: (ScanItem) -> Unit) :
    ListAdapter<ScanItem, HistoryAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemScanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemScanBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ScanItem) {
            binding.tvScanText.text = item.text
            binding.tvScore.text = item.riskScore.toString()
            
            val dateFormat = SimpleDateFormat("MMM d, yyyy • hh:mm a", Locale.getDefault())
            binding.tvDate.text = item.date?.let { dateFormat.format(it) } ?: "N/A"

            // Set color based on risk
            val color = when {
                item.riskScore < 30 -> R.color.safe_green
                item.riskScore < 60 -> R.color.warning_yellow
                else -> R.color.danger_red
            }
            binding.tvScore.setTextColor(ContextCompat.getColor(binding.root.context, color))
            binding.ivStatusIcon.setColorFilter(ContextCompat.getColor(binding.root.context, color))

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ScanItem>() {
        override fun areItemsTheSame(oldItem: ScanItem, newItem: ScanItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ScanItem, newItem: ScanItem): Boolean {
            return oldItem == newItem
        }
    }
}
