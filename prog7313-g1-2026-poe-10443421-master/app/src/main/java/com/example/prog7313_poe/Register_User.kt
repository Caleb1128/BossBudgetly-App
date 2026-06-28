package com.example.prog7313_poe

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.regex.Pattern

class Register_User : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register_user)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // (The Android Factory, 2021)
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etFullName = findViewById<TextInputEditText>(R.id.etFullName) // (DJ Malone, 2016)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail) 
        val etPassword = findViewById<TextInputEditText>(R.id.etRegPassword)
        val etConfirmPassword = findViewById<TextInputEditText>(R.id.etConfirmPassword)
        
        val tilEmail = findViewById<TextInputLayout>(R.id.tilEmail)
        val tilPassword = findViewById<TextInputLayout>(R.id.tilRegPassword)
        val tilConfirmPassword = findViewById<TextInputLayout>(R.id.tilConfirmPassword)

        val tvLoginLink = findViewById<TextView>(R.id.tvLoginLink)
        tvLoginLink.setOnClickListener { // (The Android Factory, 2021)
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        val btnRegister = findViewById<Button>(R.id.btnRegister)
        btnRegister.setOnClickListener { // (Ali, 2025)
            val fullName = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            if (validateInputs(fullName, email, password, confirmPassword, tilEmail, tilPassword, tilConfirmPassword)) {
                registerUser(fullName, email, password)
            }
        }
    }

    private fun validateInputs(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        tilEmail: TextInputLayout,
        tilPassword: TextInputLayout,
        tilConfirmPassword: TextInputLayout
    ): Boolean {
        var isValid = true

        tilEmail.error = null
        tilPassword.error = null
        tilConfirmPassword.error = null

        if (fullName.isEmpty()) {
            Toast.makeText(this, "Please enter full name", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { // (Ali, 2025)
            tilEmail.error = "Invalid email format (must contain @)"
            isValid = false
        }

        val passwordPattern = Pattern.compile("^(?=.*[0-9])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$")
        if (!passwordPattern.matcher(password).matches()) {
            tilPassword.error = "Password must contain a capital letter, number, and symbol"
            isValid = false
        }

        if (password != confirmPassword) {
            tilConfirmPassword.error = "Passwords do not match"
            isValid = false
        }

        return isValid
    }

    private fun registerUser(fullName: String, email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password) // (Donn Felker, 2021)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    val userMap = hashMapOf( // (Programming Guru, 2021)
                        "fullName" to fullName,
                        "email" to email,
                        "friends" to emptyList<String>(),
                        "currentLevel" to 1,
                        "completedTasks" to emptyList<String>()
                    )

                    if (userId != null) {
                        db.collection("users").document(userId) // (roshannepal_x, 2022)
                            .set(userMap)
                            .addOnSuccessListener {
                                Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, MainActivity::class.java))
                                finish()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(this, "Error saving to Firestore: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    }
                } else {
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }
}

/*
Works Cited
Ali, Afifa. (2025) Understanding Events and Handlers in Kotlin Android Development: A Complete Guide with Examples. [Online] Medium. Available from: https://medium.com/@afifaali931/understanding-events-and-handlers-in-kotlin-android-development-a-complete-guide-with-examples-b870bb647cd3 [Accessed 29 Apr. 2026].
DJ Malone. (2016) Android Studio Tutorial: Using FindViewById. [YouTube video]. Available from: https://www.youtube.com/watch?v=2cLJl_ZtAv0 [Accessed 29 Apr. 2026].
Donn Felker. (2021) How to Use the Kotlin Lateinit Modifier. [YouTube video]. Available from: https://www.youtube.com/watch?v=G0iWHIDdMKs [Accessed 29 Apr. 2026].
Programming Guru. (2021) Kotlin Map Collection | How to Use Map and Mutable Map in Kotlin | Map in Kotlin. [YouTube video]. Available from: https://www.youtube.com/watch?v=v8R19pO2z1A [Accessed 29 Apr. 2026].
roshannepal_x. (2022) How to Return Data from inside of AddOnSuccessListener{} Method in Kotlin? [Online] Stack Overflow. Available from: https://stackoverflow.com/questions/72833016/how-to-return-data-from-inside-of-addonsuccesslistener-method-in-kotlin [Accessed 29 Apr. 2026].
The Android Factory. (2021) 2021 Android Guide: Activity Navigation with Intents. [YouTube video]. Available from: https://www.youtube.com/watch?v=P9N15dtsNgQ [Accessed 29 Apr. 2026].
*/
