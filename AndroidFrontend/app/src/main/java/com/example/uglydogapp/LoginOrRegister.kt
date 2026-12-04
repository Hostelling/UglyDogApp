package com.example.uglydogapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class LoginOrRegister : ComponentActivity() {

    private lateinit var titleText: TextView
    private lateinit var usernameInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_screen)
        initViews()
    }

    private fun initViews() {
        titleText = findViewById(R.id.textView2)
        usernameInput = findViewById(R.id.editTextText)
        passwordInput = findViewById(R.id.editTextTextPassword)
        loginButton = findViewById(R.id.button)

        // Login Button - Temporary Mock Backend Simulation
        loginButton.setOnClickListener {
            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Mock Login Successful! Welcome $username", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, HomeScreenActivity::class.java)
                startActivity(intent)
                finish()
            }
        }

    }
}
