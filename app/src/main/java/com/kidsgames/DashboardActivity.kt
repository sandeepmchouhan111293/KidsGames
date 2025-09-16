package com.kidsgames

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import java.text.SimpleDateFormat
import java.util.*

class DashboardActivity : AppCompatActivity() {

    private lateinit var tvWelcome: TextView
    private lateinit var btnContinueLearning: Button
    private lateinit var cardEnglish: CardView
    private lateinit var cardMaths: CardView
    private lateinit var cardHindi: CardView
    private lateinit var cardEVS: CardView
    private lateinit var cardComputer: CardView
    private lateinit var cardDailyChallenge: CardView
    private lateinit var cardRewards: CardView
    private lateinit var btnChallenge: Button
    private lateinit var btnRewards: Button
    private lateinit var btnParentalCorner: Button
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        private const val PREFS_NAME = "KidsGamesPrefs"
        private const val KEY_USERS = "users"
        private const val KEY_CURRENT_USER = "current_user"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        initViews()
        setupPersonalizedGreeting()
        setupClickListeners()
    }

    private fun initViews() {
        tvWelcome = findViewById(R.id.tvWelcome)
        btnContinueLearning = findViewById(R.id.btnContinueLearning)
        cardEnglish = findViewById(R.id.cardEnglish)
        cardMaths = findViewById(R.id.cardMaths)
        cardHindi = findViewById(R.id.cardHindi)
        cardEVS = findViewById(R.id.cardEVS)
        cardComputer = findViewById(R.id.cardComputer)
        cardDailyChallenge = findViewById(R.id.cardDailyChallenge)
        cardRewards = findViewById(R.id.cardRewards)
        btnChallenge = findViewById(R.id.btnChallenge)
        btnRewards = findViewById(R.id.btnRewards)
        btnParentalCorner = findViewById(R.id.btnParentalCorner)
    }

    private fun setupPersonalizedGreeting() {
        val currentUser = getCurrentUserData()
        val userName = currentUser?.get("fullName") ?: "Super Learner"
        val firstName = userName.split(" ").firstOrNull() ?: "Kiddo"

        val greeting = getTimeBasedGreeting()
        tvWelcome.text = "$greeting $firstName! 👋"
    }

    private fun getTimeBasedGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good Morning! 🌅"
            in 12..16 -> "Good Afternoon! ☀️"
            in 17..20 -> "Good Evening! 🌅"
            else -> "Hello Night Owl! 🌙"
        }
    }

    private fun getCurrentUserData(): Map<String, String>? {
        val currentUsername = sharedPreferences.getString(KEY_CURRENT_USER, null)
        if (currentUsername != null) {
            val users = getUsersFromStorage()
            return users.find { it["username"] == currentUsername }
        }
        return null
    }

    private fun getUsersFromStorage(): List<Map<String, String>> {
        val usersString = sharedPreferences.getString(KEY_USERS, "")
        val users = mutableListOf<Map<String, String>>()

        if (!usersString.isNullOrEmpty()) {
            val userEntries = usersString.split("||")
            for (entry in userEntries) {
                if (entry.isNotEmpty()) {
                    val userData = mutableMapOf<String, String>()
                    val fields = entry.split("|")
                    for (field in fields) {
                        if (field.contains("=")) {
                            val parts = field.split("=", limit = 2)
                            if (parts.size == 2) {
                                userData[parts[0]] = parts[1]
                            }
                        }
                    }
                    users.add(userData)
                }
            }
        }

        return users
    }

    private fun setupClickListeners() {
        btnContinueLearning.setOnClickListener {
            showToastWithEmoji("🚀 Let's continue your learning journey!")
            // Navigate to last studied subject or general learning area
        }

        cardEnglish.setOnClickListener {
            navigateToSubject("English", "📖")
        }

        cardMaths.setOnClickListener {
            navigateToSubject("Maths", "➗")
        }

        cardHindi.setOnClickListener {
            navigateToSubject("Hindi", "✍️")
        }

        cardEVS.setOnClickListener {
            navigateToSubject("EVS", "🌱")
        }

        cardComputer.setOnClickListener {
            navigateToSubject("Computer", "💻")
        }

        btnChallenge.setOnClickListener {
            showToastWithEmoji("🎯 Challenge accepted! Here we go!")
            // Navigate to daily challenge
        }

        btnRewards.setOnClickListener {
            showToastWithEmoji("🏆 Opening your treasure chest!")
            // Navigate to rewards/achievements screen
        }

        cardDailyChallenge.setOnClickListener {
            showToastWithEmoji("🎯 Challenge accepted! Here we go!")
            // Navigate to daily challenge
        }

        cardRewards.setOnClickListener {
            showToastWithEmoji("🏆 Opening your treasure chest!")
            // Navigate to rewards/achievements screen
        }

        btnParentalCorner.setOnClickListener {
            showToastWithEmoji("👥 Opening Parent Dashboard...")
            // Navigate to parent/teacher dashboard
        }
    }

    private fun navigateToSubject(subjectName: String, subjectIcon: String) {
        val intent = Intent(this, SubjectActivity::class.java).apply {
            putExtra(SubjectActivity.EXTRA_SUBJECT_NAME, subjectName)
            putExtra(SubjectActivity.EXTRA_SUBJECT_ICON, subjectIcon)
        }
        startActivity(intent)
    }

    private fun showToastWithEmoji(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onBackPressed() {
        // Override back button to prevent going back to login
        // Show exit confirmation dialog or minimize app
        super.onBackPressed()
    }
}