package com.example.dermaadvisor

import android.R
import android.annotation.SuppressLint
import android.app.Activity
import android.app.DatePickerDialog
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.widget.AppCompatSpinner
import androidx.fragment.app.Fragment
import com.example.dermaadvisor.Constants.Companion.REQUEST_IMAGE_CAPTURE
import com.example.dermaadvisor.Constants.Companion.REQUEST_IMAGE_PICK
import com.example.dermaadvisor.activity.DiseaseCureActivity
import com.example.dermaadvisor.activity.DiseaseDetailActivity
import com.example.dermaadvisor.activity.LoginActivity
import com.example.dermaadvisor.activity.PrescriptionActivity
import com.example.dermaadvisor.activity.SignUpActivity
import com.example.dermaadvisor.activity_admin.AdminHomeActivity
import com.example.dermaadvisor.activity_admin.DoctorDetailActivity
import com.example.dermaadvisor.activity_doctor.DoctorMainActivity
import com.example.dermaadvisor.activity_doctor.RateResponseActivity
import com.example.dermaadvisor.activity_doctor.WritePrescriptionActivity
import com.example.dermaadvisor.activity_patient.PatientMainActivity
import com.example.dermaadvisor.activity_patient.PatientProfileActivity
import com.example.dermaadvisor.utils.USER_ID
import com.example.dermaadvisor.utils.USER_ROLE
import com.example.dermaadvisor.utils.getAppSettings
import com.karumi.dexter.Dexter
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionDeniedResponse
import com.karumi.dexter.listener.PermissionGrantedResponse
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.single.PermissionListener
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.Calendar


//////------------- APP PERMISSIONS FUNCTION START----------/////////////
fun Activity.getPermission(camera: String = "", externalStorage: String = "") {
    if (camera != "") {
        Dexter.withContext(this@getPermission)
            .withPermission(android.Manifest.permission.CAMERA)
            .withListener(object : PermissionListener {
                override fun onPermissionGranted(p0: PermissionGrantedResponse?) {
                    //openCameraIntent(){file,path->}
                }

                override fun onPermissionDenied(p0: PermissionDeniedResponse?) {
                    if (p0?.isPermanentlyDenied == true) {
                        showToast("Camera Permission Required", "long")
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        val uri = Uri.fromParts("package", packageName, null)
                        intent.data = uri
                        startActivity(intent)
                    }
                }

                override fun onPermissionRationaleShouldBeShown(
                    p0: PermissionRequest?,
                    p1: PermissionToken?
                ) {
                    p1?.continuePermissionRequest()
                }

            }).check()
    }
    if (externalStorage != "") {
        Dexter.withContext(this@getPermission)
            .withPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            .withListener(object : PermissionListener {
                override fun onPermissionGranted(p0: PermissionGrantedResponse?) {
                    //openCameraIntent()
                }

                override fun onPermissionDenied(p0: PermissionDeniedResponse?) {
                    if (p0?.isPermanentlyDenied == true) {
                        showToast("Permission Required", "long")
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        val uri = Uri.fromParts("package", packageName, null)
                        intent.data = uri
                        startActivity(intent)
                    }
                }

                override fun onPermissionRationaleShouldBeShown(
                    p0: PermissionRequest?,
                    p1: PermissionToken?
                ) {
                    p1?.continuePermissionRequest()
                }

            }).check()

        Dexter.withContext(this@getPermission)
            .withPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            .withListener(object : PermissionListener {
                override fun onPermissionGranted(p0: PermissionGrantedResponse?) {
                    //openCameraIntent()
                }

                override fun onPermissionDenied(p0: PermissionDeniedResponse?) {
                    if (p0?.isPermanentlyDenied == true) {
                        showToast("Permission Required", "long")
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        val uri = Uri.fromParts("package", packageName, null)
                        intent.data = uri
                        startActivity(intent)
                    }
                }

                override fun onPermissionRationaleShouldBeShown(
                    p0: PermissionRequest?,
                    p1: PermissionToken?
                ) {
                    p1?.continuePermissionRequest()
                }

            }).check()
    }


}

