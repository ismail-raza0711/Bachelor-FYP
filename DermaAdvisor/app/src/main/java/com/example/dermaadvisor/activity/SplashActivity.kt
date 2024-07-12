package com.example.dermaadvisor.activity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import com.example.dermaadvisor.databinding.ActivitySplashBinding
import com.example.dermaadvisor.loadActivityAfterLogin
import com.example.dermaadvisor.loadPatientMainActivity
import com.example.dermaadvisor.loadSignUpActivity
import com.example.dermaadvisor.utils.USER_ID
import com.example.dermaadvisor.utils.USER_ROLE
import com.example.dermaadvisor.utils.getAppSettings

class SplashActivity : AppCompatActivity() {
    private val binding by lazy { ActivitySplashBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.apply {
            ivLogo.alpha = 0f
            tvAppName.alpha = 0f
            ivLogo.animate().setDuration(1000).alpha(1f)
            tvAppName.animate().setDuration(1000).alpha(1f)
        }
        Handler().postDelayed({
            loadActivityAfterLogin()
            finish()
        },2000)


    }
}