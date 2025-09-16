package com.kidsgames

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SubjectActivity : AppCompatActivity() {

    private lateinit var btnBack: Button
    private lateinit var tvSubjectIcon: TextView
    private lateinit var tvSubjectName: TextView
    private lateinit var tvWelcomeMessage: TextView
    private lateinit var btnUploadPDF: Button
    private lateinit var layoutUploadStatus: LinearLayout
    private lateinit var tvUploadedFileName: TextView
    private lateinit var btnRemoveFile: Button
    private lateinit var recyclerViewFiles: RecyclerView
    private lateinit var tvNoFiles: TextView
    private lateinit var btnStartLearning: Button
    private lateinit var btnPracticeQuiz: Button

    private var currentSubject: String = ""
    private var uploadedFiles = mutableListOf<String>()

    companion object {
        const val EXTRA_SUBJECT_NAME = "subject_name"
        const val EXTRA_SUBJECT_ICON = "subject_icon"
    }

    private val pickPDFLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                handlePDFUpload(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subject)

        initViews()
        setupSubjectInfo()
        setupClickListeners()
        updateUI()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvSubjectIcon = findViewById(R.id.tvSubjectIcon)
        tvSubjectName = findViewById(R.id.tvSubjectName)
        tvWelcomeMessage = findViewById(R.id.tvWelcomeMessage)
        btnUploadPDF = findViewById(R.id.btnUploadPDF)
        layoutUploadStatus = findViewById(R.id.layoutUploadStatus)
        tvUploadedFileName = findViewById(R.id.tvUploadedFileName)
        btnRemoveFile = findViewById(R.id.btnRemoveFile)
        recyclerViewFiles = findViewById(R.id.recyclerViewFiles)
        tvNoFiles = findViewById(R.id.tvNoFiles)
        btnStartLearning = findViewById(R.id.btnStartLearning)
        btnPracticeQuiz = findViewById(R.id.btnPracticeQuiz)

        recyclerViewFiles.layoutManager = LinearLayoutManager(this)
    }

    private fun setupSubjectInfo() {
        currentSubject = intent.getStringExtra(EXTRA_SUBJECT_NAME) ?: "English"
        val subjectIcon = intent.getStringExtra(EXTRA_SUBJECT_ICON) ?: "📖"

        tvSubjectName.text = currentSubject
        tvSubjectIcon.text = subjectIcon
        tvWelcomeMessage.text = "🎉 Welcome to $currentSubject Learning! 🎉"
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnUploadPDF.setOnClickListener {
            openPDFPicker()
        }

        btnRemoveFile.setOnClickListener {
            removeUploadedFile()
        }

        btnStartLearning.setOnClickListener {
            if (uploadedFiles.isNotEmpty()) {
                showToastWithEmoji("🚀 Starting your $currentSubject learning journey!")
                navigateToLearningActivities()
            } else {
                showToastWithEmoji("📚 Please upload some learning materials first!")
            }
        }

        btnPracticeQuiz.setOnClickListener {
            if (uploadedFiles.isNotEmpty()) {
                showToastWithEmoji("🧩 Let's test your knowledge!")
                // Navigate to quiz module
            } else {
                showToastWithEmoji("📝 Upload materials first to generate quizzes!")
            }
        }
    }

    private fun openPDFPicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "application/pdf"
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        try {
            pickPDFLauncher.launch(
                Intent.createChooser(intent, "Select PDF File")
            )
        } catch (e: Exception) {
            showToastWithEmoji("📱 Please install a file manager app to upload PDFs")
        }
    }

    private fun handlePDFUpload(uri: Uri) {
        try {
            val fileName = getFileName(uri) ?: "document.pdf"

            // Add to uploaded files list
            uploadedFiles.add(fileName)

            showToastWithEmoji("✅ PDF uploaded successfully!")

            // Update UI
            updateUI()

        } catch (e: Exception) {
            showToastWithEmoji("❌ Failed to upload PDF. Please try again.")
        }
    }

    private fun getFileName(uri: Uri): String? {
        return try {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex("_display_name")
                    if (nameIndex != -1) {
                        cursor.getString(nameIndex)
                    } else {
                        "document.pdf"
                    }
                } else {
                    "document.pdf"
                }
            }
        } catch (e: Exception) {
            "document.pdf"
        }
    }

    private fun removeUploadedFile() {
        if (uploadedFiles.isNotEmpty()) {
            uploadedFiles.removeLastOrNull()
            showToastWithEmoji("🗑️ File removed successfully!")
            updateUI()
        }
    }

    private fun updateUI() {
        if (uploadedFiles.isNotEmpty()) {
            // Show upload status
            layoutUploadStatus.visibility = View.VISIBLE
            tvUploadedFileName.text = uploadedFiles.last()

            // Hide "no files" message
            tvNoFiles.visibility = View.GONE

            // Enable learning buttons
            btnStartLearning.isEnabled = true
            btnPracticeQuiz.isEnabled = true

            // Update button colors to enabled state
            btnStartLearning.alpha = 1.0f
            btnPracticeQuiz.alpha = 1.0f

        } else {
            // Hide upload status
            layoutUploadStatus.visibility = View.GONE

            // Show "no files" message
            tvNoFiles.visibility = View.VISIBLE

            // Disable learning buttons
            btnStartLearning.isEnabled = false
            btnPracticeQuiz.isEnabled = false

            // Update button colors to disabled state
            btnStartLearning.alpha = 0.5f
            btnPracticeQuiz.alpha = 0.5f
        }

        // Update files count in button text
        btnUploadPDF.text = if (uploadedFiles.isEmpty()) {
            "📄 Choose PDF File"
        } else {
            "📄 Add Another PDF (${uploadedFiles.size} uploaded)"
        }
    }

    private fun navigateToLearningActivities() {
        val intent = Intent(this, LearningActivitiesActivity::class.java).apply {
            putExtra(LearningActivitiesActivity.EXTRA_SUBJECT_NAME, currentSubject)
            putExtra(LearningActivitiesActivity.EXTRA_SUBJECT_ICON, intent.getStringExtra(EXTRA_SUBJECT_ICON))
            putStringArrayListExtra(LearningActivitiesActivity.EXTRA_UPLOADED_FILES, ArrayList(uploadedFiles))
        }
        startActivity(intent)
    }

    private fun showToastWithEmoji(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}