///Populate gender SPinner
fun Context.populateGenderSpinner(spinner: AppCompatSpinner) {
    val gender = listOf("Male", "Female")
    val adapter = ArrayAdapter<String>(this, R.layout.simple_spinner_item, gender)
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    spinner.adapter = adapter
}

fun Context.populateExpSpinner(spinner: AppCompatSpinner) {
    val exp = mutableListOf<String>()
    exp.add("Experience")
    for (i in 1..40) {
        exp.add("${i} Years")
    }
    val adapter = ArrayAdapter<String>(this, R.layout.simple_spinner_item, exp)
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    spinner.adapter = adapter
}

fun Context.populateSpinner(spinner: AppCompatSpinner, items: List<String>) {
    val adapter = ArrayAdapter<String>(this, R.layout.simple_spinner_item, items)
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    spinner.adapter = adapter
}

fun Context.populateSpecializationSpinner(spinner: AppCompatSpinner) {
    val gender = listOf(
        "Specialization",
        "Medical Dermatology",
        "Cosmetic Dermatology",
        "Surgical Dermatology",
        "Pediatric Dermatology",
        "Dermatopathology",
        "Mohs Surgery",
        "Immunodermatology",
        "Dermato-Oncology"
    )
    val adapter = ArrayAdapter<String>(this, R.layout.simple_spinner_item, gender)
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    spinner.adapter = adapter
}

//BITMAP TO FILE
fun Activity.convertBitmapToFile(bitmap: Bitmap): File {
    val file = File.createTempFile("image", ".jpg", applicationContext.cacheDir)
    val outputStream = FileOutputStream(file)
    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
    outputStream.flush()
    outputStream.close()
    return file
}


////------ OPEN CAMERA INTENT ---/////
fun Activity.openCameraIntent() {
    val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
    startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
}

@SuppressLint("IntentReset")
fun Activity.openGalleryIntent() {
    val pickPhotoIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
    pickPhotoIntent.type = "image/*"
    startActivityForResult(pickPhotoIntent, REQUEST_IMAGE_PICK)
}


/////----- CLOSE KEYBOARD ---////
fun View.closeKeyBoard(context: Context) {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(windowToken, 0)
}

////// ----------  SHOW TOAST FUNCTION START -------//////////
fun Context.showToast(value: String, length: String = "") {
    if (length.isBlank() || length == "short")
        Toast.makeText(this, value, Toast.LENGTH_SHORT).show()
    else
        Toast.makeText(this, value, Toast.LENGTH_LONG).show()
}

fun Context.loadSignUpActivity() {
    val intent = Intent(this, SignUpActivity::class.java)
    startActivity(intent)
}

fun Context.loadLoginActivity() {
    val intent = Intent(this, LoginActivity::class.java)
    startActivity(intent)
}

