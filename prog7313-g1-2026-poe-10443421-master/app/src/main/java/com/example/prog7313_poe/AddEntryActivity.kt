package com.example.prog7313_poe

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class AddEntryActivity : AppCompatActivity() {
    private var imageUri: Uri? = null
    private lateinit var imgPreview: ImageView
    private lateinit var achievementManager: AchievementManager
    private lateinit var auth: FirebaseAuth

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val savedUri = saveImageToInternalStorage(it)
            if (savedUri != null) {
                imageUri = savedUri
                imgPreview.setImageURI(imageUri)
                imgPreview.visibility = View.VISIBLE
                Toast.makeText(this, "Image selected", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            imageUri?.let {
                imgPreview.setImageURI(it)
                imgPreview.visibility = View.VISIBLE
                Toast.makeText(this, "Photo captured", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_entry)

        achievementManager = AchievementManager(this)
        auth = FirebaseAuth.getInstance()
        imgPreview = findViewById(R.id.imgPreview)
        val edtAmount = findViewById<EditText>(R.id.edtAmount)
        val edtDate = findViewById<EditText>(R.id.edtDate)
        val edtName = findViewById<EditText>(R.id.edtName)
        val edtDescription = findViewById<EditText>(R.id.edtDescription)
        val spnCategory = findViewById<Spinner>(R.id.spnCategory)
        val spnType = findViewById<Spinner>(R.id.spnType)
        val btnCreate = findViewById<Button>(R.id.btnCreate)
        val btnUpload = findViewById<Button>(R.id.btnUploadImage)
        val btnTakePicture = findViewById<Button>(R.id.btnTakePicture)
        val btnNewCategory = findViewById<Button>(R.id.btnNewCategory)
        val btnCancel = findViewById<Button>(R.id.btnCancel)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_shared_budget
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, HomeActivity::class.java)); true }
                R.id.nav_categories -> { startActivity(Intent(this, CategoryActivity::class.java)); true }
                R.id.nav_transactions -> { startActivity(Intent(this, TransactionsActivity::class.java)); true }
                R.id.nav_shared_budget -> true
                else -> false
            }
        }

        val db = FirebaseFirestore.getInstance()
        val userId = auth.currentUser?.uid
        val categoryList = mutableListOf<String>()
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categoryList)
        spnCategory.adapter = categoryAdapter

        if (userId != null) {
            db.collection("categories")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener { result ->
                    categoryList.clear()
                    for (doc in result) {
                        doc.getString("name")?.let { categoryList.add(it) }
                    }
                    categoryAdapter.notifyDataSetChanged()
                }
        }

        spnType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("expense", "income"))

        btnUpload.setOnClickListener { pickImageLauncher.launch("image/*") }
        btnTakePicture.setOnClickListener { dispatchTakePictureIntent() }
        btnNewCategory.setOnClickListener { startActivity(Intent(this, CategoryActivity::class.java)) }

        btnCreate.setOnClickListener {
            val amount = edtAmount.text.toString()
            if (amount.isEmpty()) {
                Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (userId == null) {
                Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val entry = hashMapOf(
                "userId" to userId,
                "type" to spnType.selectedItem.toString(),
                "category" to (spnCategory.selectedItem?.toString() ?: "Other"),
                "amount" to amount,
                "date" to edtDate.text.toString(),
                "name" to edtName.text.toString(),
                "description" to edtDescription.text.toString(),
                "image" to (imageUri?.toString() ?: "")
            )

            db.collection("transactions").add(entry).addOnSuccessListener {
                Toast.makeText(this, "Saved successfully!", Toast.LENGTH_SHORT).show()
                achievementManager.checkAchievements()
                finish()
            }.addOnFailureListener {
                Toast.makeText(this, "Error saving transaction", Toast.LENGTH_SHORT).show()
            }
        }

        edtDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                edtDate.setText(String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m + 1, d))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnCancel.setOnClickListener { finish() }
    }

    private fun dispatchTakePictureIntent() {
        try {
            val photoFile = createImageFile()
            val photoURI = FileProvider.getUriForFile(this, "${packageName}.fileprovider", photoFile)
            imageUri = Uri.fromFile(photoFile)
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            }
            takePictureLauncher.launch(intent)
        } catch (ex: Exception) {
            Toast.makeText(this, "Camera error occurred", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("IMG_${timeStamp}_", ".jpg", storageDir)
    }

    private fun saveImageToInternalStorage(uri: Uri): Uri? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = createImageFile()
            FileOutputStream(file).use { output ->
                inputStream?.use { input -> input.copyTo(output) }
            }
            Uri.fromFile(file)
        } catch (e: Exception) {
            null
        }
    }
}
