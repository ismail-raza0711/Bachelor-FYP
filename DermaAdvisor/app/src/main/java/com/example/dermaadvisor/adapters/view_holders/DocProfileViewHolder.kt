package com.example.dermaadvisor.adapters.view_holders

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import com.example.dermaadvisor.Constants
import com.example.dermaadvisor.databinding.ResourceRvAdminMainBinding
import com.example.dermaadvisor.loadDoctorDetailActivity
import com.squareup.picasso.Picasso

class DocProfileViewHolder(
    private val binding: ResourceRvAdminMainBinding
) : RecyclerView.ViewHolder(binding.root) {
    fun bind(map: Map<String,Any>,context: Context) {
        binding.bindViews(map,context)
        binding.bindClickListeners(map,context)
    }

    private fun ResourceRvAdminMainBinding.bindViews(map: Map<String, Any>, context: Context) {
        binding.tvDName.text=map["name"].toString()
        binding.tvSpecialization.text=map["specialization"].toString()

        val imgUrl="${Constants.BASE_URL}/images/${map["user_img"]}"
        Picasso.get()
            .load(imgUrl)
            .into(binding.iv)
    }

    private fun ResourceRvAdminMainBinding.bindClickListeners(
        map: Map<String, Any>,
        context: Context
    ) {
        binding.btnEdit.setOnClickListener { context.loadDoctorDetailActivity(map) }
    }
}