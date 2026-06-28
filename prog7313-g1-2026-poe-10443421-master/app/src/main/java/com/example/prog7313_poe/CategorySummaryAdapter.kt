package com.example.prog7313_poe

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.core.graphics.toColorInt

// Inherits from RecyclerView.Adapter to bridge the gap between the data (categories) and the dynamic list UI (Google, 2026).
class CategorySummaryAdapter(private val categories: List<Category>) :
    RecyclerView.Adapter<CategorySummaryAdapter.ViewHolder>() {

    // The ViewHolder caches the UI components for a single row to make scrolling smooth and efficient (Google, 2026).
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvRowName)
        val tvUsed: TextView = view.findViewById(R.id.tvRowUsedAmount)
        val tvPercent: TextView = view.findViewById(R.id.tvRowPercent)
        val pbRow: ProgressBar = view.findViewById(R.id.pbRowProgress)
    }

    // Called automatically when the RecyclerView needs a new visual row created from the XML layout file (Google, 2026).
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Inflates (converts) the XML layout 'item_category_summary' into a programmable View object.
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_summary, parent, false)
        return ViewHolder(view)
    }

    // Called automatically by the RecyclerView to populate a specific row with data at a given position (Google, 2026).
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // Retrieves the specific category object for this row based on its position in the list.
        val category = categories[position]
        val context = holder.itemView.context

        // Sets the text for the category name.
        holder.tvName.text = category.name

        val spent = category.spent
        val limit = category.spendingLimit

        // Calculates the percentage spent. Prevents dividing by zero if the limit is 0.
        val percentage = if (limit > 0) (spent / limit * 100).toInt() else 0

        // Binds the spent amount and calculated percentage to the text views using string resources.
        holder.tvUsed.text = context.getString(R.string.format_used_amount, spent)
        holder.tvPercent.text = context.getString(R.string.format_percent_used, percentage)

        // Sets the progress bar visually. Caps the visual progress at 100% even if they overspend.
        holder.pbRow.progress = if (percentage > 100) 100 else percentage

        // Checks if the user has reached or exceeded their budget.
        if (percentage >= 100) {
            // Warns the user that they are over budget.
            holder.tvPercent.text = context.getString(R.string.over_budget)
            // Changes the progress bar color to RED to indicate danger/overspending.
            holder.pbRow.progressTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.RED)
        }
        else
        {
            // If within budget, keeps the progress bar the default dark color.
            holder.pbRow.progressTintList = android.content.res.ColorStateList.valueOf(
                "#0D2D2D".toColorInt()
            )
        }
    }

    // Tells the RecyclerView exactly how many items are in the list so it knows how many rows to draw (Google, 2026).
    override fun getItemCount() = categories.size
}

/*REFERENCE LIST
Google, 2026. Activities | Android Developers. [Online] Available at: https://developer.android.com/guide/components/activities/intro-activities [Accessed 29 April 2026].

Google, 2026. Create dynamic lists with RecyclerView | Android Developers. [Online] Available at: https://developer.android.com/develop/ui/views/components/recyclerview [Accessed 29 April 2026].

Google Firebase, 2026. Get real-time updates with Cloud Firestore. [Online] Available at: https://firebase.google.com/docs/firestore/query-data/listen [Accessed 29 April 2026].

JetBrains, 2026. Scope functions | Kotlin Documentation. [Online] Available at: https://kotlinlang.org/docs/scope-functions.html [Accessed 29 April 2026].
 */