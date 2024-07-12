package com.example.dermaadvisor.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.dermaadvisor.Constants.Companion.BASE_URL
import com.example.dermaadvisor.databinding.ActivityDiseaseDetailBinding
import com.example.dermaadvisor.loadPatientDiseaseCureActivity
import com.example.dermaadvisor.others.dialog.ImageViewDialog
import com.example.dermaadvisor.repositories.Repository
import com.squareup.picasso.Picasso


class DiseaseDetailActivity() : AppCompatActivity() {


    private val binding by lazy { ActivityDiseaseDetailBinding.inflate(layoutInflater) }


    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.btnActivityBack.setOnClickListener { onBackPressed() }
        val isRating = intent.getBooleanExtra("rating", false)
        val isPrescribing = intent.getBooleanExtra("prescribing", false)
        val mapData = intent.getSerializableExtra("caseData") as? HashMap<*, *>
        if (mapData != null) {
            binding.apply {

                val imgUrl = "${BASE_URL}/images/${mapData["disease_image_path"]}"
                Picasso.get()
                    .load(imgUrl)
                    .into(binding.ivDisease)


                val diseaseName = mapData["disease_name"].toString()
                val confidence =mapData["confidence"].toString()
                tvDiseaseName.text = "$diseaseName / Confidence Level $confidence"
                tvDiseaseDescription.text = mapData["disease_description"].toString()
                tvDiseaseCauseDetail.text = mapData["disease_causes"].toString()


                ivDisease.setOnClickListener {
                    ImageViewDialog.getInstance(imgUrl) {}.show(supportFragmentManager, null)
                }

                btnSeeCure.setOnClickListener {
                    if (isRating)
                        loadPatientDiseaseCureActivity(mapData as Map<String, Any>, rating = true)
                    else if (isPrescribing)
                        loadPatientDiseaseCureActivity(
                            mapData as Map<String, Any>,
                            prescribing = true
                        )
                    else
                        loadPatientDiseaseCureActivity(mapData as Map<String, Any>)
                }
            }
        }




    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        if (Repository.FINISH) {
            Repository.FINISH = false
            finish()
        }
    }
}