package com.example.dermaadvisor.fragments

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.dermaadvisor.API.repositories.CaseRepository.getDocsCases
import com.example.dermaadvisor.adapters.DocPrescribedAdapter
import com.example.dermaadvisor.databinding.FragmentDocPrescribedBinding
import com.example.dermaadvisor.isAlive
import com.example.dermaadvisor.utils.USER_ID
import com.example.dermaadvisor.utils.getAppSettings


class DocPrescribedFragment : Fragment() {

    ///---- BINDING ----////
    private var binding: FragmentDocPrescribedBinding? = null

    // --- Prescrived ADAPTER --- ////
    private var rvPrescribedAdapter: DocPrescribedAdapter? = null
    private var caseMap: Map<Int, Any> = mutableMapOf<Int, String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDocPrescribedBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding!!.apply {
            isAlive { activity ->
                refreshRV(activity)

                val handler = Handler(Looper.getMainLooper())
                handler.post(object : Runnable {
                    override fun run() {
                        refreshRV(activity)
                        handler.postDelayed(this, 30000) // 30 seconds
                    }
                })
                // Stop the repeating task when the activity is destroyed
                lifecycle.addObserver(object : DefaultLifecycleObserver {
                    override fun onDestroy(owner: LifecycleOwner) {
                        handler.removeCallbacksAndMessages(null)
                        super.onDestroy(owner)
                    }
                })
            }
        }


    }

    fun refreshRV(activity: Activity) {
        activity.getDocsCases(getAppSettings(USER_ID, -1)) { cases ->
            if (cases.isNotEmpty()) {
                caseMap = mapOf()
                caseMap = cases
                rvPrescribedAdapter = DocPrescribedAdapter(caseMap)
                binding!!.rvPrescribed.adapter = rvPrescribedAdapter
                binding!!.tvNothingToShow.visibility = View.GONE
            } else {
                binding!!.tvNothingToShow.visibility = View.VISIBLE
                binding!!.tvNothingToShow.text = "Nothing to show yet"

            }

        }
    }


}