fun Context.loadPatientMainActivity(clearStack: Boolean = false) {
    val intent = Intent(this, PatientMainActivity::class.java)
    if (clearStack)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

fun Context.loadAdminMainActivity() {
    val intent = Intent(this, AdminHomeActivity::class.java)
    startActivity(intent)
}

fun Context.loadDocMainActivity() {
    val intent = Intent(this, DoctorMainActivity::class.java)
    startActivity(intent)
}

fun Context.loadPatientDiseaseDetail(
    caseData: Map<String, Any>,
    rating: Boolean = false,
    prescribing: Boolean = false
) {
    val intent = Intent(this, DiseaseDetailActivity::class.java)
    intent.putExtra("caseData", caseData as Serializable)
    intent.putExtra("rating", rating)
    intent.putExtra("prescribing", prescribing)
    startActivity(intent)
}


fun Context.loadPatientDiseaseCureActivity(
    caseData: Map<String, Any>, rating: Boolean = false,
    prescribing: Boolean = false
) {
    val intent = Intent(this, DiseaseCureActivity::class.java)
    intent.putExtra("caseData", caseData as Serializable)
    intent.putExtra("rating", rating)
    intent.putExtra("prescribing", prescribing)
    startActivity(intent)
}

fun Context.loadPatientProfileActivity() {
    val intent = Intent(this, PatientProfileActivity::class.java)
    startActivity(intent)
}

fun Context.loadDoctorDetailActivity() {
    val intent = Intent(this, DoctorDetailActivity::class.java)
    startActivity(intent)
}

fun Context.loadDoctorDetailActivity(docData: Map<String, Any>) {
    val intent = Intent(this, DoctorDetailActivity::class.java)
    intent.putExtra("docData", docData as Serializable)
    startActivity(intent)
}

fun Context.loadRateCaseActivity(rating: Int, caseId: Int) {
    val intent = Intent(this, RateResponseActivity::class.java)
    intent.putExtra("rating", rating)
    intent.putExtra("caseID", caseId)
    startActivity(intent)
}

fun Context.loadWritePrescriptionActivity(caseID: Int) {
    val intent = Intent(this, WritePrescriptionActivity::class.java)
    intent.putExtra("caseID", caseID)
    startActivity(intent)
}

fun Context.loadPrescriptionActivity(caseID: Int) {
    val intent = Intent(this, PrescriptionActivity::class.java)
    intent.putExtra("caseID", caseID)
    startActivity(intent)
}

fun Activity.loadActivityAfterLogin() {
    if (getAppSettings(USER_ID, -1) != -1) {
        if (getAppSettings(USER_ROLE, "") == "p") {
            loadPatientMainActivity()
        } else if (getAppSettings(USER_ROLE, "") == "d") {
            loadDocMainActivity()
        } else if (getAppSettings(USER_ROLE, "") == "a") {
            loadAdminMainActivity()
        }
    } else {
        loadSignUpActivity()
    }
}

fun Fragment.isAlive(callback: (Activity) -> Unit) {
    if (activity != null && isAdded && !isDetached) {
        activity?.let { it.isActivityAlive { activity -> callback(activity) } }
    }
}

fun Activity.isActivityAlive(callback: (Activity) -> Unit) {
    try {
        if (isFinishing.not() &&
            isDestroyed.not()
        ) {
            callback(this)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}


///////// Testing /////
fun Activity.dispatchTakePictureIntent(callback: (Uri) -> Unit) {
    Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
        takePictureIntent.resolveActivity(packageManager)?.also {
            // Create the File where the photo should go
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.TITLE, "New Picture")
                put(MediaStore.Images.Media.DESCRIPTION, "From the Camera")
            }
            val imgUri =
                contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)!!
            callback(imgUri)
            // Continue with the camera intent
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, imgUri)
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
        }
    }
}

fun Context.getRealPathFromURI(uri: Uri): String {
    var result = ""
    val cursor = contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            val columnIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            result = it.getString(columnIndex)
        }
    }
    return result
}

fun Activity.showDatePickerDialog(callback: (String) -> Unit) {
    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = DatePickerDialog(
        this,
        DatePickerDialog.OnDateSetListener { view, selectedYear, selectedMonth, selectedDay ->
            // Update the EditText with the selected date
            val formattedDate =
                String.format("%d/%02d/%02d", selectedYear, selectedMonth + 1, selectedDay)
            //binding.etDOBField.setText(formattedDate)
            callback(formattedDate)
        },
        year,
        month,
        day
    )

    // Show DatePickerDialog
    datePickerDialog.show()
}

// Function to convert URI to Bitmap
fun Context.uriToBitmap(uri: Uri): Bitmap? {
    return try {
        val inputStream: InputStream? = contentResolver.openInputStream(uri)
        BitmapFactory.decodeStream(inputStream)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@SuppressLint("SimpleDateFormat")
fun formatDate(date: String): String {
    val inputFormat = SimpleDateFormat("dd MMM yyyy HH:mm:ss")
    val outputFormat = SimpleDateFormat("yyyy/MM/dd")
    val fdate = inputFormat.parse(date)
    return outputFormat.format(fdate)
}

fun returnSpecializationIndex(specialization: String): Int {
    when (specialization) {
        "Hair" -> return 1
        "Nails" -> return 2
        "Skin" -> return 3
    }
    return 0
}



