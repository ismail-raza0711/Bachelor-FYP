package com.example.dermaadvisor.API.repositories

import android.app.Activity
import com.example.dermaadvisor.API.RetrofitClient
import com.example.dermaadvisor.showToast
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object CaseRXRepository {

    fun Activity.getPrescription(cid: Int, callback: (Map<String, Any>) -> Unit) {
        val call = RetrofitClient.apiService.getPrescription(cid)
        call.enqueue(object : Callback<Map<String, Any>> {
            override fun onResponse(
                call: Call<Map<String, Any>>,
                response: Response<Map<String, Any>>
            ) {
                if (response.isSuccessful) {
                    if (response.code() == 200) {
                        callback(response.body()!!)
                    }else{
                        callback(mapOf())
                    }
                } else {
                   callback(mapOf())
                    showToast("Some Error Occurred ${response.message()}")
                }
            }

            override fun onFailure(call: Call<Map<String, Any>>, t: Throwable) {
                showToast("Request Failed")
            }

        })

    }
}