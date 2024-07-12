package com.example.dermaadvisor.API.repositories

import android.app.Activity
import android.content.Intent
import com.example.dermaadvisor.API.RetrofitClient
import com.example.dermaadvisor.activity.LoginActivity
import com.example.dermaadvisor.loadActivityAfterLogin
import com.example.dermaadvisor.loadLoginActivity
import com.example.dermaadvisor.showToast
import com.example.dermaadvisor.utils.USER_ID
import com.example.dermaadvisor.utils.USER_ROLE
import com.example.dermaadvisor.utils.setAppSettings
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

object UserRepository {
    //val gson = Gson()
    //callback.invoke(gson.toJson(responseBody))

    // SIGNUP USER
    fun Activity.signupPatient(
        name: String,
        email: String,
        password: String,
        gender: String,
        city: String
    ) {
        val call = RetrofitClient.apiService.signup_patient(name, email, password, gender, city)
        call.enqueue(object : Callback<Map<String, String>> {
            override fun onResponse(
                call: Call<Map<String, String>>,
                response: Response<Map<String, String>>
            ) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        showToast("SignUp Successful")
                        finish()
                        loadLoginActivity()
                    }
                } else {
                    if (response.code() == 400)
                        showToast("Email Already Exists")
                }
            }

            override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                showToast("Request failed")
            }
        })
    }

    fun Activity.loginUser(email: String, password: String) {
        val call = RetrofitClient.apiService.app_login(email, password)
        call.enqueue(object : Callback<Map<String, String>> {
            override fun onResponse(
                call: Call<Map<String, String>>,
                response: Response<Map<String, String>>
            ) {
                if (response.isSuccessful) {
                    val responseBody = response.body()
                    if (responseBody != null) {
                        if (responseBody["isValid"] == "1") {
                            val userID = responseBody["user_id"]?.toInt()
                            val userRole = responseBody["user_role"]
                            setAppSettings(USER_ID, userID!!)
                            setAppSettings(USER_ROLE, userRole!!)
                            finish()
                            loadActivityAfterLogin()
                        }
                    }
                } else {
                    showToast("Please enter correct credentials")
                }
            }

            override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                showToast("Request failed")
            }
        })

    }

    fun Activity.logoutUser(userID: Int) {
        val call = RetrofitClient.apiService.logoutUser(userID)
        call.enqueue(object : Callback<Void> {
            override fun onResponse(
                call: Call<Void>,
                response: Response<Void>
            ) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        setAppSettings(USER_ID, -1)
                        setAppSettings(USER_ROLE, "")
                        val intent = Intent(this@logoutUser, LoginActivity::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        //loadLoginActivity()
                    }
                } else {
                    showToast("Some Error Occurred")
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                showToast("Request failed")
            }

        })
    }

    fun Activity.getPatientDetails(userID: Int, callback: (Map<String, Any>) -> Unit) {
        val call = RetrofitClient.apiService.getPatient(userID)
        call.enqueue(object : Callback<Map<String, Any>> {
            override fun onResponse(
                call: Call<Map<String, Any>>,
                response: Response<Map<String, Any>>
            ) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        val responseBody = response.body()
                        responseBody?.let {
                            callback.invoke(it)
                        }
                    }
                } else {
                    showToast("Some Error Occurred")
                }
            }

            override fun onFailure(call: Call<Map<String, Any>>, t: Throwable) {
                showToast("Network Error Occurred")
            }

        })
    }

    fun Activity.updatePatientDetails(
        userID: Int,
        name: String,
        contact: String,
        dob: String,
        city: String,
        address: String,
        imageFile: File?
    ) {

        val nameRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), name)
        val contactRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), contact)
        val dobRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), dob)
        val cityRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), city)
        val addressRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), address)


        val call = if (imageFile != null) {
            val requestFile = RequestBody.create("image/*".toMediaTypeOrNull(), imageFile)
            val imagePart = MultipartBody.Part.createFormData("img", imageFile.name, requestFile)
            RetrofitClient.apiService.updatePatientProfile(
                userID,
                nameRequestBody,
                contactRequestBody,
                dobRequestBody,
                cityRequestBody,
                addressRequestBody,
                imagePart
            )
        } else {

            val emptyImageRequestBody =
                RequestBody.create("image/*".toMediaTypeOrNull(), ByteArray(0))

            val imagePart = MultipartBody.Part.createFormData("img", "", emptyImageRequestBody)

            RetrofitClient.apiService.updatePatientProfile(
                userID,
                nameRequestBody,
                contactRequestBody,
                dobRequestBody,
                cityRequestBody,
                addressRequestBody,
                imagePart
            )
        }

        call.enqueue(object : Callback<Void> {
            override fun onResponse(
                call: Call<Void>,
                response: Response<Void>
            ) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        showToast("Updated Successfully")
                        finish()
                    }
                } else {
                    showToast("Failed to update")
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                showToast("Request Failed")
            }
        })
    }
}