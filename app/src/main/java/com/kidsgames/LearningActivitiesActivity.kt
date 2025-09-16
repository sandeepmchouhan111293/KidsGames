package com.kidsgames

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class LearningActivitiesActivity : AppCompatActivity() {

    private lateinit var btnBack: Button
    private lateinit var tvSubjectIcon: TextView
    private lateinit var tvTitle: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgressText: TextView

    // Activity Cards
    private lateinit var cardPronunciation: CardView
    private lateinit var cardSpelling: CardView
    private lateinit var cardReading: CardView
    private lateinit var cardComprehension: CardView
    private lateinit var cardWordGames: CardView
    private lateinit var cardCreativeWriting: CardView

    // Action Buttons
    private lateinit var btnRandomActivity: Button
    private lateinit var btnViewProgress: Button

    private lateinit var sharedPreferences: SharedPreferences
    private var currentSubject: String = ""
    private var subjectIcon: String = ""
    private var completedActivities = mutableSetOf<String>()

    companion object {
        const val EXTRA_SUBJECT_NAME = "subject_name"
        const val EXTRA_SUBJECT_ICON = "subject_icon"
        const val EXTRA_UPLOADED_FILES = "uploaded_files"
        private const val PREFS_NAME = "KidsGamesPrefs"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_learning_activities)

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        initViews()
        setupSubjectInfo()
        loadProgress()
        setupClickListeners()
        updateProgressDisplay()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvSubjectIcon = findViewById(R.id.tvSubjectIcon)
        tvTitle = findViewById(R.id.tvTitle)
        progressBar = findViewById(R.id.progressBar)
        tvProgressText = findViewById(R.id.tvProgressText)

        cardPronunciation = findViewById(R.id.cardPronunciation)
        cardSpelling = findViewById(R.id.cardSpelling)
        cardReading = findViewById(R.id.cardReading)
        cardComprehension = findViewById(R.id.cardComprehension)
        cardWordGames = findViewById(R.id.cardWordGames)
        cardCreativeWriting = findViewById(R.id.cardCreativeWriting)

        btnRandomActivity = findViewById(R.id.btnRandomActivity)
        btnViewProgress = findViewById(R.id.btnViewProgress)
    }

    private fun setupSubjectInfo() {
        currentSubject = intent.getStringExtra(EXTRA_SUBJECT_NAME) ?: "English"
        subjectIcon = intent.getStringExtra(EXTRA_SUBJECT_ICON) ?: "📖"

        tvSubjectIcon.text = subjectIcon
        tvTitle.text = "$currentSubject Learning Activities"
    }

    private fun loadProgress() {
        val progressKey = "completed_activities_$currentSubject"
        val completedString = sharedPreferences.getString(progressKey, "") ?: ""

        if (completedString.isNotEmpty()) {
            completedActivities = completedString.split(",").toMutableSet()
        }
    }

    private fun saveProgress() {
        val progressKey = "completed_activities_$currentSubject"
        val completedString = completedActivities.joinToString(",")
        sharedPreferences.edit().putString(progressKey, completedString).apply()
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        cardPronunciation.setOnClickListener {
            launchActivity("Pronunciation Practice", "🎤", "pronunciation")
        }

        cardSpelling.setOnClickListener {
            launchActivity("Spelling Bee", "🐝", "spelling")
        }

        cardReading.setOnClickListener {
            launchActivity("Reading with App", "📚", "reading")
        }

        cardComprehension.setOnClickListener {
            launchActivity("Comprehension Q&A", "🤔", "comprehension")
        }

        cardWordGames.setOnClickListener {
            launchActivity("Word Games", "🎲", "wordgames")
        }

        cardCreativeWriting.setOnClickListener {
            launchActivity("Creative Writing", "✍️", "writing")
        }

        btnRandomActivity.setOnClickListener {
            selectRandomActivity()
        }

        btnViewProgress.setOnClickListener {
            showProgressDetails()
        }
    }

    private fun launchActivity(activityName: String, emoji: String, activityId: String) {
        when (activityId) {
            "pronunciation" -> {
                showToastWithEmoji("🎤 Starting Pronunciation Practice! Listen and repeat along!")
                val intent = Intent(this, PronunciationActivity::class.java)
                startActivity(intent)
            }
            "spelling" -> {
                showToastWithEmoji("🐝 Welcome to Spelling Bee! Fill in the missing letters!")
                val intent = Intent(this, SpellingBeeActivity::class.java)
                startActivity(intent)
            }
            "reading" -> {
                showToastWithEmoji("📚 Opening your reading adventure! Story time begins!")
                val intent = Intent(this, ReadingActivity::class.java)
                startActivity(intent)
            }
            "comprehension" -> {
                showToastWithEmoji("🤔 Time to test your understanding! Quiz mode activated!")
                val intent = Intent(this, ComprehensionActivity::class.java)
                startActivity(intent)
            }
            "wordgames" -> {
                showToastWithEmoji("🎲 Let's play word games! Crosswords and puzzles await!")
                val intent = Intent(this, WordGamesActivity::class.java)
                startActivity(intent)
            }
            "writing" -> {
                showToastWithEmoji("✍️ Creative writing time! Let your imagination flow!")
                val intent = Intent(this, CreativeWritingActivity::class.java)
                startActivity(intent)
            }
        }

        // Mark as completed
        markActivityCompleted(activityId)
    }

    private fun showActivityDescription(title: String, description: String) {
        Toast.makeText(this, "$title\n\n$description", Toast.LENGTH_LONG).show()
    }

    private fun markActivityCompleted(activityId: String) {
        if (!completedActivities.contains(activityId)) {
            completedActivities.add(activityId)
            saveProgress()
            updateProgressDisplay()
            showCompletionReward()
        }
    }

    private fun showCompletionReward() {
        val rewards = listOf("⭐ +5 Stars!", "🏆 New Badge!", "🔥 Streak +1!", "💎 Gem Earned!")
        val randomReward = rewards.random()
        showToastWithEmoji("🎉 Activity completed! $randomReward")
    }

    private fun selectRandomActivity() {
        val activities = listOf(
            Triple("Pronunciation Practice", "🎤", "pronunciation"),
            Triple("Spelling Bee", "🐝", "spelling"),
            Triple("Reading with App", "📚", "reading"),
            Triple("Comprehension Q&A", "🤔", "comprehension"),
            Triple("Word Games", "🎲", "wordgames"),
            Triple("Creative Writing", "✍️", "writing")
        )

        val randomActivity = activities.random()
        showToastWithEmoji("🎲 Random pick: ${randomActivity.second} ${randomActivity.first}!")
        launchActivity(randomActivity.first, randomActivity.second, randomActivity.third)
    }

    private fun showProgressDetails() {
        val totalActivities = 6
        val completed = completedActivities.size
        val percentage = (completed * 100) / totalActivities

        val progressMessage = """
            📊 Your Learning Progress

            ✅ Completed: $completed/$totalActivities activities
            📈 Progress: $percentage%
            ⭐ Stars Earned: ${completed * 5}
            🏆 Badges: ${completed / 2}
            🔥 Current Streak: 7 days

            Keep learning! 🚀
        """.trimIndent()

        Toast.makeText(this, progressMessage, Toast.LENGTH_LONG).show()
    }

    private fun updateProgressDisplay() {
        val totalActivities = 6
        val completed = completedActivities.size
        val progressPercentage = (completed * 100) / totalActivities

        progressBar.progress = progressPercentage
        tvProgressText.text = "$completed/$totalActivities Activities"
    }

    private fun showToastWithEmoji(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        updateProgressDisplay()
    }
}