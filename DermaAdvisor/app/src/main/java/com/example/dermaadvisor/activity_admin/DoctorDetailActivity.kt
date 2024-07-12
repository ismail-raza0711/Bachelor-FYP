package com.example.dermaadvisor.activity_admin

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.dermaadvisor.API.repositories.DoctorRepository.addDoctor
import com.example.dermaadvisor.API.repositories.DoctorRepository.updateDoctor
import com.example.dermaadvisor.Constants
import com.example.dermaadvisor.closeKeyBoard
import com.example.dermaadvisor.databinding.ActivityDoctorDetailBinding
import com.example.dermaadvisor.openGalleryIntent
import com.example.dermaadvisor.others.dialog.ImageViewDialog
import com.example.dermaadvisor.populateExpSpinner
import com.example.dermaadvisor.populateGenderSpinner
import com.example.dermaadvisor.populateSpecializationSpinner
import com.example.dermaadvisor.returnSpecializationIndex
import com.example.dermaadvisor.showDatePickerDialog
import com.example.dermaadvisor.showToast
import com.example.dermaadvisor.uriToBitmap
import com.squareup.picasso.Picasso
import com.yalantis.ucrop.UCrop
import java.io.File


class DoctorDetailActivity : AppCompatActivity() {
    private val binding by lazy { ActivityDoctorDetailBinding.inflate(layoutInflater) }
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
        this@DoctorDetailActivity.contentResolver.query(uri, projection, null, null, null)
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


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)


        binding.apply {
            populateGenderSpinner(spGender)
            populateExpSpinner(spExp)
            populateSpecializationSpinner(spSpecialization)
            btnActivityBack.setOnClickListener { onBackPressed() }
            btnUploadImg.setOnClickListener { openGalleryIntent() }
            etDOBField.setOnClickListener {
                showDatePickerDialog {
                    etDOBField.setText(it)
                }
            }
            val mapData = intent.getSerializableExtra("docData") as? HashMap<*, *>
            if (mapData != null) {
                btnSave.text = "Update"
                val userID = mapData["user_id"].toString().toFloat().toInt()
                val name = mapData["name"].toString()
                val email = mapData["email"].toString()
                val password = mapData["password"].toString()
                val gender = mapData["gender"].toString()
                val contact = mapData["contact"].toString()
                val dob = mapData["dob"].toString()
                val city = mapData["city"].toString()
                val address = mapData["address"].toString()
                val specialization = mapData["specialization"].toString()
                val experience = mapData["experience"].toString()
                val rating = mapData["rating"].toString()
                val imgPath = mapData["user_img"].toString()

                etFNameField.setText(name)
                etEmailField.setText(email)
                etPasswordField.setText(password)
                spGender.setSelection(if (gender == "M") 0 else 1)
                etContactField.setText(contact)
                etDOBField.setText(dob)
                etCityField.setText(city)
                etAddressField.setText(address)
                spSpecialization.setSelection(returnSpecializationIndex(specialization))
                spExp.setSelection(experience.toFloat().toInt())

                val imgUrl = "${Constants.BASE_URL}/images/$imgPath"
                Picasso.get()
                    .load(imgUrl)
                    .into(ivProfile)

                ivProfile.setOnClickListener {
                    if (mapData["user_img"].toString().isNotBlank()) {
                        ImageViewDialog.getInstance(imgUrl){}.show(supportFragmentManager, null)
                    }
                }
                btnSave.setOnClickListener {
                    btnSave.closeKeyBoard(this@DoctorDetailActivity)
                    val uname = etFNameField.text.toString()
                    val uemail = etEmailField.text.toString()
                    val upassword = etPasswordField.text.toString()
                    val ugender = if (spGender.selectedItem == "Male") "M" else "F"
                    val ucontact = etContactField.text.toString()
                    val udob = etDOBField.text.toString()
                    val ucity = etCityField.text.toString()
                    val uaddress = etAddressField.text.toString()
                    val uspecialization = spSpecialization.selectedItem.toString()
                    val uexperience = spExp.selectedItemPosition.toString()
                    if (uname.isBlank() || uemail.isBlank() || upassword.isBlank() || ucity.isBlank() ||
                        ugender.isBlank() || ucontact.isBlank() || udob.isBlank() || uaddress.isBlank() ||
                        spSpecialization.selectedItemPosition == 0 || uexperience == "0"
                    ) {
                        showToast("All Field Data Required")
                    } else {
                        updateDoctor(
                            userID, uname, uemail, upassword, ugender, ucontact,
                            udob, ucity, uaddress,
                            uspecialization, uexperience, imageFile
                        )
                    }
                }
            } else {
                btnSave.setOnClickListener {
                    btnSave.closeKeyBoard(this@DoctorDetailActivity)
                    val name = etFNameField.text.toString()
                    val email = etEmailField.text.toString()
                    val password = etPasswordField.text.toString()
                    val gender = if (spGender.selectedItem == "Male") "M" else "F"
                    val contact = etContactField.text.toString()
                    val dob = etDOBField.text.toString()
                    val city = etCityField.text.toString()
                    val address = etAddressField.text.toString()
                    val specialization = spSpecialization.selectedItem.toString()
                    val experience = spExp.selectedItemPosition.toString()
                    if (name.isBlank() || email.isBlank() || password.isBlank() || city.isBlank() ||
                        gender.isBlank() || contact.isBlank() || dob.isBlank() || address.isBlank() ||
                        spSpecialization.selectedItemPosition == 0 || experience == "0" || imageFile == null
                    ) {
                        showToast("All Field Data Required")
                    } else {


                        imageFile?.let { file ->
                            addDoctor(
                                name, email, password, gender, contact,
                                dob, city, address,
                                specialization, experience, file
                            )
                        }
                    }
                }
            }


        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            when (requestCode) {
                Constants.REQUEST_IMAGE_PICK -> {
                    // Handle image picked from gallery
                    val imageUri = data?.data
                    // Do something with the image URI
                    imageUri?.let { uri ->
                        startCropActivity(uri)

                        /*imageFile = File(getRealPathFromURI(uri))
                        // Load the image from URI into a bitmap

                        val file = File(getRealPathFromURI(uri))
                        imageFile = file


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

    override fun onResume() {
        super.onResume()
    }
}