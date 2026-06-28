package com.example.prog7313_poe


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// (Kotlin Foundation, 2024) - Data classes for structured data
data class Task(val id: String, val description: String)
data class Level(val number: Int, val title: String, val tasks: List<Task>)

class LevelUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var tvCurrentLevel: TextView
    private lateinit var tvCurrentTitle: TextView
    private lateinit var pbLevelProgress: ProgressBar
    private lateinit var tvTasksCompleted: TextView
    private lateinit var llTasksContainer: LinearLayout
    private lateinit var tvBadgesTitle: TextView
    private lateinit var llBadgesContainer: LinearLayout

    private var currentLevelNumber = 1
    // (Kotlin Foundation 2024) - Using a MutableSet for unique completed tasks
    private var completedTaskIds = mutableSetOf<String>()

    private val levels = listOf(
        Level(1, "Beginner Budgeter", listOf(
            Task("L1_T1", "Create First Expense"),
            Task("L1_T2", "Add three expense categories"),
            Task("L1_T3", "Log 5 expenses in the app"),
            Task("L1_T4", "Set first weekly spending limit")
        )),
        Level(2, "Expense Tracker", listOf(
            Task("L2_T1", "Log 20 total expenses"),
            Task("L2_T2", "Stay within budget for two days"),
            Task("L2_T3", "Interact with the graph page")
        ))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // (Android Developers 2024) - Enable edge-to-edge display
        enableEdgeToEdge()
        setContentView(R.layout.activity_level_up)

        // (Google 2024) - Initializing Firebase instances
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        tvCurrentLevel = findViewById(R.id.tvCurrentLevel)
        tvCurrentTitle = findViewById(R.id.tvCurrentTitle)
        pbLevelProgress = findViewById(R.id.pbLevelProgress)
        tvTasksCompleted = findViewById(R.id.tvTasksCompleted)
        llTasksContainer = findViewById(R.id.llTasksContainer)
        tvBadgesTitle = findViewById(R.id.tvBadgesTitle)
        llBadgesContainer = findViewById(R.id.llBadgesContainer)

        // (Android Developers 2024) - Toolbar setup for navigation
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        loadProgress()
    }

    private fun loadProgress() {
        val userId = auth.currentUser?.uid ?: return
        // (Google 2024) - Retrieving user data from Firestore
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    currentLevelNumber = document.getLong("currentLevel")?.toInt() ?: 1
                    val completed = (document.get("completedTasks") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                    completedTaskIds = completed.toMutableSet()
                    updateUI()
                }
            }
    }

    private fun updateUI() {
        val currentLevel = levels.find { it.number == currentLevelNumber } ?: levels[0]
        tvCurrentLevel.text = "Level ${currentLevel.number}"
        tvCurrentTitle.text = currentLevel.title

        val levelTasks = currentLevel.tasks
        val completedInCurrentLevel = levelTasks.count { completedTaskIds.contains(it.id) }

        // (Android Developers 2024) - Updating ProgressBar progress
        pbLevelProgress.max = levelTasks.size
        pbLevelProgress.progress = completedInCurrentLevel
        tvTasksCompleted.text = "$completedInCurrentLevel of ${levelTasks.size} tasks completed"

        // Update Badges
        val allTasks = levels.flatMap { it.tasks }
        val completedTasks = allTasks.filter { completedTaskIds.contains(it.id) }
        
        if (completedTasks.isNotEmpty()) {
            tvBadgesTitle.visibility = View.VISIBLE
            llBadgesContainer.removeAllViews()
            for (task in completedTasks) {
                val badgeView = ImageView(this)
                badgeView.setImageResource(R.drawable.ic_task_badge)
                val size = (48 * resources.displayMetrics.density).toInt()
                val params = LinearLayout.LayoutParams(size, size)
                params.setMargins(8, 8, 8, 8)
                badgeView.layoutParams = params
                
                badgeView.setOnClickListener {
                    Toast.makeText(this, "Badge: ${task.description}", Toast.LENGTH_SHORT).show()
                }
                
                llBadgesContainer.addView(badgeView)
            }
        } else {
            tvBadgesTitle.visibility = View.GONE
        }

        llTasksContainer.removeAllViews()
        // (Android Developers 2024) - Using LayoutInflater to dynamically add views
        val inflater = LayoutInflater.from(this)

        for (task in levelTasks) {
            val checkBox = CheckBox(this) //ticks check box if task is done.
            checkBox.text = task.description
            checkBox.setTextColor(android.graphics.Color.WHITE)
            checkBox.isChecked = completedTaskIds.contains(task.id) //checks if task is completed
            checkBox.isEnabled = false // Automated tasks should not be manual
            
            llTasksContainer.addView(checkBox)
        }
    }

    private fun saveProgress() {
        val userId = auth.currentUser?.uid ?: return
        val currentLevel = levels.find { it.number == currentLevelNumber } ?: return
        val completedInCurrentLevel = currentLevel.tasks.count { completedTaskIds.contains(it.id) }

        var levelToSave = currentLevelNumber
        if (completedInCurrentLevel == currentLevel.tasks.size && currentLevelNumber < levels.size) {
            levelToSave++
            Toast.makeText(this, "Level Up! You are now a ${levels[levelToSave-1].title}", Toast.LENGTH_LONG).show()
        }

        val updates = hashMapOf(
            "currentLevel" to levelToSave,
            "completedTasks" to completedTaskIds.toList()
        )

        // (Google 2024) - Updating Firestore document with progress
        db.collection("users").document(userId).update(updates as Map<String, Any>)
            .addOnSuccessListener {
                if (levelToSave != currentLevelNumber) {
                    currentLevelNumber = levelToSave
                    updateUI()
                }
            }
    }
}
/**
 * Reference List:
 *
 * Android Developers. (2024). AppCompatActivity. [Online].
 * Available at: https://developer.android.com/reference/androidx/appcompat/app/AppCompatActivity [Accessed 18 May 2024].
 *
 * Android Developers. (2024). ProgressBar. [Online].
 * Available at: https://developer.android.com/reference/android/widget/ProgressBar [Accessed 18 May 2024].
 *
 * Google. (2024). Cloud Firestore. [Online].
 * Available at: https://firebase.google.com/docs/firestore [Accessed 18 May 2024].
 *
 * Google. (2024). Firebase Authentication. [Online].
 * Available at: https://firebase.google.com/docs/auth [Accessed 18 May 2024].
 *
 * Kotlin Foundation. (2024). Collections. [Online].
 * Available at: https://kotlinlang.org/docs/collections-overview.html [Accessed 18 May 2024].
 */