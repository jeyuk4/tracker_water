package com.example.tracker_water.Main_Page

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.example.tracker_water.R
import android.util.Log

class HistoryAdapter(
    private var items: MutableList<WaterHistoryResponse>,
    private val onHighlight: (Int) -> Unit,
    private val onEdit: (WaterHistoryResponse) -> Unit,
    private val onDelete: (WaterHistoryResponse) -> Unit,
    private val context: Context
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    val currentData: List<WaterHistoryResponse>
        get() = items

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        Log.d("HistoryAdapter", "Item $position: created_at=${item.created_at}, amount=${item.amount}")

        // Format jam
        holder.tvTime.text = item.created_at?.let {
            try {
                val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                val outputFormat = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                outputFormat.format(inputFormat.parse(it) ?: java.util.Date())
            } catch (e: Exception) {
                "--:--"
            }
        } ?: "--:--"

        holder.tvAmount.text = "${((item.amount ?: 0f) * 1000).toInt()} ml"

        // Highlight chart saat klik item
        holder.itemView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onHighlight(pos)
            }
        }


        // Tombol Edit & Delete
        holder.btnEdit.setOnClickListener { onEdit(item) }
        holder.btnDelete.setOnClickListener { onDelete(item) }
    }


    fun updateData(newItems: List<WaterHistoryResponse>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
