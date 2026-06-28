package com.example.prog7313_poe

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class ManageCategoryActivity : AppCompatActivity() {

    private lateinit var rvManageCategories: RecyclerView
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var categoryListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_category)

        rvManageCategories = findViewById(R.id.rvManageCategories)
        rvManageCategories.layoutManager = LinearLayoutManager(this)

        val btnAdd = findViewById<ImageButton>(R.id.btnAdd)
        val btnDone = findViewById<Button>(R.id.btnDone)

        btnAdd.setOnClickListener {
            startActivity(Intent(this, CreateCategoryActivity::class.java))
        }

        btnDone.setOnClickListener {
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        listenToCategories()
    }

    override fun onStop() {
        super.onStop()
        categoryListener?.remove()
    }

    private fun listenToCategories() {
        val userId = auth.currentUser?.uid ?: return
        
        categoryListener = db.collection("categories")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e("ManageCategory", "Listen failed.", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    val categories = snapshots.toObjects(Category::class.java)
                    rvManageCategories.adapter = ManageCategoryAdapter(categories) { categoryToDelete ->
                        deleteCategoryFromFirebase(categoryToDelete.id)
                    }
                }
            }
    }

    private fun deleteCategoryFromFirebase(categoryId: String) {
        if (categoryId.isEmpty()) return

        db.collection("categories").document(categoryId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Category Deleted", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Log.e("ManageCategory", "Error deleting document", e)
                Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show()
            }
    }
}
