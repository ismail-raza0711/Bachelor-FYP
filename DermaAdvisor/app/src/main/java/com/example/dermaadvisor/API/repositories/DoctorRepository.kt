package com.example.dermaadvisor.API.repositories

import android.app.Activity
import android.content.Context
import com.example.dermaadvisor.API.RetrofitClient
import com.example.dermaadvisor.showToast
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

object DoctorRepository {
    fun Context.getAllDoctor(callback: (Map<Int, Any>) -> Unit) {
        val call = RetrofitClient.apiService.getAllDoctor()

        call.enqueue(object : Callback<Map<Int, Any>> {

            override fun onResponse(call: Call<Map<Int, Any>>, response: Response<Map<Int, Any>>) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        val responseBody = response.body()
                        if (responseBody != null)
                            callback(responseBody)
                    } else {
                        if (response.code() == 404)
                            callback(mapOf())
                    }
                }
            }

            override fun onFailure(call: Call<Map<Int, Any>>, t: Throwable) {
                showToast("Request Failed")
            }

        })
    }

    fun Activity.addDoctor(
        name: String, email: String, password: String, gender: String, contact: String,
        dob: String, city: String, address: String, specialization: String, experience: String,
        imageFile: File
    ) {
        val nameRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), name)
        val emailRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), email)
        val passwordRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), password)
        val genderRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), gender)
        val contactRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), contact)
        val dobRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), dob)
        val cityRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), city)
        val addressRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), address)
        val specializationRequestBody =
            RequestBody.create("text/plain".toMediaTypeOrNull(), specialization)
        val experienceRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), experience)


        val requestFile = RequestBody.create("image/*".toMediaTypeOrNull(), imageFile)
        val imagePart = MultipartBody.Part.createFormData("img", imageFile.name, requestFile)

        val call = RetrofitClient.apiService.addDoctor(
            nameRequestBody,
            emailRequestBody,
            passwordRequestBody,
            genderRequestBody,
            contactRequestBody,
            dobRequestBody,
            cityRequestBody,
            addressRequestBody,
            specializationRequestBody,
            experienceRequestBody,
            imagePart
        )

        call.enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        showToast("Doctor Added Successfully")
                        finish()
                    }
                } else {
                    if (response.code() == 400) {
                        showToast("Email Already Exists")
                    } else if (response.code() == 500) {
                        showToast("Some Error Occurred")
                    }
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                showToast("Request Failed")
            }

        })
    }

    fun Activity.updateDoctor(
        id: Int, name: String, email: String, password: String, gender: String, contact: String,
        dob: String, city: String, address: String, specialization: String, experience: String,
        imageFile: File?
    ) {
        val nameRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), name)
        val emailRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), email)
        val passwordRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), password)
        val genderRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), gender)
        val contactRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), contact)
        val dobRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), dob)
        val cityRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), city)
        val addressRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), address)
        val specializationRequestBody =
            RequestBody.create("text/plain".toMediaTypeOrNull(), specialization)
        val experienceRequestBody = RequestBody.create("text/plain".toMediaTypeOrNull(), experience)


        val call = if (imageFile != null) {
            val requestFile = RequestBody.create("image/*".toMediaTypeOrNull(), imageFile)
            val imagePart = MultipartBody.Part.createFormData("img", imageFile.name, requestFile)
            RetrofitClient.apiService.updateDoctor(
                id,
                nameRequestBody,
                emailRequestBody,
                passwordRequestBody,
                genderRequestBody,
                contactRequestBody,
                dobRequestBody,
                cityRequestBody,
                addressRequestBody,
                specializationRequestBody,
                experienceRequestBody,
                imagePart
            )
        } else {

            /*val emptyImageFile = File.createTempFile("empty_image", ".jpg")
            val requestFile = RequestBody.create("image/*".toMediaTypeOrNull(), emptyImageFile)
            val imagePart = MultipartBody.Part.createFormData("img", emptyImageFile.name, requestFile)*/
             */

            // Create an empty image request body
            val emptyImageRequestBody =
                RequestBody.create("image/*".toMediaTypeOrNull(), ByteArray(0))

            // Create a MultipartBody.Part from the empty image request body
            val imagePart = MultipartBody.Part.createFormData("img", "", emptyImageRequestBody)

            RetrofitClient.apiService.updateDoctor(
                id,
                nameRequestBody,
                emailRequestBody,
                passwordRequestBody,
                genderRequestBody,
                contactRequestBody,
                dobRequestBody,
                cityRequestBody,
                addressRequestBody,
                specializationRequestBody,
                experienceRequestBody,
                imagePart
            )
        }

        call.enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        showToast("Doctor Updated Successfully")
                        finish()
                    }
                } else {
                    if (response.code() == 500) {
                        showToast("Some Error Occurred")
                    }
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                showToast("Request Failed")
            }

        })
    }

    fun Activity.getOnlineStatus(userID: Int, callback: (Int) -> Unit) {
        val call = RetrofitClient.apiService.getOnlineStatus(userID)
        call.enqueue(object : Callback<Int> {
            override fun onResponse(call: Call<Int>, response: Response<Int>) {
                if (response.isSuccessful) {
                    val responseBody = response.body()
                    if (response.code() == 200) {
                        callback(responseBody!!.toInt())
                    }
                } else {
                    if (response.code() == 500) {
                        showToast("Some Error Occurred ${response.message()}")
                    }
                }
            }

            override fun onFailure(call: Call<Int>, t: Throwable) {
                showToast("Request Failed")
            }

        })
    }

    fun Context.changeOnlineStatus(userID: Int, status: Int) {
        val call = RetrofitClient.apiService.changeOnlineStatus(userID, status)
        call.enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        //showToast("Online Status Changed")
                    }
                } else {
                    if (response.code() == 500) {
                        showToast("Some Error Occurred ${response.message()}")
                    }
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                showToast("Request Failed")
            }

        })
    }

    fun Activity.getOnlineDocs(callback: (Map<Int, Any>) -> Unit) {
        val call = RetrofitClient.apiService.getOnlineDocs()
        call.enqueue(object : Callback<Map<Int, Any>> {
            override fun onResponse(call: Call<Map<Int, Any>>, response: Response<Map<Int, Any>>) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        //showToast("Online Status Changed")
                        callback(response.body()!!)
                    }
                } else {
                    if (response.code() == 404) {
                        callback(mapOf())
                    } else if (response.code() == 500) {
                        callback(mapOf())
                        showToast("Some Error Occurred ${response.message()}")
                    }
                }
            }

            override fun onFailure(call: Call<Map<Int, Any>>, t: Throwable) {
                showToast("Request Failed")
            }
        })
    }

    fun Activity.sendRequeststoDoc(did: Int, caseID: Int) {
        val call = RetrofitClient.apiService.requestDocs(did, caseID)

        call.enqueue(object : Callback<Boolean> {
            override fun onResponse(call: Call<Boolean>, response: Response<Boolean>) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        //showToast("Online Status Changed")
                    }
                } else {
                    if (response.code() == 500) {
                        showToast("Some Error Occurred ${response.message()}")
                    }
                }
            }

            override fun onFailure(call: Call<Boolean>, t: Throwable) {
                showToast("Request Failed")
            }

        })
    }




}