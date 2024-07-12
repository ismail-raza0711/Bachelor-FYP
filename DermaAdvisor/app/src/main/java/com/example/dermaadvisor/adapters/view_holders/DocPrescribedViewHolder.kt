package com.example.dermaadvisor.adapters.view_holders

import android.graphics.Color
import androidx.recyclerview.widget.RecyclerView
import com.example.dermaadvisor.Constants
import com.example.dermaadvisor.databinding.ResourceRvDocBinding
import com.example.dermaadvisor.loadPatientDiseaseDetail
import com.squareup.picasso.Picasso

class DocPrescribedViewHolder(private val binding: ResourceRvDocBinding) :
    RecyclerView.ViewHolder(binding.root) {
    fun bind(map: Map<String, Any>) {
        binding.bindViews(map)
        binding.bindClickListeners(map)
    }

    private fun ResourceRvDocBinding.bindViews(map: Map<String, Any>) {
        val diseaseName = map["disease_name"].toString()
        val isPrescribed = map["is_prescribed"] as Double

        if (isPrescribed.toInt() == 0)
            binding.tvCName.text = diseaseName
        else if (isPrescribed.toInt() == 1)
            binding.tvCName.text = "$diseaseName ( Prescribed )"
        else if (isPrescribed.toInt() == 2){
            binding.tvCName.text = "$diseaseName ( To Review )"
            val color = Color.parseColor("#FF0000")
            binding.tvCName.setTextColor(color)
        }


        //tvCName.text = map["disease_name"].toString()
        tvDateTime.text = map["date_time"].toString()

        val imgUrl = "${Constants.BASE_URL}/images/${map["disease_image_path"]}"
        Picasso.get()
            .load(imgUrl)
            .into(binding.iv)
        binding.iv
    }

    private fun ResourceRvDocBinding.bindClickListeners(map: Map<String, Any>) {
        binding.evCardView.setOnClickListener {
            binding.evCardView.context.loadPatientDiseaseDetail(map, prescribing = true)
        }
    }
}