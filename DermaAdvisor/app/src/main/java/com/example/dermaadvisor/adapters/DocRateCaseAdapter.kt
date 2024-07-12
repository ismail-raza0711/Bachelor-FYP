package com.example.dermaadvisor.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dermaadvisor.adapters.view_holders.DocRateCaseViewHolder
import com.example.dermaadvisor.databinding.ResourceRvCaseBinding

class DocRateCaseAdapter(private var caseMap: Map<Int, Any>) :
    RecyclerView.Adapter<DocRateCaseViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocRateCaseViewHolder {
        val view = ResourceRvCaseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DocRateCaseViewHolder(view)
    }

    override fun onBindViewHolder(holder: DocRateCaseViewHolder, position: Int) {
        holder.bind(caseMap[holder.adapterPosition] as Map<String, Any>)
    }

    override fun getItemCount(): Int {
        return caseMap.size
    }
}
