package com.example.uglydogapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley

class HomeScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home_screen)

        val submitPhotoButton = findViewById<Button>(R.id.button3)
        val browseButton = findViewById<Button>(R.id.button7)
        val leaderboardButton = findViewById<Button>(R.id.button8)
        val logoutButton = findViewById<Button>(R.id.buttonLogout)

        submitPhotoButton.setOnClickListener {
            startActivity(Intent(this, SubmitPhotoActivity::class.java))
        }

        browseButton.setOnClickListener {
            Toast.makeText(this, "Opening Browse Ugly Dogs...", Toast.LENGTH_SHORT).show()
        }

        leaderboardButton.setOnClickListener {
            Toast.makeText(this, "Opening Ugliest Dog Leaderboard...", Toast.LENGTH_SHORT).show()
        }

        logoutButton.setOnClickListener {
            logout()
        }
    }

    private fun logout() {
        val request = JsonObjectRequest(
            Request.Method.POST,
            "$BASE/logout",
            null,
            { _ ->
                navigateToLogin()
            },
            { _ ->
                // Even on error or timeout, navigate back to login/register
                navigateToLogin()
            }
        ).apply {
            retryPolicy = com.android.volley.DefaultRetryPolicy(
                10000,
                com.android.volley.DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            )
        }
        Volley.newRequestQueue(this).add(request)
    }

    private fun navigateToLogin() {
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginOrRegister::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
