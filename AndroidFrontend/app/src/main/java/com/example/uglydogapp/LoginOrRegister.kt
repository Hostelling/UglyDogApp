package com.example.uglydogapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.VolleyError
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

const val BASE = "http://10.0.2.2:3001/api"

class LoginOrRegister : ComponentActivity() {

    private lateinit var titleText: TextView
    private lateinit var usernameInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var registerButton: Button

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
        registerButton = findViewById(R.id.button4)

        loginButton.setOnClickListener {
            val email = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString()

            when {
                email.isEmpty() || password.isEmpty() -> {
                    Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
                }
                email.length < 3 || email.length > 50 -> {
                    Toast.makeText(this, "Email must be 3-50 characters", Toast.LENGTH_SHORT).show()
                }
                password.length < 6 || password.length > 20 -> {
                    Toast.makeText(this, "Password must be 6-20 characters", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    login(email, password)
                }
            }
        }

        registerButton.setOnClickListener {
            val email = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString()

            when {
                email.isEmpty() || password.isEmpty() -> {
                    Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
                }
                email.length < 3 || email.length > 50 -> {
                    Toast.makeText(this, "Email must be 3-50 characters", Toast.LENGTH_SHORT).show()
                }
                password.length < 6 || password.length > 20 -> {
                    Toast.makeText(this, "Password must be 6-20 characters", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    register(email, password)
                }
            }
        }
    }

    private fun login(email: String, password: String) {
        val jsonBody = JSONObject().apply {
            put("email", email)
            put("password", password)
        }
        val request = object : JsonObjectRequest(
            Request.Method.POST,
            "$BASE/login",
            jsonBody,
            { response ->
                android.util.Log.d("BackendConnection", "Success: $response")
                val name = response.optString("name", email)
                Toast.makeText(this, "Welcome $name", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, HomeScreenActivity::class.java))
                finish()
            },
            { error ->
                android.util.Log.e("BackendConnection", "Error: ${error.message}", error)
                Toast.makeText(this, errorMessage(error), Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getHeaders(): Map<String, String> {
                return mapOf("Connection" to "close")
            }
        }.apply {
            retryPolicy = com.android.volley.DefaultRetryPolicy(
                15000,
                com.android.volley.DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            )
        }
        Volley.newRequestQueue(this).add(request)
    }

    private fun register(email: String, password: String) {
        val jsonBody = JSONObject().apply {
            put("email", email)
            put("password", password)
        }
        val request = object : JsonObjectRequest(
            Request.Method.POST,
            "$BASE/register",
            jsonBody,
            { response ->
                android.util.Log.d("BackendConnection", "Register Success: $response")
                val name = response.optString("name", email)
                Toast.makeText(this, "Registered & logged in! Welcome $name", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, HomeScreenActivity::class.java))
                finish()
            },
            { error ->
                android.util.Log.e("BackendConnection", "Register Error: ${error.message}", error)
                Toast.makeText(this, errorMessage(error), Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getHeaders(): Map<String, String> {
                return mapOf("Connection" to "close")
            }
        }.apply {
            retryPolicy = com.android.volley.DefaultRetryPolicy(
                15000,
                com.android.volley.DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            )
        }
        Volley.newRequestQueue(this).add(request)
    }

    private fun errorMessage(err: VolleyError): String {
        val serverMsg = err.networkResponse?.data
            ?.let { runCatching { JSONObject(String(it)).optString("message").takeIf { m -> m.isNotEmpty() } }.getOrNull() }
        if (!serverMsg.isNullOrEmpty()) return serverMsg

        return when (err) {
            is com.android.volley.TimeoutError -> "Connection timed out. Please ensure the backend server is running at $BASE."
            is com.android.volley.NoConnectionError -> "No internet connection or server unreachable."
            is com.android.volley.NetworkError -> "Network error. Please check your connection."
            is com.android.volley.AuthFailureError -> "Authentication failure."
            is com.android.volley.ServerError -> "Server error. Please try again later."
            is com.android.volley.ParseError -> "Parsing error."
            else -> err.message ?: "Couldn't reach the server"
        }
    }
}
