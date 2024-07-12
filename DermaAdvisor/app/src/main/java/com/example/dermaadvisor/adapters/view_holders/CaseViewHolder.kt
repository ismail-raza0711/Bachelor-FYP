package com.example.dermaadvisor.adapters.view_holders

import android.graphics.Color
import androidx.recyclerview.widget.RecyclerView
import com.example.dermaadvisor.Constants.Companion.BASE_URL
import com.example.dermaadvisor.databinding.ResourceRvCaseBinding
import com.example.dermaadvisor.loadPatientDiseaseDetail
import com.squareup.picasso.Picasso

class CaseViewHolder(
    private val binding: ResourceRvCaseBinding
) : RecyclerView.ViewHolder(binding.root) {
    fun bind(map: Map<String, Any>) {
        binding.bindViews(map)
        binding.bindClickListeners(map)
    }

    private fun ResourceRvCaseBinding.bindViews(map: Map<String, Any>) {
        val diseaseName = map["disease_name"].toString()

        val isPrescribed = map["is_prescribed"] as Double

        val nextAppointment=map["next_appointment"]


        if (isPrescribed.toInt() == 0)
            binding.tvDName.text = diseaseName
        else if (isPrescribed.toInt() == 1) {
            binding.tvDName.text = "$diseaseName ( Prescribed )"
            val color = Color.parseColor("#008000")
            binding.tvDName.setTextColor(color)
        } else if (isPrescribed.toInt() == 2)
            binding.tvDName.text = "$diseaseName ( Sent for review )"

        binding.tvDateTime.text = map["date_time"].toString()


        val imgUrl = "${BASE_URL}/images/${map["disease_image_path"]}"
        Picasso.get()
            .load(imgUrl)
            .into(binding.iv)


    }

    private fun ResourceRvCaseBinding.bindClickListeners(map: Map<String, Any>) {
        binding.evCardView.setOnClickListener {
            binding.evCardView.context.loadPatientDiseaseDetail(map)
        }
    }
}