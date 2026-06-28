package com.example.prog7313_poe

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CreateCategoryActivity : AppCompatActivity() {

    private val TAG = "CreateCategoryActivity"
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var achievementManager: AchievementManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_category)

        achievementManager = AchievementManager(this)
        val etCategoryName = findViewById<EditText>(R.id.etCategoryName)
        val etSpendingLimit = findViewById<EditText>(R.id.etSpendingLimit)
        val btnCreate = findViewById<Button>(R.id.btnCreate)
        val btnCancel = findViewById<Button>(R.id.btnCancel)

        btnCreate.setOnClickListener {
            val name = etCategoryName.text.toString().trim()
            val limitStr = etSpendingLimit.text.toString().trim()

            if (name.isNotEmpty() && limitStr.isNotEmpty()) {
                val limit = limitStr.toDoubleOrNull() ?: 0.0
                saveCategoryToFirebase(name, limit)
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun saveCategoryToFirebase(name: String, limit: Double) {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        val docRef = db.collection("categories").document()
        val category = Category(
            id = docRef.id,
            name = name,
            spendingLimit = limit,
            userId = userId
        )

        docRef.set(category)
            .addOnSuccessListener {
                Toast.makeText(this, "Category Created", Toast.LENGTH_SHORT).show()
                achievementManager.checkAchievements()
                finish()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Firebase error: ${e.message}")
                Toast.makeText(this, "Failed to save to cloud", Toast.LENGTH_SHORT).show()
            }
    }
}
