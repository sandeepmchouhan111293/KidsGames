package com.kidsgames

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class WordGamesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Simple layout for now
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 50, 50, 50)
            setBackgroundColor(android.graphics.Color.parseColor("#F0F8FF"))
        }

        // Back button
        val btnBack = Button(this).apply {
            text = "← Back"
            textSize = 18f
            setOnClickListener { finish() }
        }

        // Title
        val title = android.widget.TextView(this).apply {
            text = "🎲 Word Games"
            textSize = 32f
            gravity = android.view.Gravity.CENTER
            setPadding(20, 40, 20, 40)
        }

        // Game buttons
        val btnCrossword = Button(this).apply {
            text = "🧩 Crossword Puzzle"
            textSize = 18f
            setPadding(20, 20, 20, 20)
            setOnClickListener {
                Toast.makeText(this@WordGamesActivity, "🧩 Crossword game coming soon!", Toast.LENGTH_SHORT).show()
            }
        }

        val btnWordSearch = Button(this).apply {
            text = "🔍 Word Search"
            textSize = 18f
            setPadding(20, 20, 20, 20)
            setOnClickListener {
                Toast.makeText(this@WordGamesActivity, "🔍 Word search game coming soon!", Toast.LENGTH_SHORT).show()
            }
        }

        val btnJumbledWords = Button(this).apply {
            text = "🔀 Jumbled Words"
            textSize = 18f
            setPadding(20, 20, 20, 20)
            setOnClickListener {
                Toast.makeText(this@WordGamesActivity, "🔀 Jumbled words game coming soon!", Toast.LENGTH_SHORT).show()
            }
        }

        layout.addView(btnBack)
        layout.addView(title)
        layout.addView(btnCrossword)
        layout.addView(btnWordSearch)
        layout.addView(btnJumbledWords)

        setContentView(layout)
    }
}