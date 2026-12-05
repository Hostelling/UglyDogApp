package com.example.uglydogapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity

class HomeScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home_screen)

        val submitPhotoButton = findViewById<Button>(R.id.button3)
        val browseButton = findViewById<Button>(R.id.button7)
        val leaderboardButton = findViewById<Button>(R.id.button8)

        submitPhotoButton.setOnClickListener {
            startActivity(Intent(this, SubmitPhotoActivity::class.java))
        }

        browseButton.setOnClickListener {
            Toast.makeText(this, "Opening Browse Ugly Dogs...", Toast.LENGTH_SHORT).show()
        }

        leaderboardButton.setOnClickListener {
            Toast.makeText(this, "Opening Ugliest Dog Leaderboard...", Toast.LENGTH_SHORT).show()
        }
    }
}

