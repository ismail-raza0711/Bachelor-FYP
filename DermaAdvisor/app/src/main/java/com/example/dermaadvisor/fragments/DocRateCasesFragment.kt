package com.example.dermaadvisor.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.dermaadvisor.API.repositories.CaseRepository.getUnratedCases
import com.example.dermaadvisor.adapters.DocRateCaseAdapter
import com.example.dermaadvisor.databinding.FragmentDocRateCasesBinding
import com.example.dermaadvisor.isAlive
import com.example.dermaadvisor.showToast


class DocRateCasesFragment : Fragment() {

    ///---- BINDING ----////
    private var binding: FragmentDocRateCasesBinding? = null
    // --- Prescrived ADAPTER --- ////
    private var rvRateAdapter: DocRateCaseAdapter? = null

    private var caseMap: Map<Int, Any> = mutableMapOf<Int,String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDocRateCasesBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding!!.apply {
            isAlive { activity ->
                activity.getUnratedCases { cases ->
                    if(cases.isNotEmpty()){
                        caseMap = mapOf()
                        caseMap = cases
                        rvRateAdapter = DocRateCaseAdapter(cases)
                        rvRate.adapter = rvRateAdapter
                    }else{
                        tvNothingToShow.text = "Nothing to show yet"
                        tvNothingToShow.visibility = View.VISIBLE

                    }
                }
            }
        }


    }


}