package com.example.dermaadvisor.activity_patient

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.dermaadvisor.API.repositories.CaseRepository.getPatientCases
import com.example.dermaadvisor.API.repositories.CaseRepository.setPatientCase
import com.example.dermaadvisor.Constants.Companion.REQUEST_IMAGE_CAPTURE
import com.example.dermaadvisor.R
import com.example.dermaadvisor.adapters.CaseAdapter
import com.example.dermaadvisor.databinding.ActivityPatientMainBinding
import com.example.dermaadvisor.dispatchTakePictureIntent
import com.example.dermaadvisor.getPermission
import com.example.dermaadvisor.getRealPathFromURI
import com.example.dermaadvisor.loadPatientDiseaseDetail
import com.example.dermaadvisor.loadPatientProfileActivity
import com.example.dermaadvisor.utils.USER_ID
import com.example.dermaadvisor.utils.getAppSettings
import java.io.File

class PatientMainActivity : AppCompatActivity() {
    private val binding by lazy { ActivityPatientMainBinding.inflate(layoutInflater) }

    //CASE ADAPTER
    private var caseMap: Map<Int, Any> = mutableMapOf<Int, String>()
    private var caseAdapter: CaseAdapter? = null
    private var imgUri: Uri? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        refreshRV()
        binding.apply {
            bottomNavigationView.menu.setGroupCheckable(0, true, false)
            bottomNavigationView.menu.findItem(R.id.nicHome)?.isChecked = false
            bottomNavigationView.setOnItemSelectedListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.nicHome -> {
                        recreate()
                        false
                    }

                    R.id.nicCamera -> {
                        if (ContextCompat.checkSelfPermission(
                                this@PatientMainActivity,
                                android.Manifest.permission.CAMERA
                            )
                            != PackageManager.PERMISSION_GRANTED
                        ) {
                            getPermission(
                                android.Manifest.permission.CAMERA,
                                android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                            )
                        } else {
                            //openCameraIntent()
                            dispatchTakePictureIntent {
                                imgUri = it
                            }
                        }
                        false
                    }

                    R.id.nicProfile -> {
                        loadPatientProfileActivity()
                        false
                    }

                    else -> false
                }
            }
        }
    }


    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK) {

            //val imageBitmap: Bitmap = data?.extras?.get("data") as Bitmap

            //val imageFile: File = saveImageToFile(imageBitmap)!!
            imgUri?.let {
                val imageFile = File(getRealPathFromURI(it))
                setPatientCase(
                    getAppSettings(USER_ID, -1),
                    imageFile,
                    binding.animationView
                ) { case ->
                    binding.animationView.visibility = View.GONE
                    if (case.isNotEmpty())
                        loadPatientDiseaseDetail(case, false)
                }
            }


        }


    }


    override fun onResume() {
        super.onResume()
        refreshRV()
    }

    override fun onRestart() {
        super.onRestart()

    }

    //// ---- REFRESH PATIENT MAIN RV ----////
    private fun refreshRV() {
        this@PatientMainActivity.getPatientCases(getAppSettings(USER_ID, -1)) { cases ->
            if (cases.isNotEmpty()) {
                binding.tvScan.visibility = View.GONE
                caseMap = mapOf()
                caseMap = cases
                caseAdapter = CaseAdapter(caseMap)
                binding.rvHistory.adapter = caseAdapter
            } else {
                binding.tvScan.visibility = View.VISIBLE
            }
        }
    }
}

