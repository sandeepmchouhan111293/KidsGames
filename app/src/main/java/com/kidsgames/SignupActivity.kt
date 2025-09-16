package com.kidsgames

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class SignupActivity : AppCompatActivity() {

    private lateinit var etFullName: TextInputEditText
    private lateinit var etUsername: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etMobile: TextInputEditText
    private lateinit var etAge: TextInputEditText
    private lateinit var rgGender: RadioGroup
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText
    private lateinit var btnCreateAccount: Button
    private lateinit var btnBackToLogin: Button
    private lateinit var sharedPreferences: SharedPreferences

    companion object {
        private const val PREFS_NAME = "KidsGamesPrefs"
        private const val KEY_USERS = "users"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        etFullName = findViewById(R.id.etFullName)
        etUsername = findViewById(R.id.etUsername)
        etEmail = findViewById(R.id.etEmail)
        etMobile = findViewById(R.id.etMobile)
        etAge = findViewById(R.id.etAge)
        rgGender = findViewById(R.id.rgGender)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnCreateAccount = findViewById(R.id.btnCreateAccount)
        btnBackToLogin = findViewById(R.id.btnBackToLogin)
    }

    private fun setupClickListeners() {
        btnCreateAccount.setOnClickListener {
            if (validateAllFields()) {
                createAccount()
            }
        }

        btnBackToLogin.setOnClickListener {
            finish()
        }
    }

    private fun validateAllFields(): Boolean {
        val fullName = etFullName.text.toString().trim()
        val username = etUsername.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val mobile = etMobile.text.toString().trim()
        val age = etAge.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()
        val selectedGenderId = rgGender.checkedRadioButtonId

        return when {
            fullName.isEmpty() -> {
                showToast("Please enter your full name")
                false
            }
            fullName.length < 2 -> {
                showToast("Full name must be at least 2 characters")
                false
            }
            username.isEmpty() -> {
                showToast("Please enter a username")
                false
            }
            username.length < 3 -> {
                showToast("Username must be at least 3 characters")
                false
            }
            email.isEmpty() -> {
                showToast("Please enter your email address")
                false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                showToast("Please enter a valid email address")
                false
            }
            mobile.isEmpty() -> {
                showToast("Please enter your mobile number")
                false
            }
            mobile.length < 10 -> {
                showToast("Please enter a valid mobile number")
                false
            }
            age.isEmpty() -> {
                showToast("Please enter your age")
                false
            }
            age.toIntOrNull() == null || age.toInt() < 3 || age.toInt() > 100 -> {
                showToast("Please enter a valid age (3-100)")
                false
            }
            selectedGenderId == -1 -> {
                showToast("Please select your gender")
                false
            }
            password.isEmpty() -> {
                showToast("Please enter a password")
                false
            }
            password.length < 6 -> {
                showToast("Password must be at least 6 characters")
                false
            }
            confirmPassword.isEmpty() -> {
                showToast("Please confirm your password")
                false
            }
            password != confirmPassword -> {
                showToast("Passwords do not match")
                false
            }
            isUsernameExists(username) -> {
                showToast("Username already exists. Please choose a different one.")
                false
            }
            isEmailExists(email) -> {
                showToast("Email already registered. Please use a different email.")
                false
            }
            else -> true
        }
    }

    private fun createAccount() {
        val fullName = etFullName.text.toString().trim()
        val username = etUsername.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val mobile = etMobile.text.toString().trim()
        val age = etAge.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val gender = getSelectedGender()

        val userData = mapOf(
            "fullName" to fullName,
            "username" to username,
            "email" to email,
            "mobile" to mobile,
            "age" to age,
            "gender" to gender,
            "password" to password
        )

        saveUserData(userData)
        showToast("Account created successfully!")

        val resultIntent = Intent()
        resultIntent.putExtra("username", username)
        resultIntent.putExtra("password", password)
        setResult(RESULT_OK, resultIntent)
        finish()
    }

    private fun getSelectedGender(): String {
        return when (rgGender.checkedRadioButtonId) {
            R.id.rbMale -> "Male"
            R.id.rbFemale -> "Female"
            R.id.rbOther -> "Other"
            else -> ""
        }
    }

    private fun isUsernameExists(username: String): Boolean {
        val users = getUsersFromStorage()
        return users.any { it["username"] == username }
    }

    private fun isEmailExists(email: String): Boolean {
        val users = getUsersFromStorage()
        return users.any { it["email"] == email }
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

    private fun saveUserData(userData: Map<String, String>) {
        val users = getUsersFromStorage().toMutableList()
        users.add(userData)

        val usersString = users.joinToString("||") { user ->
            user.map { "${it.key}=${it.value}" }.joinToString("|")
        }

        sharedPreferences.edit().putString(KEY_USERS, usersString).apply()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}