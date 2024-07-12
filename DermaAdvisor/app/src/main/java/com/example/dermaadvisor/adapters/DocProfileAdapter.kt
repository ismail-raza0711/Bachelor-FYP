package com.example.dermaadvisor.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dermaadvisor.adapters.view_holders.CaseViewHolder
import com.example.dermaadvisor.adapters.view_holders.DocProfileViewHolder
import com.example.dermaadvisor.databinding.ResourceRvAdminMainBinding
import com.example.dermaadvisor.databinding.ResourceRvCaseBinding

class DocProfileAdapter(private var docMap: Map<Int, Any>,private var context: Context) :
    RecyclerView.Adapter<DocProfileViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocProfileViewHolder {
        val view =
            ResourceRvAdminMainBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DocProfileViewHolder(view)
    }

    override fun onBindViewHolder(holder: DocProfileViewHolder, position: Int) {
        holder.bind(docMap[holder.adapterPosition] as Map<String,Any>,context)
    }

    override fun getItemCount(): Int {
        return docMap.size
    }
}
