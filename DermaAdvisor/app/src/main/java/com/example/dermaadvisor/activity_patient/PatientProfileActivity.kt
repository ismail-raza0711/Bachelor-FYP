package com.example.dermaadvisor.activity_patient

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.dermaadvisor.API.repositories.UserRepository.getPatientDetails
import com.example.dermaadvisor.API.repositories.UserRepository.logoutUser
import com.example.dermaadvisor.API.repositories.UserRepository.updatePatientDetails
import com.example.dermaadvisor.Constants
import com.example.dermaadvisor.databinding.ActivityPatientProfileBinding
import com.example.dermaadvisor.openGalleryIntent
import com.example.dermaadvisor.others.dialog.ImageViewDialog
import com.example.dermaadvisor.showDatePickerDialog
import com.example.dermaadvisor.showToast
import com.example.dermaadvisor.uriToBitmap
import com.example.dermaadvisor.utils.USER_ID
import com.example.dermaadvisor.utils.getAppSettings
import com.squareup.picasso.Picasso
import com.yalantis.ucrop.UCrop
import java.io.File

class PatientProfileActivity : AppCompatActivity() {
    private val binding by lazy { ActivityPatientProfileBinding.inflate(layoutInflater) }
    private var imageFile: File? = null

    // Define a launcher for the image cropping activity
    private val cropLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                // Handle the cropped image result
                val croppedUri = result.data?.let {
                    UCrop.getOutput(it)
                }
                croppedUri?.let { uri ->
                    //val file = File(getRealPathFromURI(uri))
                    val file = uri.path?.let { File(it) }

                    if (file?.exists() == true) {
                        imageFile = file
                        val bitmap: Bitmap? = uriToBitmap(uri)
                        if (bitmap != null) {
                            binding.ivProfile.setImageBitmap(bitmap)
                        } else {
                            showToast("bitmap null")
                        }
                    }
                }
            } else if (result.resultCode == UCrop.RESULT_ERROR) {
                val cropError = UCrop.getError(result.data!!)
                showToast(cropError.toString())
            }
        }

    // Function to start the image cropping activity
    private fun startCropActivity(uri: Uri) {
        var displayName: String? = null
        val projection = arrayOf(MediaStore.Images.Media.DISPLAY_NAME)
        this@PatientProfileActivity.contentResolver.query(uri, projection, null, null, null)
            ?.use { cursor ->
                val displayNameIndex =
                    cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                cursor.moveToFirst()
                displayName = cursor.getString(displayNameIndex)
            }
        // Set the destination URI for the cropped image
        val destinationUri = Uri.fromFile(File(cacheDir, displayName!!))
        this.cropLauncher.launch(
            UCrop.of(uri, destinationUri)
                .withAspectRatio(1f, 1f) // Set 1:1 aspect ratio
                .getIntent(this)
        )

    }

    private var imageUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.apply {
            getPatientDetails(getAppSettings(USER_ID, -1)) { patientDetails ->
                patientDetails["name"]?.let { etFNameField.setText(it.toString()) }
                patientDetails["contact"]?.let { etContactField.setText(it.toString()) }
                patientDetails["dob"]?.let { etDOBField.setText(it.toString()) }
                patientDetails["city"]?.let { etCityField.setText(it.toString()) }
                patientDetails["address"]?.let { etAddressField.setText(it.toString()) }
                patientDetails["img_path"]?.let {
                    val imgUrl = "${Constants.BASE_URL}/images/${it}"
                    Picasso.get()
                        .load(imgUrl)
                        .into(binding.ivProfile)
                    imageUrl=imgUrl
                }
            }

            etDOBField.setOnClickListener {
                showDatePickerDialog {
                    etDOBField.setText(it)
                }
            }

            btnActivityBack.setOnClickListener { onBackPressed() }

            ivProfile.setOnClickListener {
                imageUrl?.let {
                    ImageViewDialog.getInstance(it){}.show(supportFragmentManager, null)
                }
            }

            btnUploadImg.setOnClickListener {
                openGalleryIntent()
            }
            btnLogOut.setOnClickListener {
                logoutUser(getAppSettings(USER_ID, -1))
            }
            tvLogout.setOnClickListener {
                logoutUser(getAppSettings(USER_ID, -1))
            }

            btnSave.setOnClickListener {
                updatePatientDetails(
                    getAppSettings(USER_ID, -1),
                    etFNameField.text.toString(),
                    etContactField.text.toString(),
                    etDOBField.text.toString(),
                    etCityField.text.toString(),
                    etAddressField.text.toString(),
                    imageFile
                )
            }
        }
    }


    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                Constants.REQUEST_IMAGE_PICK -> {
                    // Handle image picked from gallery
                    val imageUri = data?.data
                    // Do something with the image URI
                    imageUri?.let { uri ->
                        startCropActivity(uri)
                        //imageFile = File(getRealPathFromURI(uri))
                        // Load the image from URI into a bitmap

                        /*val file = File(getRealPathFromURI(uri))
                        imageFile=file

                        val inputStream = contentResolver.openInputStream(uri)
                        val bitmap = BitmapFactory.decodeStream(inputStream)
                        inputStream?.close()

                        // Set the bitmap to ImageView
                        binding.ivProfile.setImageBitmap(bitmap)*/
                    }
                }
            }
        }
    }
}