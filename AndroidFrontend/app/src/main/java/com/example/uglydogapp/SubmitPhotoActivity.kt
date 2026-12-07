package com.example.uglydogapp

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.UUID
import java.util.concurrent.Executors

class SubmitPhotoActivity : ComponentActivity() {
    private var selectedImageUri: android.net.Uri? = null
    private lateinit var uploadButton: Button
    private val uploadExecutor = Executors.newSingleThreadExecutor()

    companion object {
        private const val MAX_UPLOAD_BYTES = 10 * 1024 * 1024
        private val supportedMimeTypes = setOf("image/jpeg", "image/png", "image/webp")
    }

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
        uploadButton = findViewById(R.id.buttonUploadPhoto)

        // 2. Launch picker on button click
        choosePhotoButton.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        uploadButton.setOnClickListener {
            if (selectedImageUri == null) {
                Toast.makeText(this, "Please choose a photo first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Toast.makeText(this, "Uploading photo...", Toast.LENGTH_SHORT).show()
            uploadPhoto(selectedImageUri!!)
        }
    }

    private fun uploadPhoto(uri: android.net.Uri) {
        uploadButton.isEnabled = false
        uploadExecutor.execute {
            try {
                val mimeType = contentResolver.getType(uri)
                    ?: throw IOException("Couldn't determine the selected photo type.")
                if (mimeType !in supportedMimeTypes) {
                    throw IOException("Choose a JPEG, PNG, or WebP photo.")
                }

                val photoBytes = contentResolver.openInputStream(uri)?.use { input ->
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var totalBytes = 0
                    while (true) {
                        val bytesRead = input.read(buffer)
                        if (bytesRead < 0) break
                        totalBytes += bytesRead
                        if (totalBytes > MAX_UPLOAD_BYTES) {
                            throw IOException("The photo must be 10 MB or smaller.")
                        }
                        output.write(buffer, 0, bytesRead)
                    }
                    if (totalBytes == 0) throw IOException("The selected photo is empty.")
                    output.toByteArray()
                } ?: throw IOException("Couldn't read the selected photo.")

                val boundary = "UglyDog-${UUID.randomUUID()}"
                val requestBody = createMultipartBody(boundary, mimeType, photoBytes)
                val request = object : JsonObjectRequest(
                    Request.Method.POST,
                    "$BASE/pets",
                    null,
                    {
                        uploadButton.isEnabled = true
                        selectedImageUri = null
                        Toast.makeText(this, "Photo uploaded!", Toast.LENGTH_SHORT).show()
                    },
                    { error ->
                        uploadButton.isEnabled = true
                        Toast.makeText(
                            this,
                            "Photo upload failed: ${error.message ?: "Server error"}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                ) {
                    override fun getBodyContentType() = "multipart/form-data; boundary=$boundary"
                    override fun getBody() = requestBody
                }
                request.retryPolicy = com.android.volley.DefaultRetryPolicy(
                    15000,
                    com.android.volley.DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
                )
                Volley.newRequestQueue(this).add(request)
            } catch (error: Exception) {
                runOnUiThread {
                    uploadButton.isEnabled = true
                    Toast.makeText(
                        this,
                        error.message ?: "Couldn't upload the selected photo.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun createMultipartBody(
        boundary: String,
        mimeType: String,
        photoBytes: ByteArray
    ): ByteArray {
        val output = ByteArrayOutputStream()
        fun writeText(value: String) {
            output.write(value.toByteArray(Charsets.UTF_8))
        }

        writeText("--$boundary\r\n")
        writeText("Content-Disposition: form-data; name=\"photo\"; filename=\"photo\"\r\n")
        writeText("Content-Type: $mimeType\r\n\r\n")
        output.write(photoBytes)
        writeText("\r\n--$boundary--\r\n")
        return output.toByteArray()
    }

    override fun onDestroy() {
        uploadExecutor.shutdown()
        super.onDestroy()
    }
}
