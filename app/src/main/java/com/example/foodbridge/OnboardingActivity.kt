package com.example.foodbridge

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class OnboardingActivity : AppCompatActivity() {

    private var currentSlide = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Check if user has already seen onboarding
        val sharedPref = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val isFirstTime = sharedPref.getBoolean("isFirstTime", true)

        if (!isFirstTime) {
            // User has been here before, skip to Main App (Login)
            goToMainActivity()
            return
        }

        setContentView(R.layout.activity_onboarding)

        val slide1 = findViewById<LinearLayout>(R.id.slide1)
        val slide2 = findViewById<LinearLayout>(R.id.slide2)
        val slide3 = findViewById<LinearLayout>(R.id.slide3)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // 2. Button Logic
        btnNext.setOnClickListener {
            if (currentSlide == 1) {
                slide1.visibility = View.GONE
                slide2.visibility = View.VISIBLE
                currentSlide = 2
            } else if (currentSlide == 2) {
                slide2.visibility = View.GONE
                slide3.visibility = View.VISIBLE
                btnNext.text = "Get Started" // Change button text on last slide
                currentSlide = 3
            } else {
                // User finished reading, save "seen" status
                val editor = sharedPref.edit()
                editor.putBoolean("isFirstTime", false)
                editor.apply()

                goToMainActivity()
            }
        }
    }

    private fun goToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish() // Prevents user from pressing "Back" to return to slides
    }
}