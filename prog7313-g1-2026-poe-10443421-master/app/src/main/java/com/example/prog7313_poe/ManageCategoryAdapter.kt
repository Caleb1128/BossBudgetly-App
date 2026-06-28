package com.example.prog7313_poe

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Inherits from RecyclerView.Adapter to bridge the gap between the category data and the list UI (Google, 2026b).
class ManageCategoryAdapter(
    // The list of categories fetched from the database.
    private val categories: List<Category>,

    // A Kotlin higher-order function (lambda) passed from the Activity.
    // It takes a Category as an input and returns nothing (Unit).
    // This allows the adapter to trigger a delete action in the Activity without knowing how the database works (JetBrains, 2026).
    private val onDeleteClick: (Category) -> Unit
) : RecyclerView.Adapter<ManageCategoryAdapter.ViewHolder>() {

    // The ViewHolder caches the UI components for a single row to make scrolling smooth and efficient (Google, 2026b).
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvManageName)
        val tvDelete: TextView = view.findViewById(R.id.tvDeleteAction)
    }

    // Called automatically by the RecyclerView when it needs a new visual row created from the XML layout (Google, 2026b).
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Inflates (converts) the XML layout 'item_manage_category' into a programmable View object.
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_manage_category, parent, false)
        return ViewHolder(view)
    }

    // Called automatically to populate a specific row with data at a given position (Google, 2026b).
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // Retrieves the specific category object for this row.
        val category = categories[position]

        // Sets the text view to display the category's name.
        holder.tvName.text = category.name

        // Adds a content description for accessibility purposes (e.g., screen readers for visually impaired users).
        holder.tvDelete.contentDescription = "Delete ${category.name}"

        // Sets a click listener on the "Delete" text/button for this specific row.
        holder.tvDelete.setOnClickListener {
            // When clicked, it triggers the lambda function passed from the main Activity,
            // handing back the specific category that needs to be deleted (JetBrains, 2026).
            onDeleteClick(category)
        }
    }

    // Tells the RecyclerView exactly how many items are in the list so it knows how many rows to draw (Google, 2026b).
    override fun getItemCount() = categories.size
}

/* REFERENCE LIST
Google, 2026a. Activities | Android Developers. [Online] Available at: https://developer.android.com/guide/components/activities/intro-activities [Accessed 29 April 2026].

Google, 2026b. Create dynamic lists with RecyclerView | Android Developers. [Online] Available at: https://developer.android.com/develop/ui/views/components/recyclerview [Accessed 29 April 2026].

Google Firebase, 2026a. Get real-time updates with Cloud Firestore. [Online] Available at: https://firebase.google.com/docs/firestore/query-data/listen [Accessed 29 April 2026].

Google Firebase, 2026b. Add data to Cloud Firestore. [Online] Available at: https://firebase.google.com/docs/firestore/manage-data/add-data [Accessed 29 April 2026].

Google Firebase, 2026c. Delete data from Cloud Firestore. [Online] Available at: https://firebase.google.com/docs/firestore/manage-data/delete-data [Accessed 29 April 2026].

JetBrains, 2026. Scope functions | Kotlin Documentation. [Online] Available at: https://kotlinlang.org/docs/scope-functions.html [Accessed 29 April 2026].
 */