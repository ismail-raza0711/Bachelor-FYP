package com.example.dermaadvisor.adapters.view_holders

import androidx.recyclerview.widget.RecyclerView
import com.example.dermaadvisor.Constants
import com.example.dermaadvisor.databinding.ResourceRvCaseBinding
import com.example.dermaadvisor.loadPatientDiseaseDetail
import com.squareup.picasso.Picasso

class DocRateCaseViewHolder(private val binding: ResourceRvCaseBinding) :
    RecyclerView.ViewHolder(binding.root) {
    fun bind(map: Map<String, Any>) {
        binding.bindViews(map)
        binding.bindClickListeners(map)
    }

    private fun ResourceRvCaseBinding.bindViews(map: Map<String, Any>) {

        binding.tvDName.text=map["disease_name"].toString()
        binding.tvDateTime.text=map["date_time"].toString()

        val imgUrl = "${Constants.BASE_URL}/images/${map["disease_image_path"]}"
        Picasso.get()
            .load(imgUrl)
            .into(binding.iv)
        binding.iv

    }

    private fun ResourceRvCaseBinding.bindClickListeners(map: Map<String, Any>) {
        binding.evCardView.setOnClickListener {
            binding.evCardView.context.loadPatientDiseaseDetail(map,true)
        }
    }
}