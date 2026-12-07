package com.example.uglydogapp

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.squareup.picasso.Picasso
import org.json.JSONObject

class BrowseUglyDogsActivity : ComponentActivity() {

    private lateinit var imageViewLeft: ImageView
    private lateinit var imageViewRight: ImageView
    private lateinit var buttonLeftUglier: Button
    private lateinit var buttonRightUglier: Button

    private var leftDogId: String = ""
    private var rightDogId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.browse_ugly_dogs)

        initViews()
        fetchDogPair()
    }

    private fun initViews() {
        imageViewLeft = findViewById(R.id.imageViewLeftDog)
        imageViewRight = findViewById(R.id.imageViewRightDog)
        buttonLeftUglier = findViewById(R.id.buttonLeftUglier)
        buttonRightUglier = findViewById(R.id.buttonRightUglier)

        buttonLeftUglier.setOnClickListener {
            voteUglier(leftDogId, rightDogId)
        }

        buttonRightUglier.setOnClickListener {
            voteUglier(rightDogId, leftDogId)
        }
    }

    private fun fetchDogPair() {
        val request = JsonArrayRequest(
            Request.Method.GET,
            "$BASE/pets",
            null,
            { response ->
                if (response.length() >= 2) {
                    val dog1 = response.getJSONObject(0)
                    val dog2 = response.getJSONObject(1)

                    leftDogId = dog1.optString("id", dog1.optString("_id", "1"))
                    rightDogId = dog2.optString("id", dog2.optString("_id", "2"))

                    val url1 = dog1.optString("imageUrl", dog1.optString("url", ""))
                    val url2 = dog2.optString("imageUrl", dog2.optString("url", ""))

                    if (url1.isNotEmpty()) {
                        Picasso.get().load(url1).placeholder(android.R.drawable.ic_menu_gallery).into(imageViewLeft)
                    }
                    if (url2.isNotEmpty()) {
                        Picasso.get().load(url2).placeholder(android.R.drawable.ic_menu_gallery).into(imageViewRight)
                    }
                } else {
                    Toast.makeText(this, "Not enough dogs to compare!", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Failed to load dogs: ${error.message ?: "Server error"}", Toast.LENGTH_SHORT).show()
            }
        ).apply {
            retryPolicy = com.android.volley.DefaultRetryPolicy(
                15000,
                com.android.volley.DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            )
        }
        Volley.newRequestQueue(this).add(request)
    }

    private fun voteUglier(winnerId: String, loserId: String) {
        val winner = winnerId.toLongOrNull()
        val loser = loserId.toLongOrNull()
        if (winner == null || loser == null) {
            Toast.makeText(this, "Couldn't record that vote.", Toast.LENGTH_SHORT).show()
            return
        }

        val body = JSONObject().apply {
            put("winnerId", winner)
            put("loserId", loser)
        }
        val request = JsonObjectRequest(
            Request.Method.POST,
            "$BASE/pets/vote",
            body,
            {
                Toast.makeText(this, "Vote recorded! Loading next pair...", Toast.LENGTH_SHORT).show()
                fetchDogPair()
            },
            { error ->
                Toast.makeText(
                    this,
                    "Failed to record vote: ${error.message ?: "Server error"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        ).apply {
            retryPolicy = com.android.volley.DefaultRetryPolicy(
                15000,
                com.android.volley.DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            )
        }
        Volley.newRequestQueue(this).add(request)
    }
}
