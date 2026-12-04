package com.example.uglydogapp

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity

class SubmitPhotoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.submit_photo)

        val choosePhotoButton = findViewById<Button>(R.id.buttonChoosePhoto)
        val uploadButton = findViewById<Button>(R.id.buttonUploadPhoto)

        choosePhotoButton.setOnClickListener {
            Toast.makeText(this, "Gallery picker opened (Mock)", Toast.LENGTH_SHORT).show()
        }

        uploadButton.setOnClickListener {
            Toast.makeText(this, "Photo uploaded successfully to temporary backend!", Toast.LENGTH_LONG).show()
            finish()
        }
    }
}
