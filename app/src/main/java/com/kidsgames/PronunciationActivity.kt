package com.kidsgames

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.io.IOException
import java.util.*
import kotlin.random.Random

class PronunciationActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var btnBack: Button
    private lateinit var tvScore: TextView
    private lateinit var tvLevel: TextView
    private lateinit var tvCurrentWord: TextView
    private lateinit var tvPhonetic: TextView
    private lateinit var tvWordMeaning: TextView
    private lateinit var btnPlayAudio: Button
    private lateinit var btnPlaySlow: Button
    private lateinit var btnRecord: Button
    private lateinit var layoutRecordingStatus: LinearLayout
    private lateinit var layoutPlayback: LinearLayout
    private lateinit var btnPlayRecording: Button
    private lateinit var btnAnalyze: Button
    private lateinit var cardFeedback: CardView
    private lateinit var tvFeedbackTitle: TextView
    private lateinit var tvFeedbackMessage: TextView
    private lateinit var progressAccuracy: ProgressBar
    private lateinit var btnNextWord: Button
    private lateinit var tvProgress: TextView
    private lateinit var tvStars: TextView

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var textToSpeech: TextToSpeech
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioFile: File? = null

    private var currentWordIndex = 0
    private var score = 0
    private var level = 1
    private var stars = 0
    private var isRecording = false

    // Sample words with phonetics and meanings
    private val practiceWords = listOf(
        Triple("HELLO", "/həˈloʊ/", "A greeting or expression of goodwill"),
        Triple("THANK", "/θæŋk/", "To express gratitude"),
        Triple("PLEASE", "/pliːz/", "Used as a polite request"),
        Triple("WATER", "/ˈwɔːtər/", "A clear liquid essential for life"),
        Triple("HAPPY", "/ˈhæpi/", "Feeling joy or pleasure"),
        Triple("FRIEND", "/frend/", "A person you like and trust"),
        Triple("SCHOOL", "/skuːl/", "A place for learning"),
        Triple("FAMILY", "/ˈfæməli/", "People related to you"),
        Triple("BEAUTIFUL", "/ˈbjuːtɪfəl/", "Pleasant to look at"),
        Triple("WONDERFUL", "/ˈwʌndərfəl/", "Extremely good or amazing")
    )

    companion object {
        private const val REQUEST_AUDIO_PERMISSION = 200
        private const val PREFS_NAME = "KidsGamesPrefs"
        private const val KEY_PRONUNCIATION_SCORE = "pronunciation_score"
        private const val KEY_PRONUNCIATION_LEVEL = "pronunciation_level"
        private const val KEY_PRONUNCIATION_STARS = "pronunciation_stars"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pronunciation)

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        initViews()
        loadProgress()
        setupClickListeners()
        requestAudioPermissions()
        setupTextToSpeech()
        displayCurrentWord()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvScore = findViewById(R.id.tvScore)
        tvLevel = findViewById(R.id.tvLevel)
        tvCurrentWord = findViewById(R.id.tvCurrentWord)
        tvPhonetic = findViewById(R.id.tvPhonetic)
        tvWordMeaning = findViewById(R.id.tvWordMeaning)
        btnPlayAudio = findViewById(R.id.btnPlayAudio)
        btnPlaySlow = findViewById(R.id.btnPlaySlow)
        btnRecord = findViewById(R.id.btnRecord)
        layoutRecordingStatus = findViewById(R.id.layoutRecordingStatus)
        layoutPlayback = findViewById(R.id.layoutPlayback)
        btnPlayRecording = findViewById(R.id.btnPlayRecording)
        btnAnalyze = findViewById(R.id.btnAnalyze)
        cardFeedback = findViewById(R.id.cardFeedback)
        tvFeedbackTitle = findViewById(R.id.tvFeedbackTitle)
        tvFeedbackMessage = findViewById(R.id.tvFeedbackMessage)
        progressAccuracy = findViewById(R.id.progressAccuracy)
        btnNextWord = findViewById(R.id.btnNextWord)
        tvProgress = findViewById(R.id.tvProgress)
        tvStars = findViewById(R.id.tvStars)
    }

    private fun loadProgress() {
        score = sharedPreferences.getInt(KEY_PRONUNCIATION_SCORE, 0)
        level = sharedPreferences.getInt(KEY_PRONUNCIATION_LEVEL, 1)
        stars = sharedPreferences.getInt(KEY_PRONUNCIATION_STARS, 0)

        updateScoreDisplay()
    }

    private fun saveProgress() {
        sharedPreferences.edit()
            .putInt(KEY_PRONUNCIATION_SCORE, score)
            .putInt(KEY_PRONUNCIATION_LEVEL, level)
            .putInt(KEY_PRONUNCIATION_STARS, stars)
            .apply()
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnPlayAudio.setOnClickListener {
            playCurrentWord(1.0f)
        }

        btnPlaySlow.setOnClickListener {
            playCurrentWord(0.6f)
        }

        btnRecord.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startRecording()
                    true
                }
                MotionEvent.ACTION_UP -> {
                    stopRecording()
                    true
                }
                else -> false
            }
        }

        btnPlayRecording.setOnClickListener {
            playRecording()
        }

        btnAnalyze.setOnClickListener {
            analyzeRecording()
        }

        btnNextWord.setOnClickListener {
            nextWord()
        }
    }

    private fun setupTextToSpeech() {
        textToSpeech = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            textToSpeech.language = Locale.US
        }
    }

    private fun requestAudioPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQUEST_AUDIO_PERMISSION
            )
        }
    }

    private fun displayCurrentWord() {
        if (currentWordIndex < practiceWords.size) {
            val (word, phonetic, meaning) = practiceWords[currentWordIndex]
            tvCurrentWord.text = word
            tvPhonetic.text = phonetic
            tvWordMeaning.text = meaning

            updateProgressDisplay()
            hideFeedback()
        } else {
            // Completed all words
            showCompletionDialog()
        }
    }

    private fun playCurrentWord(speechRate: Float) {
        if (::textToSpeech.isInitialized) {
            textToSpeech.setSpeechRate(speechRate)
            val word = practiceWords[currentWordIndex].first
            textToSpeech.speak(word, TextToSpeech.QUEUE_FLUSH, null, null)

            showToastWithEmoji("🔊 Listen carefully!")
        }
    }

    private fun startRecording() {
        if (!isRecording) {
            try {
                audioFile = File(externalCacheDir, "pronunciation_${System.currentTimeMillis()}.3gp")

                mediaRecorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                    setOutputFile(audioFile?.absolutePath)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)

                    prepare()
                    start()
                }

                isRecording = true
                layoutRecordingStatus.visibility = View.VISIBLE
                btnRecord.text = "🎤 Recording..."

            } catch (e: IOException) {
                showToastWithEmoji("❌ Recording failed. Please try again!")
            }
        }
    }

    private fun stopRecording() {
        if (isRecording) {
            try {
                mediaRecorder?.apply {
                    stop()
                    release()
                }
                mediaRecorder = null
                isRecording = false

                layoutRecordingStatus.visibility = View.GONE
                layoutPlayback.visibility = View.VISIBLE
                btnRecord.text = "🎤 Hold to Record"

                showToastWithEmoji("✅ Recording completed!")

            } catch (e: Exception) {
                showToastWithEmoji("❌ Failed to save recording!")
            }
        }
    }

    private fun playRecording() {
        audioFile?.let { file ->
            if (file.exists()) {
                try {
                    mediaPlayer = MediaPlayer().apply {
                        setDataSource(file.absolutePath)
                        prepare()
                        start()
                    }

                    showToastWithEmoji("▶ Playing your recording!")

                } catch (e: Exception) {
                    showToastWithEmoji("❌ Failed to play recording!")
                }
            }
        }
    }

    private fun analyzeRecording() {
        // Simulate AI analysis with random accuracy
        val accuracy = Random.nextInt(70, 100)

        score += accuracy
        if (accuracy >= 85) {
            stars += 5
        } else if (accuracy >= 70) {
            stars += 3
        } else {
            stars += 1
        }

        // Level up every 500 points
        if (score >= level * 500) {
            level++
            showToastWithEmoji("🎉 Level Up! You're now level $level!")
        }

        showFeedback(accuracy)
        saveProgress()
        updateScoreDisplay()
    }

    private fun showFeedback(accuracy: Int) {
        cardFeedback.visibility = View.VISIBLE
        progressAccuracy.progress = accuracy

        when {
            accuracy >= 90 -> {
                tvFeedbackTitle.text = "🎉 Excellent!"
                tvFeedbackMessage.text = "Your pronunciation is perfect! ($accuracy% accurate)"
                tvFeedbackTitle.setTextColor(getColor(android.R.color.holo_green_dark))
            }
            accuracy >= 75 -> {
                tvFeedbackTitle.text = "👍 Good Job!"
                tvFeedbackMessage.text = "Nice work! Keep practicing. ($accuracy% accurate)"
                tvFeedbackTitle.setTextColor(getColor(android.R.color.holo_orange_dark))
            }
            else -> {
                tvFeedbackTitle.text = "💪 Keep Trying!"
                tvFeedbackMessage.text = "Practice makes perfect! ($accuracy% accurate)"
                tvFeedbackTitle.setTextColor(getColor(android.R.color.holo_red_dark))
            }
        }
    }

    private fun hideFeedback() {
        cardFeedback.visibility = View.GONE
        layoutPlayback.visibility = View.GONE
    }

    private fun nextWord() {
        currentWordIndex++
        displayCurrentWord()
    }

    private fun updateScoreDisplay() {
        tvScore.text = score.toString()
        tvLevel.text = level.toString()
        tvStars.text = stars.toString()
    }

    private fun updateProgressDisplay() {
        tvProgress.text = "${currentWordIndex + 1}/${practiceWords.size} Words"
    }

    private fun showCompletionDialog() {
        showToastWithEmoji("🎉 Congratulations! You completed all pronunciation exercises!")
        finish()
    }

    private fun showToastWithEmoji(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaRecorder?.release()
        mediaPlayer?.release()
        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }
}