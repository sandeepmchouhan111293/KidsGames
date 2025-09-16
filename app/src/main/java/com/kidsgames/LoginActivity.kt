package com.kidsgames

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    private lateinit var etUsername: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: Button
    private lateinit var btnSignup: Button
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        private const val PREFS_NAME = "KidsGamesPrefs"
        private const val KEY_USERS = "users"
        private const val SIGNUP_REQUEST_CODE = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnSignup = findViewById(R.id.btnSignup)
    }

    private fun setupClickListeners() {
        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (validateInput(username, password)) {
                performLogin(username, password)
            }
        }

        btnSignup.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivityForResult(intent, SIGNUP_REQUEST_CODE)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SIGNUP_REQUEST_CODE && resultCode == RESULT_OK) {
            data?.let {
                val username = it.getStringExtra("username")
                val password = it.getStringExtra("password")
                if (username != null && password != null) {
                    etUsername.setText(username)
                    etPassword.setText(password)
                    Toast.makeText(this, "Account created! You can now login.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun validateInput(username: String, password: String): Boolean {
        return when {
            username.isEmpty() -> {
                Toast.makeText(this, "Please enter username", Toast.LENGTH_SHORT).show()
                false
            }
            username.length < 3 -> {
                Toast.makeText(this, "Username must be at least 3 characters", Toast.LENGTH_SHORT).show()
                false
            }
            password.isEmpty() -> {
                Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show()
                false
            }
            password.length < 4 -> {
                Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show()
                false
            }
            else -> true
        }
    }

    private fun performLogin(username: String, password: String) {
        val users = getUsersFromStorage()

        val user = users.find { it["username"] == username && it["password"] == password }
        if (user != null) {
            // Store current user for dashboard personalization
            sharedPreferences.edit().putString("current_user", username).apply()

            Toast.makeText(this, "Welcome ${user["fullName"]}!", Toast.LENGTH_SHORT).show()
            navigateToDashboard()
        } else {
            Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show()
        }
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

    private fun navigateToDashboard() {
        val intent = Intent(this, DashboardActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun clearFields() {
        etUsername.setText("")
        etPassword.setText("")
    }
}