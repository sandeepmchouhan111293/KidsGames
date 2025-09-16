package com.kidsgames

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CreativeWritingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Simple layout for now
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 50, 50, 50)
            setBackgroundColor(android.graphics.Color.parseColor("#FFF0F5"))
        }

        // Back button
        val btnBack = Button(this).apply {
            text = "← Back"
            textSize = 18f
            setOnClickListener { finish() }
        }

        // Title
        val title = android.widget.TextView(this).apply {
            text = "✍️ Creative Writing"
            textSize = 32f
            gravity = android.view.Gravity.CENTER
            setPadding(20, 40, 20, 40)
        }

        // Story prompt
        val prompt = android.widget.TextView(this).apply {
            text = "📝 Complete this story:\n\nOnce upon a time, there was a magical unicorn who could..."
            textSize = 18f
            setPadding(20, 20, 20, 20)
        }

        // Text input
        val etStory = EditText(this).apply {
            hint = "Type your story here..."
            minLines = 5
            setPadding(20, 20, 20, 20)
        }

        // Save button
        val btnSave = Button(this).apply {
            text = "💾 Save Story"
            textSize = 18f
            setPadding(20, 20, 20, 20)
            setOnClickListener {
                val story = etStory.text.toString()
                if (story.isNotEmpty()) {
                    Toast.makeText(this@CreativeWritingActivity, "📚 Story saved! Great creativity!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@CreativeWritingActivity, "✍️ Please write your story first!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        layout.addView(btnBack)
        layout.addView(title)
        layout.addView(prompt)
        layout.addView(etStory)
        layout.addView(btnSave)

        setContentView(layout)
    }
}