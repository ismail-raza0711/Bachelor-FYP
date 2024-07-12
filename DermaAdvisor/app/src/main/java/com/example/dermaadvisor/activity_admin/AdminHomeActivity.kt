package com.example.dermaadvisor.activity_admin

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.dermaadvisor.API.repositories.DoctorRepository.getAllDoctor
import com.example.dermaadvisor.API.repositories.UserRepository.logoutUser
import com.example.dermaadvisor.adapters.DocProfileAdapter
import com.example.dermaadvisor.databinding.ActivityAdminHomeBinding
import com.example.dermaadvisor.loadDoctorDetailActivity
import com.example.dermaadvisor.utils.USER_ID
import com.example.dermaadvisor.utils.getAppSettings

class AdminHomeActivity : AppCompatActivity() {
    private val binding by lazy { ActivityAdminHomeBinding.inflate(layoutInflater) }

    //DOC PROFILE ADAPTER
    private var docMap: Map<Int, Any> = mutableMapOf<Int, String>()
    private var docProfileAdapter: DocProfileAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        refreshRV()
        binding.btnLogOut.setOnClickListener { logoutUser(getAppSettings(USER_ID, -1)) }
        binding.btnAddDermatologist.setOnClickListener { loadDoctorDetailActivity() }


    }

    override fun onResume() {
        super.onResume()
        refreshRV()
    }

    private fun refreshRV() {
        this@AdminHomeActivity.getAllDoctor { docData ->
            if (docData.isNotEmpty()) {
                docMap = mapOf()
                docMap = docData
                docProfileAdapter = DocProfileAdapter(docMap, this@AdminHomeActivity)
                binding.rvDoctors.adapter = docProfileAdapter
            } else {
                binding.tvNoDoctors.visibility = View.VISIBLE
            }
        }
    }
}