package com.example.dermaadvisor.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dermaadvisor.adapters.view_holders.CaseViewHolder
import com.example.dermaadvisor.databinding.ResourceRvCaseBinding

class CaseAdapter(private var caseMap: Map<Int,Any>) : RecyclerView.Adapter<CaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CaseViewHolder {
        val view = ResourceRvCaseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CaseViewHolder(view)
    }

    override fun onBindViewHolder(holder: CaseViewHolder, position: Int) {
        holder.bind(caseMap[holder.adapterPosition] as Map<String, Any>)
    }

    override fun getItemCount(): Int {
        return caseMap.size
    }
}