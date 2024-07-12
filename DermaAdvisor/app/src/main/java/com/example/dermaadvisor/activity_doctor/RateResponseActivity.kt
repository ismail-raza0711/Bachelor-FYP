package com.example.dermaadvisor.activity_doctor

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.dermaadvisor.API.repositories.CaseRepository.rateCase
import com.example.dermaadvisor.databinding.ActivityRateResponseBinding
import com.example.dermaadvisor.populateSpinner
import com.example.dermaadvisor.showToast

class RateResponseActivity : AppCompatActivity() {
    private val binding by lazy { ActivityRateResponseBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        val rating = intent.getIntExtra("rating",0)
        val caseID = intent.getIntExtra("caseID",0)

        val spItemList = listOf<String>(
            "Select Possible Disease",
            "Acne",
            "Alopecia",
            "Eczema",
            "Leprosy",
            "Melasma",
            "Psoriasis",
            "Ringworm",
            "Rosacea",
            "Seborrheic Keratoses",
            "Skin Cancer",
            "Urticaria Hives",
            "Vascular Tumors",
            "Warts",
            "vitiligo",
        )
        populateSpinner(binding.spDisease,spItemList)
        binding.apply {
            btnActivityBack.setOnClickListener { onBackPressed() }

            btnSave.setOnClickListener {
                val disease=spDisease.selectedItem.toString()
                val observation=etObvField.text.toString()
                if(spDisease.selectedItemPosition==0 || observation.isBlank()){
                    showToast("All fields required")
                }else{
                    rateCase(caseID,rating,disease,observation)
                }
            }
        }
    }
}