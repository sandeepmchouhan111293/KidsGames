package com.kidsgames

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import java.util.*
import kotlin.random.Random

class SpellingBeeActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var btnBack: Button
    private lateinit var tvScore: TextView
    private lateinit var tvLevel: TextView
    private lateinit var tvStreak: TextView
    private lateinit var tvWordChallenge: TextView
    private lateinit var tvWordHint: TextView
    private lateinit var btnPlayWordAudio: Button
    private lateinit var gridLetterOptions: GridLayout
    private lateinit var tvCurrentAnswer: TextView
    private lateinit var btnClear: Button
    private lateinit var btnSubmit: Button
    private lateinit var cardFeedback: CardView
    private lateinit var tvFeedback: TextView
    private lateinit var tvFeedbackMessage: TextView
    private lateinit var btnNext: Button
    private lateinit var btnEasy: Button
    private lateinit var btnMedium: Button
    private lateinit var btnHard: Button

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var textToSpeech: TextToSpeech

    private var currentWordIndex = 0
    private var score = 0
    private var streak = 0
    private var currentDifficulty = "Easy"

    private var currentWord = ""
    private var maskedWord = ""
    private var userAnswer = ""
    private var missingPositions = mutableListOf<Int>()

    // Word collections by difficulty
    private val easyWords = listOf(
        Triple("CAT", "A small pet animal", "Simple three-letter word"),
        Triple("DOG", "Man's best friend", "Common pet"),
        Triple("SUN", "Bright star in the sky", "Source of light"),
        Triple("BAT", "Flying mammal", "Active at night"),
        Triple("HAT", "Worn on head", "Clothing accessory")
    )

    private val mediumWords = listOf(
        Triple("HELLO", "A greeting", "Say this when you meet someone"),
        Triple("WATER", "Clear liquid", "Essential for life"),
        Triple("HAPPY", "Feeling joyful", "Opposite of sad"),
        Triple("SCHOOL", "Place of learning", "Where children study"),
        Triple("FRIEND", "Close companion", "Someone you like")
    )

    private val hardWords = listOf(
        Triple("BEAUTIFUL", "Very pretty", "Pleasant to look at"),
        Triple("WONDERFUL", "Amazing", "Extremely good"),
        Triple("BUTTERFLY", "Colorful insect", "Has pretty wings"),
        Triple("TELEPHONE", "Communication device", "Used to call people"),
        Triple("ELEPHANT", "Large animal", "Has a long trunk")
    )

    companion object {
        private const val PREFS_NAME = "KidsGamesPrefs"
        private const val KEY_SPELLING_SCORE = "spelling_score"
        private const val KEY_SPELLING_STREAK = "spelling_streak"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_spelling_bee)

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        initViews()
        loadProgress()
        setupClickListeners()
        setupTextToSpeech()
        setupNewWord()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvScore = findViewById(R.id.tvScore)
        tvLevel = findViewById(R.id.tvLevel)
        tvStreak = findViewById(R.id.tvStreak)
        tvWordChallenge = findViewById(R.id.tvWordChallenge)
        tvWordHint = findViewById(R.id.tvWordHint)
        btnPlayWordAudio = findViewById(R.id.btnPlayWordAudio)
        gridLetterOptions = findViewById(R.id.gridLetterOptions)
        tvCurrentAnswer = findViewById(R.id.tvCurrentAnswer)
        btnClear = findViewById(R.id.btnClear)
        btnSubmit = findViewById(R.id.btnSubmit)
        cardFeedback = findViewById(R.id.cardFeedback)
        tvFeedback = findViewById(R.id.tvFeedback)
        tvFeedbackMessage = findViewById(R.id.tvFeedbackMessage)
        btnNext = findViewById(R.id.btnNext)
        btnEasy = findViewById(R.id.btnEasy)
        btnMedium = findViewById(R.id.btnMedium)
        btnHard = findViewById(R.id.btnHard)
    }

    private fun loadProgress() {
        score = sharedPreferences.getInt(KEY_SPELLING_SCORE, 0)
        streak = sharedPreferences.getInt(KEY_SPELLING_STREAK, 0)
        updateScoreDisplay()
    }

    private fun saveProgress() {
        sharedPreferences.edit()
            .putInt(KEY_SPELLING_SCORE, score)
            .putInt(KEY_SPELLING_STREAK, streak)
            .apply()
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        btnPlayWordAudio.setOnClickListener {
            if (::textToSpeech.isInitialized) {
                textToSpeech.speak(currentWord, TextToSpeech.QUEUE_FLUSH, null, null)
            }
        }

        btnClear.setOnClickListener { clearAnswer() }
        btnSubmit.setOnClickListener { checkAnswer() }
        btnNext.setOnClickListener { setupNewWord() }

        btnEasy.setOnClickListener { changeDifficulty("Easy") }
        btnMedium.setOnClickListener { changeDifficulty("Medium") }
        btnHard.setOnClickListener { changeDifficulty("Hard") }
    }

    private fun setupTextToSpeech() {
        textToSpeech = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            textToSpeech.language = Locale.US
        }
    }

    private fun changeDifficulty(difficulty: String) {
        currentDifficulty = difficulty
        updateDifficultyButtons()
        setupNewWord()
    }

    private fun updateDifficultyButtons() {
        btnEasy.background = if (currentDifficulty == "Easy")
            ContextCompat.getDrawable(this, R.drawable.difficulty_selected_background)
            else ContextCompat.getDrawable(this, R.drawable.difficulty_unselected_background)

        btnMedium.background = if (currentDifficulty == "Medium")
            ContextCompat.getDrawable(this, R.drawable.difficulty_selected_background)
            else ContextCompat.getDrawable(this, R.drawable.difficulty_unselected_background)

        btnHard.background = if (currentDifficulty == "Hard")
            ContextCompat.getDrawable(this, R.drawable.difficulty_selected_background)
            else ContextCompat.getDrawable(this, R.drawable.difficulty_unselected_background)

        btnEasy.setTextColor(if (currentDifficulty == "Easy") Color.WHITE else Color.GRAY)
        btnMedium.setTextColor(if (currentDifficulty == "Medium") Color.WHITE else Color.GRAY)
        btnHard.setTextColor(if (currentDifficulty == "Hard") Color.WHITE else Color.GRAY)

        tvLevel.text = currentDifficulty
    }

    private fun setupNewWord() {
        val words = when (currentDifficulty) {
            "Easy" -> easyWords
            "Medium" -> mediumWords
            "Hard" -> hardWords
            else -> easyWords
        }

        val randomWord = words.random()
        currentWord = randomWord.first
        val hint = randomWord.second

        // Create masked word with missing letters
        missingPositions.clear()
        val numMissing = when (currentDifficulty) {
            "Easy" -> 1
            "Medium" -> 2
            "Hard" -> 3
            else -> 1
        }

        // Select random positions to hide
        val wordLength = currentWord.length
        val availablePositions = (0 until wordLength).toMutableList()
        repeat(numMissing) {
            if (availablePositions.isNotEmpty()) {
                val randomPos = availablePositions.random()
                missingPositions.add(randomPos)
                availablePositions.remove(randomPos)
            }
        }

        // Create masked word
        maskedWord = currentWord.mapIndexed { index, char ->
            if (index in missingPositions) "_" else char.toString()
        }.joinToString(" ")

        userAnswer = maskedWord

        tvWordChallenge.text = maskedWord
        tvCurrentAnswer.text = maskedWord
        tvWordHint.text = "Hint: $hint"

        createLetterOptions()
        cardFeedback.visibility = android.view.View.GONE
        updateScoreDisplay()
    }

    private fun createLetterOptions() {
        gridLetterOptions.removeAllViews()

        // Get correct letters plus some decoy letters
        val correctLetters = missingPositions.map { currentWord[it] }.toMutableList()
        val decoyLetters = mutableListOf<Char>()

        // Add some random decoy letters
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        repeat(5) {
            var randomLetter = alphabet.random()
            while (randomLetter in correctLetters || randomLetter in decoyLetters) {
                randomLetter = alphabet.random()
            }
            decoyLetters.add(randomLetter)
        }

        val allLetters = (correctLetters + decoyLetters).shuffled()

        allLetters.forEach { letter ->
            val button = Button(this).apply {
                text = letter.toString()
                textSize = 18f
                setTextColor(Color.WHITE)
                background = ContextCompat.getDrawable(this@SpellingBeeActivity, R.drawable.letter_button_background)

                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(8, 8, 8, 8)
                }

                setOnClickListener {
                    selectLetter(letter)
                }
            }
            gridLetterOptions.addView(button)
        }
    }

    private fun selectLetter(letter: Char) {
        if (missingPositions.isNotEmpty()) {
            val nextMissingPos = missingPositions.first { pos ->
                userAnswer.split(" ")[pos] == "_"
            }

            val answerArray = userAnswer.split(" ").toMutableList()
            answerArray[nextMissingPos] = letter.toString()
            userAnswer = answerArray.joinToString(" ")

            tvCurrentAnswer.text = userAnswer
        }
    }

    private fun clearAnswer() {
        userAnswer = maskedWord
        tvCurrentAnswer.text = userAnswer
    }

    private fun checkAnswer() {
        val userWord = userAnswer.replace(" ", "")

        if (userWord == currentWord) {
            // Correct answer
            val points = when (currentDifficulty) {
                "Easy" -> 10
                "Medium" -> 20
                "Hard" -> 30
                else -> 10
            }

            score += points
            streak++

            tvFeedback.text = "🎉 Correct!"
            tvFeedback.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            tvFeedbackMessage.text = "Great job! +$points points"

            showToastWithEmoji("✨ Correct! +$points points!")

        } else {
            // Wrong answer
            streak = 0

            tvFeedback.text = "💪 Try Again!"
            tvFeedback.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            tvFeedbackMessage.text = "The correct word is: $currentWord"

            showToastWithEmoji("🤔 Not quite right. Keep trying!")
        }

        cardFeedback.visibility = android.view.View.VISIBLE
        saveProgress()
        updateScoreDisplay()
    }

    private fun updateScoreDisplay() {
        tvScore.text = score.toString()
        tvStreak.text = streak.toString()
    }

    private fun showToastWithEmoji(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }
}