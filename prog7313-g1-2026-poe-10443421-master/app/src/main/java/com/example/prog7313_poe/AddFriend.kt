package com.example.prog7313_poe

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.createBitmap
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions
import androidx.core.graphics.set

class AddFriend : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var etFriendId: EditText
    private lateinit var txtUserId: TextView

    private lateinit var btnAddFriend: Button
    private lateinit var btnScanQr: Button
    private lateinit var btnBack: Button

    private lateinit var imgQrCode: ImageView

    private val qrScanner = registerForActivityResult(
        ScanContract()
    ) { result: ScanIntentResult ->
        if (result.contents != null) {
            val scannedUid = result.contents
            etFriendId.setText(scannedUid)
            addFriend(scannedUid)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_friend)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        etFriendId = findViewById(R.id.etFriendId)
        txtUserId = findViewById(R.id.txtUserId)

        btnAddFriend = findViewById(R.id.btnAddFriend)
        btnScanQr = findViewById(R.id.btnScanQr) //(EDMT Dev, 2023)
        btnBack = findViewById(R.id.btnBack)

        imgQrCode = findViewById(R.id.imgQrCode)

        val currentUser = auth.currentUser
        if (currentUser != null) {
            txtUserId.text = "Your ID: ${currentUser.uid}"
            generateQrCode(currentUser.uid)
        }

        btnAddFriend.setOnClickListener {
            val friendId = etFriendId.text.toString().trim()
            if (friendId.isEmpty()) {
                Toast.makeText(this, "Enter Friend ID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            addFriend(friendId)
        }

        btnScanQr.setOnClickListener { //(EDMT Dev, 2023)
            val options = ScanOptions()
            options.setPrompt("Scan Friend QR")
            options.setBeepEnabled(true)
            options.setOrientationLocked(true)
            qrScanner.launch(options)
        }

        btnBack.setOnClickListener {
            finish()
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        bottomNav.selectedItemId = R.id.nav_home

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

    private fun addFriend(friendId: String) {
        val currentUser = auth.currentUser ?: return

        if (friendId == currentUser.uid) {
            Toast.makeText(this, "You cannot add yourself as a friend", Toast.LENGTH_SHORT).show()
            return
        }


        db.collection("users") //(roshannepal_x, 2022)
            .document(currentUser.uid)
            .update("friends", FieldValue.arrayUnion(friendId))
            .addOnSuccessListener {

                db.collection("users") //(roshannepal_x, 2022)
                    .document(friendId)
                    .update("friends", FieldValue.arrayUnion(currentUser.uid))
                    .addOnSuccessListener {
                        Toast.makeText(this, "Friend Added Successfully", Toast.LENGTH_SHORT).show()
                        etFriendId.text.clear()
                    }
                    .addOnFailureListener {

                        Toast.makeText(this, "Friend added to your list, but they might not exist", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to add friend", Toast.LENGTH_SHORT).show()
            }
    }

    private fun generateQrCode(text: String) {
        try {
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, 512, 512) //(Programmity, 2020)

            val width = bitMatrix.width //(Programmity, 2020)
            val height = bitMatrix.height //(Programmity, 2020)
            val bitmap = createBitmap(width, height, Bitmap.Config.RGB_565) //(Programmity, 2020)

            for (x in 0 until width) { //(Programmity, 2020)
                for (y in 0 until height) { //(Programmity, 2020)
                    bitmap[x, y] = if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE //(Programmity, 2020)
                }
            }

            imgQrCode.setImageBitmap(bitmap) //(Programmity, 2020)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Failed to generate QR code", Toast.LENGTH_SHORT).show()
        }
    }
    /*
Reference listAli, A. (2025). Understanding Intents in Kotlin Android Studio (Explicit Intent and Implicit Intent). [online] Medium. Available at: https://medium.com/@afifaali931/understanding-intents-in-kotlin-android-studio-explicit-intent-and-implicit-intent-f28ae7c84755 [Accessed 3 Jun. 2026].
CodingSTUFF (2022). Nested RecyclerView in Kotlin : Android Studio Tutorial 2022. [online] YouTube. Available at: https://www.youtube.com/watch?v=4XUfdF0x2P4 [Accessed 3 Jun. 2026].
EDMT Dev (2023). Step-By-Step Guide: Creating a QR Code Reader App Using Kotlin and ZXing. [online] YouTube. Available at: https://www.youtube.com/watch?v=5SHpuDgdnMY [Accessed 3 Jun. 2026].
lafoti2742 (2022). kotlin android studio Unable to figure out how to covert that text to double. Can somebody correct the code please? [online] Stack Overflow. Available at: https://stackoverflow.com/questions/70702816/kotlin-android-studio-unable-to-figure-out-how-to-covert-that-text-to-double-ca [Accessed 3 Jun. 2026].
Master Coding (2023). Custom Progress Bar in Android Studio - Mastering Android Course #35. [online] YouTube. Available at: https://www.youtube.com/watch?v=WK6u4QYTKJM [Accessed 27 Mar. 2026].
Programmity (2020). How To Make QR Code Generator Using Zxing (Zebra Crossing) Library - Android Studio Tutorial. [online] YouTube. Available at: https://www.youtube.com/watch?v=zHStZwXtbj0 [Accessed 3 Jun. 2026].*/
}
