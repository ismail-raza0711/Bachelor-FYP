package com.example.dermaadvisor.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dermaadvisor.adapters.view_holders.DocPrescribedViewHolder
import com.example.dermaadvisor.databinding.ResourceRvDocBinding

class DocPrescribedAdapter(private var caseMap: Map<Int, Any>) :
    RecyclerView.Adapter<DocPrescribedViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocPrescribedViewHolder {
        val view = ResourceRvDocBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DocPrescribedViewHolder(view)
    }

    override fun onBindViewHolder(holder: DocPrescribedViewHolder, position: Int) {
        holder.bind(caseMap[holder.adapterPosition] as Map<String, Any>)
    }

    override fun getItemCount(): Int {
        return caseMap.size
    }
}
