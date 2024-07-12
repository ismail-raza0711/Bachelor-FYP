package com.example.dermaadvisor.activity

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.example.dermaadvisor.R
import com.yalantis.ucrop.UCrop
import java.io.File
import java.util.*

class CropperActivity : AppCompatActivity() {

    private lateinit var fileUri: Uri

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cropper)

        // Check if intent extras contain the "Data" string
        val result = intent.getStringExtra("Data")
        if (result != null) {
            // Parse the "Data" string into a Uri object
            fileUri = Uri.parse(result)

            // Generate a destination Uri for the cropped image
            val destFileName = "${UUID.randomUUID()}.jpg"
            val destUri = Uri.fromFile(File(cacheDir, destFileName))

            // Configure UCrop options
            val options = UCrop.Options().apply {
                setCompressionQuality(80) // Example: Set compression quality
                setHideBottomControls(true) // Example: Hide bottom controls
            }

            if (destUri != null) {
                // Start the image cropping activity using UCrop
                UCrop.of(fileUri, destUri)
                    .withOptions(options)
                    .withAspectRatio(1f, 1f) // Example: Set aspect ratio (1:1 square)
                    .withMaxResultSize(2000, 2000) // Example: Set max crop size
                    .start(this)
            }
        } else {
            // Handle case where "Data" string is null
            Toast.makeText(this, "Invalid image data", Toast.LENGTH_SHORT).show()
            finish() // Finish the activity if "Data" is null
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == UCrop.REQUEST_CROP) {
            // Handle the result of image cropping
            val resultUri = UCrop.getOutput(data!!)
            if (resultUri != null) {
                // Pass back the cropped image Uri to the calling activity
                val resultIntent = Intent().apply {
                    putExtra("Result", resultUri.toString())
                }
                setResult(Activity.RESULT_OK, resultIntent)
            } else {
                setResult(Activity.RESULT_CANCELED) // Crop failed
            }
            finish() // Finish the CropperActivity
        } else if (resultCode == UCrop.RESULT_ERROR) {
            // Handle error during image cropping
            val cropError = UCrop.getError(data!!)
            cropError?.printStackTrace() // Log the crop error
            setResult(Activity.RESULT_CANCELED) // Set result as canceled
            finish() // Finish the CropperActivity
        }
    }
}
