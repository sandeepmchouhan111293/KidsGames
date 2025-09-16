package com.kidsgames

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class ReadingActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var btnBack: Button
    private lateinit var progressReading: ProgressBar
    private lateinit var tvReadingProgress: TextView
    private lateinit var tvStoryTitle: TextView
    private lateinit var tvStoryContent: TextView
    private lateinit var btnReadAloud: Button
    private lateinit var btnPauseReading: Button
    private lateinit var btnGuidedReading: Button
    private lateinit var btnSelfReading: Button
    private lateinit var seekBarSpeed: SeekBar
    private lateinit var tvSpeedValue: TextView
    private lateinit var btnPreviousPage: Button
    private lateinit var btnNextPage: Button
    private lateinit var tvPagesRead: TextView
    private lateinit var tvReadingTime: TextView

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var textToSpeech: TextToSpeech
    private var isReading = false
    private var currentPageIndex = 0
    private var readingStartTime = 0L
    private var totalReadingTime = 0L

    private val storyPages = listOf(
        Pair("🌟 The Magic Garden",
            "Once upon a time, there was a little girl named Emma who discovered a magical garden behind her house. The flowers could talk, and the butterflies sang beautiful songs."),
        Pair("🌺 The Talking Flowers",
            "Emma walked closer to a bright red rose. 'Hello, little girl!' said the rose in a sweet voice. 'Welcome to our magical world where everything is alive and happy!'"),
        Pair("🦋 The Singing Butterflies",
            "Suddenly, colorful butterflies surrounded Emma, singing the most beautiful melody she had ever heard. Their wings sparkled like tiny rainbows in the sunlight."),
        Pair("🌳 The Wise Old Tree",
            "In the center of the garden stood a magnificent oak tree. 'I am the keeper of this garden,' the tree spoke with a deep, gentle voice. 'I have many stories to tell.'"),
        Pair("🌈 The Rainbow Bridge",
            "The old tree showed Emma a shimmering rainbow bridge that appeared over a crystal-clear stream. 'This bridge leads to the land of dreams,' explained the tree."),
        Pair("⭐ The Adventure Continues",
            "Emma stepped onto the rainbow bridge, feeling as light as a feather. She knew this was just the beginning of her magical adventures in the enchanted garden."),
        Pair("🎯 The End",
            "And from that day forward, Emma visited the magical garden every afternoon, making new friends and discovering wonderful secrets. The End.")
    )

    companion object {
        private const val PREFS_NAME = "KidsGamesPrefs"
        private const val KEY_PAGES_READ = "pages_read"
        private const val KEY_READING_TIME = "total_reading_time"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reading)

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        initViews()
        loadProgress()
        setupClickListeners()
        setupTextToSpeech()
        displayCurrentPage()
        startReadingTimer()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        progressReading = findViewById(R.id.progressReading)
        tvReadingProgress = findViewById(R.id.tvReadingProgress)
        tvStoryTitle = findViewById(R.id.tvStoryTitle)
        tvStoryContent = findViewById(R.id.tvStoryContent)
        btnReadAloud = findViewById(R.id.btnReadAloud)
        btnPauseReading = findViewById(R.id.btnPauseReading)
        btnGuidedReading = findViewById(R.id.btnGuidedReading)
        btnSelfReading = findViewById(R.id.btnSelfReading)
        seekBarSpeed = findViewById(R.id.seekBarSpeed)
        tvSpeedValue = findViewById(R.id.tvSpeedValue)
        btnPreviousPage = findViewById(R.id.btnPreviousPage)
        btnNextPage = findViewById(R.id.btnNextPage)
        tvPagesRead = findViewById(R.id.tvPagesRead)
        tvReadingTime = findViewById(R.id.tvReadingTime)
    }

    private fun loadProgress() {
        val pagesRead = sharedPreferences.getInt(KEY_PAGES_READ, 0)
        totalReadingTime = sharedPreferences.getLong(KEY_READING_TIME, 0)

        tvPagesRead.text = pagesRead.toString()
        updateReadingTimeDisplay()
    }

    private fun saveProgress() {
        val currentPagesRead = currentPageIndex + 1
        sharedPreferences.edit()
            .putInt(KEY_PAGES_READ, maxOf(currentPagesRead, sharedPreferences.getInt(KEY_PAGES_READ, 0)))
            .putLong(KEY_READING_TIME, totalReadingTime)
            .apply()
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            stopReading()
            finish()
        }

        btnReadAloud.setOnClickListener {
            if (isReading) {
                stopReading()
            } else {
                startReadAloud()
            }
        }

        btnPauseReading.setOnClickListener {
            stopReading()
        }

        btnGuidedReading.setOnClickListener {
            showToastWithEmoji("👁️ Guided reading mode activated!")
            startReadAloud()
        }

        btnSelfReading.setOnClickListener {
            showToastWithEmoji("📖 Self-reading mode. Read at your own pace!")
            stopReading()
        }

        seekBarSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateSpeedDisplay(progress)
                if (::textToSpeech.isInitialized) {
                    val speed = 0.5f + (progress / 100f)
                    textToSpeech.setSpeechRate(speed)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        btnPreviousPage.setOnClickListener {
            if (currentPageIndex > 0) {
                currentPageIndex--
                displayCurrentPage()
                stopReading()
            }
        }

        btnNextPage.setOnClickListener {
            if (currentPageIndex < storyPages.size - 1) {
                currentPageIndex++
                displayCurrentPage()
                stopReading()
            }
        }
    }

    private fun setupTextToSpeech() {
        textToSpeech = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            textToSpeech.language = Locale.US
            val speed = 0.5f + (seekBarSpeed.progress / 100f)
            textToSpeech.setSpeechRate(speed)
        }
    }

    private fun displayCurrentPage() {
        if (currentPageIndex < storyPages.size) {
            val (title, content) = storyPages[currentPageIndex]
            tvStoryTitle.text = title
            tvStoryContent.text = content

            // Update progress
            val progressPercent = ((currentPageIndex + 1) * 100) / storyPages.size
            progressReading.progress = progressPercent
            tvReadingProgress.text = "${currentPageIndex + 1}/${storyPages.size}"

            // Update navigation buttons
            btnPreviousPage.isEnabled = currentPageIndex > 0
            btnNextPage.isEnabled = currentPageIndex < storyPages.size - 1

            // Update button text for last page
            if (currentPageIndex == storyPages.size - 1) {
                btnNextPage.text = "🏁 Finish Story"
            } else {
                btnNextPage.text = "Next ➡️"
            }
        }
    }

    private fun startReadAloud() {
        if (::textToSpeech.isInitialized && currentPageIndex < storyPages.size) {
            val content = storyPages[currentPageIndex].second
            textToSpeech.speak(content, TextToSpeech.QUEUE_FLUSH, null, null)

            isReading = true
            btnReadAloud.text = "⏹️ Stop"
            showToastWithEmoji("🔊 Reading story aloud...")
        }
    }

    private fun stopReading() {
        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
        }
        isReading = false
        btnReadAloud.text = "🔊 Read Aloud"
    }

    private fun updateSpeedDisplay(progress: Int) {
        val speedText = when {
            progress < 25 -> "Very Slow"
            progress < 50 -> "Slow"
            progress < 75 -> "Normal"
            progress < 90 -> "Fast"
            else -> "Very Fast"
        }
        tvSpeedValue.text = speedText
    }

    private fun startReadingTimer() {
        readingStartTime = System.currentTimeMillis()

        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                val currentTime = System.currentTimeMillis()
                val sessionTime = currentTime - readingStartTime
                totalReadingTime += 1000 // Add 1 second

                updateReadingTimeDisplay()
                saveProgress()

                handler.postDelayed(this, 1000) // Update every second
            }
        }
        handler.post(runnable)
    }

    private fun updateReadingTimeDisplay() {
        val minutes = (totalReadingTime / 1000) / 60
        val seconds = (totalReadingTime / 1000) % 60

        if (minutes > 0) {
            tvReadingTime.text = "${minutes} min"
        } else {
            tvReadingTime.text = "${seconds} sec"
        }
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
        saveProgress()
    }

    override fun onPause() {
        super.onPause()
        stopReading()
        saveProgress()
    }
}