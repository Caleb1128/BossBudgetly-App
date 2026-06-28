package com.example.prog7313_poe

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SharedGoals : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var tvFriendName: TextView
    private lateinit var tvGoalTitle: TextView
    private lateinit var tvPercentage: TextView
    private lateinit var tvAmount: TextView

    private lateinit var btnUpdate: Button
    private lateinit var btnAddGoal: Button
    private lateinit var progressBar: ProgressBar //(Master Coding,2023)

    private var friendId = ""
    private var friendName = ""
    private var currentGoalId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_shared_goals)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        friendId =
            intent.getStringExtra("friendId") ?: ""

        friendName =
            intent.getStringExtra("friendName") ?: ""

        tvFriendName =
            findViewById(R.id.tvFriendName)

        tvGoalTitle =
            findViewById(R.id.tvGoalTitle)

        tvPercentage =
            findViewById(R.id.tvPercentage)

        tvAmount =
            findViewById(R.id.tvAmount)

        btnUpdate =
            findViewById(R.id.btnUpdate)

        btnAddGoal =
            findViewById(R.id.btnAddGoal)

        progressBar =
            findViewById(R.id.progressBar) //(Master Coding,2023)

        btnAddGoal.setOnClickListener {

            val intent = Intent(this, AddGoal::class.java) //(Ali,2025)

            intent.putExtra("friendId", friendId) //(Ali,2025)

            startActivity(intent)//(Ali,2025)
        }

        btnUpdate.setOnClickListener {

            val intent = Intent(this, UpdateSharedGoal::class.java) //(Ali,2025)

            intent.putExtra("friendId", friendId) //(Ali,2025)

            intent.putExtra("goalId", currentGoalId) //(Ali,2025)

            startActivity(intent) //(Ali,2025)
        }

        loadGoal()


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

    private fun loadGoal() {

        val currentUser = auth.currentUser ?: return

        db.collection("shared_goals")//(roshannepal_x, 2022)
            .whereArrayContains(
                "members",
                currentUser.uid
            )
            .addSnapshotListener { value, _ ->

                value?.documents?.forEach { document ->

                    val members = document.get("members") as? List<String> ?: emptyList()

                    if (members.contains(friendId)) {

                        currentGoalId = document.id

                        val title = document.getString("title") ?: ""

                        val target = document.getDouble("targetAmount") ?: 0.0

                        val current = document.getDouble("currentAmount") ?: 0.0

                        val percentage =
                            if (target > 0)
                                ((current / target) * 100).toInt()
                            else
                                0

                        tvFriendName.text = friendName

                        tvGoalTitle.text = title

                        tvPercentage.text = "$percentage%"

                        tvAmount.text = "${current.toInt()} / ${target.toInt()}"

                        progressBar.progress = percentage //(Master Coding,2023)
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
