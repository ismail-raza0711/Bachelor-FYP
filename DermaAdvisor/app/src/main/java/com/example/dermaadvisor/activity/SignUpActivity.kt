package com.example.dermaadvisor.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.dermaadvisor.API.repositories.UserRepository.signupPatient
import com.example.dermaadvisor.closeKeyBoard
import com.example.dermaadvisor.databinding.ActivitySignupBinding
import com.example.dermaadvisor.loadLoginActivity
import com.example.dermaadvisor.populateGenderSpinner
import com.example.dermaadvisor.showToast

class SignUpActivity : AppCompatActivity() {
    private val binding by lazy { ActivitySignupBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.apply {
            populateGenderSpinner(binding.spGender)

            btnSignUp.setOnClickListener {
                btnSignUp.closeKeyBoard(this@SignUpActivity)
                val name = etFNameField.text.toString()
                val email = etEmailField.text.toString()
                val password = etPasswordField.text.toString()
                var gender = ""
                if (spGender.selectedItem.equals("Male"))
                    gender = "M"
                else
                    gender = "F"
                val city = etCityField.text.toString()
                if (name.isBlank() || email.isBlank() || password.isBlank() || city.isBlank()) {
                    showToast("All Field Data Required")
                } else {
                    if ("@" in email)
                        this@SignUpActivity.signupPatient(name, email, password, gender, city)
                    else
                        showToast("Please use correct email")
                }
            }
            tvLoginHere.setOnClickListener {
                finish()
                loadLoginActivity()
            }
        }

    }
}