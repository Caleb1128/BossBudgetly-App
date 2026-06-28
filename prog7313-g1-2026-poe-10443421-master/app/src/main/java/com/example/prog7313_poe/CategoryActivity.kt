package com.example.prog7313_poe

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class CategoryActivity : AppCompatActivity() {

    private lateinit var tvTotalBudget: TextView
    private lateinit var tvTotalSpent: TextView
    private lateinit var tvTotalLeft: TextView
    private lateinit var rvCategorySummary: RecyclerView

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var categoryListener: ListenerRegistration? = null
    private var transactionListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category)

        tvTotalBudget = findViewById(R.id.tvTotalBudget)
        tvTotalSpent = findViewById(R.id.tvTotalSpent)
        tvTotalLeft = findViewById(R.id.tvTotalLeft)
        rvCategorySummary = findViewById(R.id.rvCategorySummary)
        val btnManage = findViewById<Button>(R.id.btnManageCategories)

        rvCategorySummary.layoutManager = LinearLayoutManager(this)

        btnManage.setOnClickListener {
            startActivity(Intent(this, ManageCategoryActivity::class.java))
        }

        setupNavigation()
    }

    override fun onStart() {
        super.onStart()
        startListeners()
    }

    override fun onStop() {
        super.onStop()
        categoryListener?.remove()
        transactionListener?.remove()
    }

    private fun startListeners() {
        val userId = auth.currentUser?.uid ?: return

        categoryListener = db.collection("categories")
            .whereEqualTo("userId", userId)
            .addSnapshotListener categoryListen@{ categorySnapshots, e ->

                if (e != null) {
                    Log.e(TAG, "Category listen failed.", e)
                    return@categoryListen
                }

                if (categorySnapshots != null) {
                    val categories = categorySnapshots.toObjects(Category::class.java)

                    transactionListener?.remove()

                    transactionListener = db.collection("transactions")
                        .whereEqualTo("userId", userId)
                        .addSnapshotListener transactionListen@{ transactionSnapshots, te ->

                            if (te != null) {
                                Log.e(TAG, "Transaction listen failed.", te)
                                return@transactionListen
                            }

                            if (transactionSnapshots != null) {
                                val categorySpentMap = mutableMapOf<String, Double>()

                                for (doc in transactionSnapshots) {
                                    val type = doc.getString("type")
                                    val categoryName = doc.getString("category") ?: "Other"
                                    val amount = doc.getString("amount")?.toDoubleOrNull() ?: 0.0

                                    if (type == "expense") {
                                        categorySpentMap[categoryName] = (categorySpentMap[categoryName] ?: 0.0) + amount
                                    }
                                }

                                for (category in categories) {
                                    category.spent = categorySpentMap[category.name] ?: 0.0
                                }

                                updateUI(categories)
                            }
                        }
                }
            }
    }

    private fun updateUI(categories: List<Category>) {
        val totalBudget = categories.sumOf { it.spendingLimit }
        val totalSpent = categories.sumOf { it.spent }
        val totalLeft = totalBudget - totalSpent

        tvTotalBudget.text = getString(R.string.format_total, totalBudget)
        tvTotalSpent.text = getString(R.string.format_spent, totalSpent)
        tvTotalLeft.text = getString(R.string.format_left, totalLeft)

        rvCategorySummary.adapter = CategorySummaryAdapter(categories)

        Log.i(TAG, "UI Updated with ${categories.size} categories and updated spending")
    }

    private fun setupNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_categories

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    true
                }
                R.id.nav_categories -> true
                R.id.nav_transactions -> {
                    startActivity(Intent(this, TransactionsActivity::class.java))
                    true
                }
                R.id.nav_shared_budget -> {
                    startActivity(Intent(this, SharedBudget::class.java))
                    true
                }
                else -> false
            }
        }
    }

    companion object {
        private const val TAG = "CategoryActivity"
    }
}
