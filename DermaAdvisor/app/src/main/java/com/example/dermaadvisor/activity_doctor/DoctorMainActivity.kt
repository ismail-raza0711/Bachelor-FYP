package com.example.dermaadvisor.activity_doctor

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.dermaadvisor.API.repositories.DoctorRepository.changeOnlineStatus
import com.example.dermaadvisor.API.repositories.DoctorRepository.getOnlineStatus
import com.example.dermaadvisor.API.repositories.UserRepository.logoutUser
import com.example.dermaadvisor.adapters.DocProfileAdapter
import com.example.dermaadvisor.adapters.DocViewPagerAdapter
import com.example.dermaadvisor.databinding.ActivityDoctorMainBinding
import com.example.dermaadvisor.utils.IS_ONLINE
import com.example.dermaadvisor.utils.USER_ID
import com.example.dermaadvisor.utils.getAppSettings
import com.example.dermaadvisor.utils.setAppSettings

class DoctorMainActivity : AppCompatActivity() {

    private val binding by lazy { ActivityDoctorMainBinding.inflate(layoutInflater) }

    val docViewPagerAdapter = DocViewPagerAdapter(supportFragmentManager)

    //DOC PROFILE ADAPTER
    private var docMap: Map<Int, Any> = mutableMapOf<Int, String>()
    private var docProfileAdapter: DocProfileAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.viewPager.adapter = docViewPagerAdapter
        binding.tabLayout.setupWithViewPager(binding.viewPager)

        val isStartedAfterRate = intent.getBooleanExtra("afterRate", false)
        val isStartedAfterPrescribe = intent.getBooleanExtra("afterPrescribe", false)
        if (isStartedAfterRate) {
            binding.tabLayout.getTabAt(1)?.select()
        }else if (isStartedAfterPrescribe){
            binding.tabLayout.getTabAt(0)?.select()
        }

        getOnlineStatus(getAppSettings(USER_ID, -1)) {
            binding.btnIsOnline.isChecked = it == 1
            setAppSettings(IS_ONLINE, it == 1)
            //binding.btnIsOnline.isChecked = getAppSettings(IS_ONLINE, false)
        }


        binding.apply {
            btnLogOut.setOnClickListener {
                changeOnlineStatus(getAppSettings(USER_ID,-1),0)
                logoutUser(getAppSettings(USER_ID, -1))
            }
            btnIsOnline.setOnClickListener {
                if (btnIsOnline.isChecked) {
                    setAppSettings(IS_ONLINE, true)
                    changeOnlineStatus(getAppSettings(USER_ID, -1), 1)
                } else {
                    setAppSettings(IS_ONLINE, false)
                    changeOnlineStatus(getAppSettings(USER_ID, -1), 0)

                }
                btnIsOnline.isChecked = getAppSettings(IS_ONLINE, false)
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        changeOnlineStatus(getAppSettings(USER_ID,-1),0)
    }
}