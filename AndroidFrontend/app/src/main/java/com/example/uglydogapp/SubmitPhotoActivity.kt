package com.example.uglydogapp

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity

class SubmitPhotoActivity : ComponentActivity() {
    private var selectedImageUri: android.net.Uri? = null

    // 1. Register the gallery picker contract
    private val pickImageLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            Toast.makeText(this, "Photo selected successfully!", Toast.LENGTH_SHORT).show()
            // Optional: load into an ImageView preview using Glide, Coil, or setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.submit_photo)

        val choosePhotoButton = findViewById<Button>(R.id.buttonChoosePhoto)
        val uploadButton = findViewById<Button>(R.id.buttonUploadPhoto)

        // 2. Launch picker on button click
        choosePhotoButton.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        uploadButton.setOnClickListener {
            if (selectedImageUri == null) {
                Toast.makeText(this, "Please choose a photo first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // TODO: Send selectedImageUri to your server via Multipart request
            Toast.makeText(this, "Uploading photo...", Toast.LENGTH_SHORT).show()
        }
    }
}
