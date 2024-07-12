package com.example.dermaadvisor.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.example.dermaadvisor.fragments.DocPrescribedFragment
import com.example.dermaadvisor.fragments.DocRateCasesFragment

class DocViewPagerAdapter(fragmenManager:FragmentManager): FragmentPagerAdapter(fragmenManager) {


    override fun getItem(position: Int): Fragment {
        return when (position) {
            0 -> DocPrescribedFragment()
            1 -> DocRateCasesFragment()
            else -> throw IllegalArgumentException("Invalid position: $position")
        }
    }

    override fun getPageTitle(position: Int): CharSequence? {
        // Generate title based on item position
        return when (position) {
            0 -> "Prescribed"
            1 -> "Rate Cases"
            else -> null
        }
    }

    override fun getCount(): Int {
        return 2
    }
}
