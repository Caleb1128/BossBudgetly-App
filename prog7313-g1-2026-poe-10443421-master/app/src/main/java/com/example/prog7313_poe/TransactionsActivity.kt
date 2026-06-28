package com.example.prog7313_poe

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AdapterView
import android.widget.SearchView
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.FirebaseFirestore
import android.app.DatePickerDialog
import android.graphics.Color
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.firebase.auth.FirebaseAuth
import java.util.Calendar

class TransactionsActivity : AppCompatActivity() {
    lateinit var typeFilter: Spinner
    lateinit var categoryFilter: Spinner
    lateinit var searchView: SearchView
    lateinit var recyclerView: RecyclerView
    lateinit var llCategoryTotals: LinearLayout
    val allTransactions = mutableListOf<MutableMap<String, Any>>()
    private val auth = FirebaseAuth.getInstance()

    var startDate: String? = null
    var endDate: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_transactions)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_transactions

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    true
                }
                R.id.nav_categories -> {
                    startActivity(Intent(this, CategoryActivity::class.java))
                    true
                }
                R.id.nav_transactions -> true
                R.id.nav_shared_budget -> {
                    startActivity(Intent(this, SharedBudget::class.java))
                    true
                }
                else -> false
            }
        }

        recyclerView = findViewById(R.id.rvTransactions)
        typeFilter = findViewById(R.id.typeFilter)
        categoryFilter = findViewById(R.id.CategoryFilter)
        searchView = findViewById(R.id.searchTransactions)
        llCategoryTotals = findViewById(R.id.llCategoryTotals)

        recyclerView.layoutManager = LinearLayoutManager(this)

        val types = listOf("All", "expense", "income")
        typeFilter.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, types)

        val categoryList = mutableListOf("All")
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categoryList)
        categoryFilter.adapter = categoryAdapter

        val db = FirebaseFirestore.getInstance()
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("categories")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener { result ->
                    for (doc in result) {
                        val name = doc.getString("name")
                        if (name != null) {
                            categoryList.add(name)
                        }
                    }
                    categoryAdapter.notifyDataSetChanged()
                }
        }

        findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.btnAddTransaction)
            .setOnClickListener {
                startActivity(Intent(this, AddEntryActivity::class.java))
            }

        typeFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                applyFilters()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        categoryFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                applyFilters()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                applyFilters()
                return true
            }
        })

        val btnStart = findViewById<Button>(R.id.btnStartDate)
        val btnEnd = findViewById<Button>(R.id.btnEndDate)

        btnStart.setOnClickListener {
            showDatePicker { date ->
                startDate = date
                btnStart.text = "From: $date"
                applyFilters()
            }
        }

        btnEnd.setOnClickListener {
            showDatePicker { date ->
                endDate = date
                btnEnd.text = "To: $date"
                applyFilters()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        loadTransactions()
    }

    private fun loadTransactions() {
        val db = FirebaseFirestore.getInstance()
        val userId = auth.currentUser?.uid ?: return
        db.collection("transactions")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->
                allTransactions.clear()
                for (doc in result) {
                    val data = doc.data.toMutableMap()
                    data["id"] = doc.id
                    allTransactions.add(data)
                }
                applyFilters()
            }
    }

    fun showDatePicker(onDateSelected: (String) -> Unit) {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val day = cal.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, y, m, d ->
            val date = String.format("%04d-%02d-%02d", y, m + 1, d)
            onDateSelected(date)
        }, year, month, day).show()
    }

    fun updateList(list: List<Map<String, Any>>) {
        val adapter = TransactionAdapter(list) { transactionId ->
            confirmDelete(transactionId)
        }
        recyclerView.adapter = adapter
    }

    private fun confirmDelete(id: String) {
        AlertDialog.Builder(this)
            .setTitle("Delete Transaction")
            .setMessage("Are you sure you want to delete this transaction?")
            .setPositiveButton("Delete") { _, _ ->
                FirebaseFirestore.getInstance().collection("transactions").document(id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Deleted successfully", Toast.LENGTH_SHORT).show()
                        loadTransactions()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    fun applyFilters() {
        val type = typeFilter.selectedItem?.toString() ?: "All"
        val category = categoryFilter.selectedItem?.toString() ?: "All"
        val search = searchView.query.toString().lowercase()

        val filtered = allTransactions.filter { item ->
            val typeMatch = type == "All" || item["type"] == type
            val categoryMatch = category == "All" || item["category"] == category
            val searchMatch = item["name"].toString().lowercase().contains(search) || 
                            item["description"].toString().lowercase().contains(search)
            val date = item["date"].toString()
            val startMatch = startDate == null || date >= startDate!!
            val endMatch = endDate == null || date <= endDate!!

            typeMatch && categoryMatch && searchMatch && startMatch && endMatch
        }

        updateList(filtered)
        updateCategoryTotals(filtered)
    }

    private fun updateCategoryTotals(list: List<Map<String, Any>>) {
        for (i in llCategoryTotals.childCount - 1 downTo 1) {
            llCategoryTotals.removeViewAt(i)
        }

        val totals = mutableMapOf<String, Double>()
        for (item in list) {
            val amount = item["amount"].toString().toDoubleOrNull() ?: 0.0
            val category = item["category"].toString()
            val type = item["type"].toString()

            if (type == "expense") {
                totals[category] = (totals[category] ?: 0.0) + amount
            }
        }

        if (totals.isEmpty()) {
            val tv = TextView(this)
            tv.text = "No expenses found for this period"
            tv.setTextColor(Color.LTGRAY)
            tv.textSize = 14f
            llCategoryTotals.addView(tv)
        } else {
            for ((cat, total) in totals) {
                val tv = TextView(this)
                tv.text = "$cat: R $total"
                tv.setTextColor(Color.WHITE)
                tv.textSize = 14f
                llCategoryTotals.addView(tv)
            }
        }
    }
}
