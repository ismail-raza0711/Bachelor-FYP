package com.example.dermaadvisor.activity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.dermaadvisor.API.repositories.UserRepository.loginUser
import com.example.dermaadvisor.API.repositories.UserRepository.signupPatient
import com.example.dermaadvisor.R
import com.example.dermaadvisor.databinding.ActivityLoginBinding
import com.example.dermaadvisor.databinding.ActivitySignupBinding
import com.example.dermaadvisor.loadSignUpActivity
import com.example.dermaadvisor.showToast

class LoginActivity : AppCompatActivity() {
    private val binding by lazy { ActivityLoginBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.apply {
            tvLoginHere.setOnClickListener {
                onBackPressed()
            }
            btnLogin.setOnClickListener {
                val name=etEmailField.text.toString()
                val email=etPasswordField.text.toString()
                if (name.isBlank()||email.isBlank()){
                    showToast("Fields Required")
                }else{
                    this@LoginActivity.loginUser(name,email)
                }
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        loadSignUpActivity()
    }
}