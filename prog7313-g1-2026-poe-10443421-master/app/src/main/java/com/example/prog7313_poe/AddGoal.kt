package com.example.prog7313_poe

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AddGoal : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_goal)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val friendId = intent.getStringExtra("friendId") ?: return

        val etTitle = findViewById<EditText>(R.id.editTextText)

        val etAmount = findViewById<EditText>(R.id.editTextNumber3)

        val btnAdd = findViewById<Button>(R.id.btnUpdateGoal)

        btnAdd.setOnClickListener {

            val currentUser = auth.currentUser ?: return@setOnClickListener

            val goalId =
                db.collection("shared_goals") //(roshannepal_x, 2022)
                    .document()
                    .id

            val amount = etAmount.text.toString().toDoubleOrNull() ?: 0.0 //(lafoti2742,2022)

            val goal =
                hashMapOf( //(Programming Guru, 2021)

                    "id" to goalId,

                    "title" to etTitle.text.toString(),

                    "targetAmount" to amount,

                    "currentAmount" to 0.0,

                    "createdBy" to currentUser.uid,

                    "members" to listOf(
                        currentUser.uid,
                        friendId
                    )
                )

            db.collection("shared_goals") //(roshannepal_x, 2022)
                .document(goalId)
                .set(goal)
                .addOnSuccessListener {

                    Toast.makeText(
                        this,
                        "Goal Added",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                }
        }
    }
}
/*
Reference listAli, A. (2025). Understanding Intents in Kotlin Android Studio (Explicit Intent and Implicit Intent). [online] Medium. Available at: https://medium.com/@afifaali931/understanding-intents-in-kotlin-android-studio-explicit-intent-and-implicit-intent-f28ae7c84755 [Accessed 3 Jun. 2026].
CodingSTUFF (2022). Nested RecyclerView in Kotlin : Android Studio Tutorial 2022. [online] YouTube. Available at: https://www.youtube.com/watch?v=4XUfdF0x2P4 [Accessed 3 Jun. 2026].
EDMT Dev (2023). Step-By-Step Guide: Creating a QR Code Reader App Using Kotlin and ZXing. [online] YouTube. Available at: https://www.youtube.com/watch?v=5SHpuDgdnMY [Accessed 3 Jun. 2026].
lafoti2742 (2022). kotlin android studio Unable to figure out how to covert that text to double. Can somebody correct the code please? [online] Stack Overflow. Available at: https://stackoverflow.com/questions/70702816/kotlin-android-studio-unable-to-figure-out-how-to-covert-that-text-to-double-ca [Accessed 3 Jun. 2026].
Master Coding (2023). Custom Progress Bar in Android Studio - Mastering Android Course #35. [online] YouTube. Available at: https://www.youtube.com/watch?v=WK6u4QYTKJM [Accessed 27 Mar. 2026].
Programmity (2020). How To Make QR Code Generator Using Zxing (Zebra Crossing) Library - Android Studio Tutorial. [online] YouTube. Available at: https://www.youtube.com/watch?v=zHStZwXtbj0 [Accessed 3 Jun. 2026].*/
