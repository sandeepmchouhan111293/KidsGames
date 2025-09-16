package com.kidsgames

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ComprehensionActivity : AppCompatActivity() {

    private lateinit var btnBack: Button
    private lateinit var tvScore: TextView
    private lateinit var btnOption1: Button
    private lateinit var btnOption2: Button
    private lateinit var btnOption3: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_comprehension)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvScore = findViewById(R.id.tvScore)
        btnOption1 = findViewById(R.id.btnOption1)
        btnOption2 = findViewById(R.id.btnOption2)
        btnOption3 = findViewById(R.id.btnOption3)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        btnOption1.setOnClickListener {
            Toast.makeText(this, "🎉 Correct! Light and warmth!", Toast.LENGTH_SHORT).show()
            tvScore.text = "10"
        }

        btnOption2.setOnClickListener {
            Toast.makeText(this, "❌ Try again! The sun gives light and warmth.", Toast.LENGTH_SHORT).show()
        }

        btnOption3.setOnClickListener {
            Toast.makeText(this, "❌ Not quite! Think about what the sun provides.", Toast.LENGTH_SHORT).show()
        }
    }
}