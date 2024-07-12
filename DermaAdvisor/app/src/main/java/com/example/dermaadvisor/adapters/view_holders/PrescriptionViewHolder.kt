package com.example.dermaadvisor.adapters.view_holders

import android.util.Log
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.dermaadvisor.databinding.ResourceRvPrescriptionBinding

class PrescriptionViewHolder(
    private val binding: ResourceRvPrescriptionBinding,
    private val callback: (Int) -> Unit
) : RecyclerView.ViewHolder(binding.root) {
    fun bind(drug: String, removeBin: Boolean) {
        binding.bindViews(drug, removeBin)
        binding.bindClickListeners()
    }

    private fun ResourceRvPrescriptionBinding.bindViews(drug: String, removeBin: Boolean) {
        if (removeBin) {
            binding.btnDel.visibility = View.GONE
        }
        tvIndex.text = "${(adapterPosition + 1)}."
        val drugs = drug.split(",")
        val medicine = drugs[0]
        val strength = drugs[1]
        val dosage = drugs[2]
        val timePeriod = drugs[3]



        tvMedicine.text = "$medicine (${strength}MG) -- $dosage -- $timePeriod"
    }

    private fun ResourceRvPrescriptionBinding.bindClickListeners() {
        btnDel.setOnClickListener {
            callback(adapterPosition)
        }
    }
}