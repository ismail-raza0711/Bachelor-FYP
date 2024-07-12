package com.example.dermaadvisor.API.repositories

import android.app.Activity
import android.content.Intent
import android.os.Handler
import android.util.Log
import android.view.View
import com.airbnb.lottie.LottieAnimationView
import com.example.dermaadvisor.API.RetrofitClient
import com.example.dermaadvisor.activity_doctor.DoctorMainActivity
import com.example.dermaadvisor.repositories.Repository
import com.example.dermaadvisor.showToast
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File


object CaseRepository {

    fun Activity.setPatientCase(
        userID: Int,
        imageFile: File,
        animation: LottieAnimationView,
        callback: (Map<String, Any>) -> Unit
    ) {
        animation.visibility = View.VISIBLE
        val requestFile = RequestBody.create("image/*".toMediaTypeOrNull(), imageFile)
        val body = MultipartBody.Part.createFormData("img", imageFile.name, requestFile)

        val call = RetrofitClient.apiService.setCase(userID, body)

        call.enqueue(object : Callback<Map<String, Any>> {
            override fun onResponse(
                call: Call<Map<String, Any>>,
                response: Response<Map<String, Any>>
            ) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        val responseBody = response.body()
                        if (responseBody != null) {
                            callback(responseBody)
                        } else {
                            callback(mapOf())
                        }
                    }
                } else {
                    callback(mapOf())
                    showToast("Please scan a clear image of your disease")
                }

            }

            override fun onFailure(call: Call<Map<String, Any>>, t: Throwable) {
                callback(mapOf())
                showToast("Request Failed: ${t.message}")
            }
        })
    }

    fun Activity.getPatientCases(userID: Int, callback: (Map<Int, Any>) -> Unit) {
        val call = RetrofitClient.apiService.getPatientCases(userID)
        call.enqueue(object : Callback<Map<Int, Any>> {
            override fun onResponse(
                call: Call<Map<Int, Any>>,
                response: Response<Map<Int, Any>>
            ) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        callback(response.body()!!)
                    } else {
                        callback(mapOf())
                    }
                } else {
                    Log.e("case", "Not Sucessfull")
                }
            }

            override fun onFailure(call: Call<Map<Int, Any>>, t: Throwable) {
                callback(mapOf())
                showToast("Failed to fetch cases: ${t.message}")
            }
        })

    }

    fun Activity.getUnratedCases(callback: (Map<Int, Any>) -> Unit) {
        val call = RetrofitClient.apiService.getUnRatedCases()
        call.enqueue(object : Callback<Map<Int, Any>> {
            override fun onResponse(call: Call<Map<Int, Any>>, response: Response<Map<Int, Any>>) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        callback(response.body()!!)
                    }
                } else {
                    callback(mapOf())
                }
            }

            override fun onFailure(call: Call<Map<Int, Any>>, t: Throwable) {
                showToast("Request Failed")
            }

        })
    }

    fun Activity.rateCase(
        caseID: Int,
        rating: Int,
        possibleDisease: String = "",
        observation: String = ""
    ) {
        val call = RetrofitClient.apiService.rateCase(caseID, rating, possibleDisease, observation)
        call.enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        showToast("Rated Successfully")
                        Handler().postDelayed({
                            val intent = Intent(this@rateCase, DoctorMainActivity::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            intent.putExtra("afterRate", true)
                            startActivity(intent)
                        }, 1000)
                    }
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                showToast("Request Failed")
            }

        })

    }

    //DOC SIDE
    fun Activity.getDocsCases(uid: Int, callback: (Map<Int, Any>) -> Unit) {
        val call = RetrofitClient.apiService.getDocsCases(uid)
        call.enqueue(object : Callback<Map<Int, Any>> {
            override fun onResponse(call: Call<Map<Int, Any>>, response: Response<Map<Int, Any>>) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        callback(response.body()!!)
                    }
                } else {
                    callback(mapOf())
                    if (response.code() == 500) {
                        showToast("Some Error Occurred ${response.message()}")
                    }
                }
            }

            override fun onFailure(call: Call<Map<Int, Any>>, t: Throwable) {
                showToast("Request Failed")
            }

        })
    }


    ///PATIENT SIDE
    fun Activity.assignCaseTODOC(cid: Int) {
        val call = RetrofitClient.apiService.assignCasetoDoc(cid)
        call.enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        Repository.FINISH = true
                        showToast("Please wait while the doctor view your case", "l")
                        finish()
                    }
                } else {
                    if (response.code() == 404) {
                        showToast("No Doctors available at this time please try latter", "l")
                    } else if (response.code() == 500) {
                        showToast("Some Error Occurred ${response.message()}")
                    }
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                showToast("Request Failed")
            }

        })
    }

    //DOC SIDE
    fun Activity.prescribeCase(
        cid: Int,
        nextAppointment: String,
        observation: String,
        drugs: ArrayList<String>
    ) {

        val drugsString = drugs.joinToString(":")

        val call =
            RetrofitClient.apiService.prescribeCase(cid, nextAppointment, observation, drugsString)
        call.enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        showToast("Prescribed")
                        val intent = Intent(this@prescribeCase, DoctorMainActivity::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        intent.putExtra("afterPrescribe", true)
                        startActivity(intent)
                    }
                } else {
                    showToast("Some Error Occurred ${response.message()}")
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                showToast("Request Failed")
            }
        })
    }
}