package com.example.prog7313_poe

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TransactionAdapter(
    private val list: List<Map<String, Any>>,
    private val onItemLongClick: (String) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtName)
        val txtAmount: TextView = view.findViewById(R.id.txtAmount)
        val txtCategory: TextView = view.findViewById(R.id.txtCategory)
        val txtDate: TextView = view.findViewById(R.id.txtDate)
        val imgTransaction: ImageView = view.findViewById(R.id.imgTransaction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        val id = item["id"].toString()

        holder.txtName.text = item["name"].toString()
        holder.txtAmount.text = "R " + item["amount"].toString()
        holder.txtCategory.text = item["category"].toString()
        holder.txtDate.text = item["date"].toString()

        val imageUriString = item["image"]?.toString()
        if (!imageUriString.isNullOrEmpty()) {
            try {
                holder.imgTransaction.setImageURI(Uri.parse(imageUriString))
            } catch (e: Exception) {
                holder.imgTransaction.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        } else {
            holder.imgTransaction.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.itemView.setOnLongClickListener {
            onItemLongClick(id)
            true
        }
    }

    override fun getItemCount() = list.size
}
