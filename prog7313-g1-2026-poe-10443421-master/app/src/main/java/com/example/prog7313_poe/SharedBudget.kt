package com.example.prog7313_poe

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SharedBudget : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var btnAddFriend: Button
    private lateinit var rvFriends: RecyclerView

    private val friendList =
        ArrayList<FriendItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_shared_budget)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        btnAddFriend =
            findViewById(R.id.btnAddFriend)

        rvFriends =
            findViewById(R.id.rvFriends)

        rvFriends.layoutManager =
            LinearLayoutManager(this)

        btnAddFriend.setOnClickListener {

            startActivity(
                Intent(this, AddFriend::class.java)
            )
        }

        loadFriends()

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        bottomNav.selectedItemId = R.id.nav_home

        bottomNav.setOnItemSelectedListener { // (The Android Factory, 2021)

            when (it.itemId) {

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

    private fun loadFriends() {

        val currentUser = auth.currentUser ?: return

        db.collection("users") //(roshannepal_x, 2022)
            .document(currentUser.uid)
            .addSnapshotListener { document, _ ->

                friendList.clear()

                val friends = document?.get("friends") as? List<String> ?: emptyList()

                friends.forEach { uid ->

                    db.collection("users") //(roshannepal_x, 2022)
                        .document(uid)
                        .get()
                        .addOnSuccessListener { friendDoc ->

                            val name = friendDoc.getString("name") ?: friendDoc.getString("email") ?: uid

                            friendList.add(
                                FriendItem(
                                    uid,
                                    name
                                )
                            )

                            rvFriends.adapter =
                                FriendAdapter(friendList) { friend ->

                                    val intent =
                                        Intent(
                                            this,
                                            SharedGoals::class.java
                                        )

                                    intent.putExtra(
                                        "friendId",
                                        friend.uid
                                    )

                                    intent.putExtra(
                                        "friendName",
                                        friend.displayName
                                    )

                                    startActivity(intent)
                                }
                        }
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