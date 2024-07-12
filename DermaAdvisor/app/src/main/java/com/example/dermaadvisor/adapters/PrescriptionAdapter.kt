package com.example.dermaadvisor.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dermaadvisor.adapters.view_holders.PrescriptionViewHolder
import com.example.dermaadvisor.databinding.ResourceRvPrescriptionBinding

class PrescriptionAdapter(
    private var medicineList: ArrayList<String>,
    private var removeBin:Boolean=false,
    private val callback: (Int) -> Unit
) :
    RecyclerView.Adapter<PrescriptionViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrescriptionViewHolder {
        val view = ResourceRvPrescriptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PrescriptionViewHolder(view,callback)
    }

    override fun onBindViewHolder(holder: PrescriptionViewHolder, position: Int) {
        holder.bind(medicineList[holder.adapterPosition],removeBin)
    }

    override fun getItemCount(): Int {
        return medicineList.size
    }


}
