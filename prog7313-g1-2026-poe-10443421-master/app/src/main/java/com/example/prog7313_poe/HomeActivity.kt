package com.example.prog7313_poe

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var achievementManager: AchievementManager
    
    private var totalSpent = 0.0
    private var maxGoal = 0.0
    private var minGoal = 0.0

    private val levelTitles = mapOf(
        1 to "Beginner Budgeter",
        2 to "Expense Tracker"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        achievementManager = AchievementManager(this)

        // Reset journey for all users (Uncomment to run once if needed)
        // resetAllUsersJourney()

        drawerLayout = findViewById(R.id.drawer_layout)
        val navView = findViewById<NavigationView>(R.id.nav_view)
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)

        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_graphs -> {
                    val intent = Intent(this@HomeActivity, GraphActivity::class.java)
                    startActivity(intent)
                }
                R.id.nav_home_drawer -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                }
            }
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawer_layout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // UI elements
        val tvHomeLevel = findViewById<TextView>(R.id.tvHomeLevel)
        val tvHomeLevelTitle = findViewById<TextView>(R.id.tvHomeLevelTitle)

        val tvBudget = findViewById<TextView>(R.id.tvBudget)
        val tvSpent = findViewById<TextView>(R.id.tvSpent)
        val tvRemaining = findViewById<TextView>(R.id.tvRemaining)
        val tvIncome = findViewById<TextView>(R.id.tvIncome)
        
        val etMinGoal = findViewById<TextInputEditText>(R.id.etMinGoal)
        val etMaxGoal = findViewById<TextInputEditText>(R.id.etMaxGoal)
        val btnSaveGoals = findViewById<Button>(R.id.btnSaveGoals)
        
        val tvGoalPercentage = findViewById<TextView>(R.id.tvGoalPercentage)
        val pbGoal = findViewById<ProgressBar>(R.id.pbGoal)
        val tvSpentLabel = findViewById<TextView>(R.id.tvSpentLabel)
        val tvMinGoalLabel = findViewById<TextView>(R.id.tvMinGoalLabel)
        val tvMaxGoalLabel = findViewById<TextView>(R.id.tvMaxGoalLabel)
        val tvGoalStatus = findViewById<TextView>(R.id.tvGoalStatus)

        // Level Up Journey navigation via Card click
        val cardLevelUp = findViewById<View>(R.id.cardLevelUp)
        cardLevelUp.setOnClickListener {
            startActivity(Intent(this, LevelUpActivity::class.java))
        }

        val userId = auth.currentUser?.uid

        if (userId != null) {
            db.collection("users").document(userId).addSnapshotListener { document, error ->
                if (error != null) return@addSnapshotListener
                
                if (document != null && document.exists()) {
                    minGoal = document.getDouble("minGoal") ?: 0.0
                    maxGoal = document.getDouble("maxGoal") ?: 0.0
                    
                    val currentLevel = document.getLong("currentLevel")?.toInt() ?: 1
                    tvHomeLevel.text = "Level $currentLevel"
                    tvHomeLevelTitle.text = levelTitles[currentLevel] ?: "Beginner Budgeter"

                    if (!etMinGoal.isFocused) etMinGoal.setText(minGoal.toString())
                    if (!etMaxGoal.isFocused) etMaxGoal.setText(maxGoal.toString())
                    
                    updateGoalProgress(tvGoalPercentage, pbGoal, tvSpentLabel, tvMinGoalLabel, tvMaxGoalLabel, tvGoalStatus)
                }
            }
        }

        btnSaveGoals.setOnClickListener {
            val minGoalText = etMinGoal.text.toString()
            val maxGoalText = etMaxGoal.text.toString()

            if (minGoalText.isNotEmpty() && maxGoalText.isNotEmpty()) {
                minGoal = minGoalText.toDouble()
                maxGoal = maxGoalText.toDouble()

                if (userId != null) {
                    val goals = hashMapOf(
                        "minGoal" to minGoal,
                        "maxGoal" to maxGoal
                    )
                    db.collection("users").document(userId).update(goals as Map<String, Any>)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Goals saved!", Toast.LENGTH_SHORT).show()
                            achievementManager.checkAchievements()
                        }
                }
            } else {
                Toast.makeText(this, "Please enter both goals", Toast.LENGTH_SHORT).show()
            }
        }

        refreshFinancialData(tvBudget, tvSpent, tvIncome, tvRemaining, tvGoalPercentage, pbGoal, tvSpentLabel, tvMinGoalLabel, tvMaxGoalLabel, tvGoalStatus)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_categories -> {
                    startActivity(Intent(this, CategoryActivity::class.java))
                    true
                }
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

    private fun resetAllUsersJourney() {
        db.collection("users").get().addOnSuccessListener { snapshot ->
            for (doc in snapshot.documents) {
                db.collection("users").document(doc.id).update(
                    mapOf(
                        "currentLevel" to 1,
                        "completedTasks" to emptyList<String>()
                    )
                )
            }
            Toast.makeText(this, "All users reset to Level 1", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshFinancialData(
        tvBudget: TextView, tvSpent: TextView, tvIncome: TextView, tvRemaining: TextView,
        tvGoalPercentage: TextView, pbGoal: ProgressBar, tvSpentLabel: TextView,
        tvMinGoalLabel: TextView, tvMaxGoalLabel: TextView, tvGoalStatus: TextView
    ) {
        val userId = auth.currentUser?.uid ?: return
        db.collection("categories")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { categoriesResult ->
                var totalBudget = 0.0

                for (doc in categoriesResult) {
                    val limit = doc.getDouble("spendingLimit") ?: 0.0
                    totalBudget += limit
                }

                tvBudget.text = "Budget\nR $totalBudget\nMonthly"

                db.collection("transactions")
                    .whereEqualTo("userId", userId)
                    .get()
                    .addOnSuccessListener { transactionsResult ->
                        totalSpent = 0.0
                        var totalIncome = 0.0

                        for (doc in transactionsResult) {
                            val amount = doc.getString("amount")?.toDoubleOrNull() ?: 0.0
                            val type = doc.getString("type")

                            if (type == "expense") {
                                totalSpent += amount
                            } else if (type == "income") {
                                totalIncome += amount
                            }
                        }

                        val remaining = totalBudget - totalSpent
                        tvSpent.text = "Spent\nR $totalSpent"
                        tvIncome.text = "Income\nR $totalIncome"
                        tvRemaining.text = "Remaining\nR $remaining"
                        
                        updateGoalProgress(tvGoalPercentage, pbGoal, tvSpentLabel, tvMinGoalLabel, tvMaxGoalLabel, tvGoalStatus)
                    }
            }
    }

    private fun updateGoalProgress(
        tvGoalPercentage: TextView, pbGoal: ProgressBar,
        tvSpentLabel: TextView, tvMinGoalLabel: TextView,
        tvMaxGoalLabel: TextView, tvGoalStatus: TextView
    ) {
        tvSpentLabel.text = "Spent: R $totalSpent"
        tvMinGoalLabel.text = "Min: R $minGoal"
        tvMaxGoalLabel.text = "Max: R $maxGoal"

        if (maxGoal > 0) {
            val percentage = (totalSpent / maxGoal * 100).toInt()
            tvGoalPercentage.text = "$percentage%"
            pbGoal.progress = if (percentage > 100) 100 else percentage
            
            val color = when {
                totalSpent > maxGoal -> {
                    tvGoalStatus.text = "Goal Exceeded! You are R ${totalSpent - maxGoal} over."
                    android.R.color.holo_red_dark
                }
                totalSpent >= (maxGoal * 0.8) -> {
                    tvGoalStatus.text = "Warning: Approaching max goal."
                    android.R.color.holo_orange_dark
                }
                totalSpent < minGoal -> {
                    tvGoalStatus.text = "Doing Great! Below minimum goal."
                    android.R.color.holo_blue_dark
                }
                else -> {
                    tvGoalStatus.text = "On Track."
                    android.R.color.holo_green_dark
                }
            }
            val resolvedColor = ContextCompat.getColor(this, color)
            tvGoalStatus.setTextColor(resolvedColor)
            tvGoalPercentage.setTextColor(resolvedColor)
            pbGoal.progressTintList = ColorStateList.valueOf(resolvedColor)
        } else {
            tvGoalPercentage.text = "0%"
            pbGoal.progress = 0
            tvGoalStatus.text = "Set your goals to see progress"
        }
    }
}
