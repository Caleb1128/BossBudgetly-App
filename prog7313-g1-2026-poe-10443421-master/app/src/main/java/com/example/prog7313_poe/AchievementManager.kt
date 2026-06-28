package com.example.prog7313_poe

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AchievementManager(private val context: Context) {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val TAG = "AchievementManager"

    fun checkAchievements() {
        val userId = auth.currentUser?.uid ?: return
        
        db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
            val oldTasks = (userDoc.get("completedTasks") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            val completedTasks = oldTasks.toMutableSet()
            
            // L1_T1 & L1_T3 & L2_T1: Log Expenses
            db.collection("transactions")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener { txns ->
                    val expenseCount = txns.filter { it.getString("type") == "expense" }.size
                    if (expenseCount >= 1) completedTasks.add("L1_T1")
                    if (expenseCount >= 5) completedTasks.add("L1_T3")
                    if (expenseCount >= 20) completedTasks.add("L2_T1")
                    
                    // L1_T2: Add three expense categories
                    db.collection("categories")
                        .whereEqualTo("userId", userId)
                        .get()
                        .addOnSuccessListener { cats ->
                            if (cats.size() >= 3) completedTasks.add("L1_T2")
                            
                            // L1_T4: Set first weekly spending limit
                            val maxGoal = userDoc.getDouble("maxGoal") ?: 0.0
                            if (maxGoal > 0) completedTasks.add("L1_T4")
                            
                            // L2_T2: Stay within budget for two days
                            var totalSpent = 0.0
                            for (doc in txns) {
                                if (doc.getString("type") == "expense") {
                                    totalSpent += doc.getString("amount")?.toDoubleOrNull() ?: 0.0
                                }
                            }
                            if (maxGoal > 0 && totalSpent <= maxGoal && expenseCount > 0) {
                                completedTasks.add("L2_T2")
                            }
                            
                            checkForNewBadges(oldTasks, completedTasks.toList())
                            updateUserTasks(userId, completedTasks.toList())
                        }
                }
        }
    }

    fun markGraphInteracted() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).get().addOnSuccessListener { userDoc ->
            val oldTasks = (userDoc.get("completedTasks") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            val completedTasks = oldTasks.toMutableSet()
            if (!completedTasks.contains("L2_T3")) {
                completedTasks.add("L2_T3")
                checkForNewBadges(oldTasks, completedTasks.toList())
                updateUserTasks(userId, completedTasks.toList())
            }
        }
    }

    private fun checkForNewBadges(oldTasks: List<String>, newTasks: List<String>) {
        val newlyCompleted = newTasks.filter { !oldTasks.contains(it) }
        if (newlyCompleted.isNotEmpty()) {
            Toast.makeText(context, "Badge Earned! ${newlyCompleted.size} new task(s) completed.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateUserTasks(userId: String, tasks: List<String>) {
        val currentLevel = calculateLevel(tasks)
        val updates = hashMapOf(
            "completedTasks" to tasks,
            "currentLevel" to currentLevel
        )
        db.collection("users").document(userId).update(updates as Map<String, Any>)
            .addOnSuccessListener {
                Log.d(TAG, "Achievements updated successfully")
            }
    }

    private fun calculateLevel(tasks: List<String>): Int {
        val level1Tasks = listOf("L1_T1", "L1_T2", "L1_T3", "L1_T4")
        val level2Tasks = listOf("L2_T1", "L2_T2", "L2_T3")
        
        return when {
            tasks.containsAll(level1Tasks) && tasks.containsAll(level2Tasks) -> 2
            tasks.containsAll(level1Tasks) -> 2
            else -> 1
        }
    }
}
