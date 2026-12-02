package com.example.uglydogapp

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.activity.ComponentActivity

class SplashActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.splash_screen)

        val pawImage = findViewById<ImageView>(R.id.pawImageView)

        // 1. Create the Shaking (Rotation) Animation
        val shakeAnim = ObjectAnimator.ofFloat(pawImage, "rotation", -15f, 15f).apply {
            duration = 150                      // Speed of each tilt (milliseconds)
            repeatCount = ObjectAnimator.INFINITE // Keep shaking
            repeatMode = ValueAnimator.REVERSE    // Go back and forth
        }
        shakeAnim.start()

        // 2. Automatically transition to your Login/Home screen after 3 seconds (3000ms)
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, LoginOrRegister::class.java)
            startActivity(intent)
            finish() // Close Splash so user can't press back into it
        }, 3000)
    }
}
