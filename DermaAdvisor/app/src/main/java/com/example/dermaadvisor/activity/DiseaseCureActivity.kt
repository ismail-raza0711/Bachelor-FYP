package com.example.dermaadvisor.activity

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.dermaadvisor.API.repositories.CaseRepository.assignCaseTODOC
import com.example.dermaadvisor.API.repositories.CaseRepository.rateCase
import com.example.dermaadvisor.databinding.ActivityDiseaseCureBinding
import com.example.dermaadvisor.loadPrescriptionActivity
import com.example.dermaadvisor.loadRateCaseActivity
import com.example.dermaadvisor.loadWritePrescriptionActivity
import com.example.dermaadvisor.others.dialog.RateUsDialog

class DiseaseCureActivity : AppCompatActivity() {
    private val binding by lazy { ActivityDiseaseCureBinding.inflate(layoutInflater) }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.btnActivityBack.setOnClickListener {
            onBackPressed()
        }
        val mapData = intent.getSerializableExtra("caseData") as? HashMap<*, *>
        if (mapData != null) {
            binding.tvDiseaseName.text = mapData["disease_name"].toString()
            binding.tvDiseaseCure.text = mapData["disease_cure"].toString()

            val isRating = intent.getBooleanExtra("rating", false)
            val isPrescribing = intent.getBooleanExtra("prescribing", false)
            val isPrescribed = mapData["is_prescribed"].toString().toDouble().toInt()
            val caseID = mapData["id"].toString().toDouble().toInt()
            binding.apply {
                //PATIENT
                if (isPrescribed == 1 && !isPrescribing && !isRating) {
                    binding.tvDisclaimer.visibility = View.GONE
                    btnConsult.text = "See Prescription"
                } else if (isPrescribed == 2 && !isPrescribing && !isRating) {
                    binding.tvDisclaimer.text =
                        "Your case has been sent for review to our trusted Doctor"
                    binding.btnConsult.visibility = View.GONE
                } else if (isPrescribed == 0 && !isPrescribing && !isRating) {
                    btnConsult.text = "Consult a doctor"
                }
                //DOCTOR
                if (isRating) {
                    binding.tvDisclaimer.visibility = View.GONE
                    binding.btnConsult.text = "Rate App's Responce"
                } else if (isPrescribing) {
                    if (isPrescribed == 1) {
                        binding.tvDisclaimer.visibility = View.GONE
                        binding.btnConsult.text = "View Prescription"
                    } else if (isPrescribed == 2) {
                        binding.tvDisclaimer.visibility = View.GONE
                        binding.btnConsult.text = "Write Prescription"
                    }
                }




                btnConsult.setOnClickListener {
                    //DOC SIDE
                    if (isRating) {
                        RateUsDialog.getInstance(
                            "Rate Case",
                        ) { ratingStar, hasRated ->
                            if (hasRated) {
                                if (ratingStar == 5) {
                                    rateCase(caseID, 5)
                                } else {
                                    loadRateCaseActivity(ratingStar, caseID)
                                }
                            }
                        }.show(supportFragmentManager, null)
                    } else if (isPrescribing) {
                        if (isPrescribed == 2) {
                            loadWritePrescriptionActivity(caseID)
                        } else if (isPrescribed == 1) {
                            loadPrescriptionActivity(caseID)
                        }
                    }
                    //PATIENT SIDE
                    if (isPrescribed == 0 && !isPrescribing && !isRating) {
                        val caseID = mapData["id"].toString().toDouble().toInt()
                        assignCaseTODOC(caseID)
                    } else if (isPrescribed == 1 && !isPrescribing && !isRating) {
                        loadPrescriptionActivity(caseID)
                    }

                }


            }


        }

    }
}