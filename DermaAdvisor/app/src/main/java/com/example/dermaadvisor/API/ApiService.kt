package com.example.dermaadvisor.API

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    //GENERAL ------------------------------------------------------------
    @FormUrlEncoded
    @POST("/app/signup")
    fun signup_patient(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("gender") gender: String,
        @Field("city") city: String
    ): Call<Map<String, String>>

    @FormUrlEncoded
    @PUT("/app/login")
    fun app_login(
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<Map<String, String>>

    //PATIENT ------------------------------------------------------------

    @Multipart
    @POST("/app/patient/setCase")
    fun setCase(
        @Part("user_id") userId: Int,
        @Part image: MultipartBody.Part
    ): Call<Map<String, Any>>

    @GET("/app/patient/getPatientCases/{user_id}")
    fun getPatientCases(@Path("user_id") userId: Int): Call<Map<Int, Any>>

    @PUT("/app/logout/{user_id}")
    fun logoutUser(@Path("user_id") userId: Int): Call<Void>

    @GET("/app/patient/getPatient/{user_id}")
    fun getPatient(@Path("user_id") userId: Int): Call<Map<String, Any>>

    @Multipart
    @PUT("/app/patient/updatePatientProfile")
    fun updatePatientProfile(
        @Part("user_id") userId: Int,
        @Part("name") name: RequestBody,
        @Part("contact") contact: RequestBody,
        @Part("dob") dob: RequestBody,
        @Part("city") city: RequestBody,
        @Part("address") address: RequestBody,
        @Part image: MultipartBody.Part
    ): Call<Void>

    //ADMIN ------------------------------------------------------------

    @GET("/admin/getAllDoctor")
    fun getAllDoctor(): Call<Map<Int, Any>>

    @Multipart
    @POST("/admin/addDoctor")
    fun addDoctor(
        @Part("name") name: RequestBody,
        @Part("email") email: RequestBody,
        @Part("password") password: RequestBody,
        @Part("gender") gender: RequestBody,
        @Part("contact") contact: RequestBody,
        @Part("dob") dob: RequestBody,
        @Part("city") city: RequestBody,
        @Part("address") address: RequestBody,
        @Part("specialization") specialization: RequestBody,
        @Part("experience") experience: RequestBody,
        @Part image: MultipartBody.Part
    ): Call<Void>

    @Multipart
    @PUT("/admin/updateDoctor")
    fun updateDoctor(
        @Part("user_id") userId: Int,
        @Part("name") name: RequestBody,
        @Part("email") email: RequestBody,
        @Part("password") password: RequestBody,
        @Part("gender") gender: RequestBody,
        @Part("contact") contact: RequestBody,
        @Part("dob") dob: RequestBody,
        @Part("city") city: RequestBody,
        @Part("address") address: RequestBody,
        @Part("specialization") specialization: RequestBody,
        @Part("experience") experience: RequestBody,
        @Part image: MultipartBody.Part
    ): Call<Void>


    //Doctor ------------------------------------------------------------

    @GET("/app/doctor/getunratedcases")
    fun getUnRatedCases(): Call<Map<Int, Any>>

    @FormUrlEncoded
    @PUT("/app/doctor/ratecase")
    fun rateCase(
        @Field("caseID") caseID: Int,
        @Field("rating") rating: Int,
        @Field("disease") disease: String,
        @Field("observation") observation: String
    ): Call<Void>


    @GET("/app/doctor/getOnlineStatus")
    fun getOnlineStatus(
        @Query("uid") userID: Int
    ): Call<Int>

    @FormUrlEncoded
    @PUT("/app/doctor/changeOnlineStatus")
    fun changeOnlineStatus(
        @Field("uid") userID: Int,
        @Field("status") status: Int
    ): Call<Void>

    @GET("/app/doctor/getonlinedocs")
    fun getOnlineDocs(): Call<Map<Int, Any>>

    /////
    @FormUrlEncoded
    @PUT("/app/doctor/requestdoc")
    fun requestDocs(
        @Field("did") docID: Int,
        @Field("caseID") caseID: Int
    ): Call<Boolean>


    @GET("/app/doctor/getprescriptioncases")
    fun getDocsCases(@Query("uid") uid: Int): Call<Map<Int, Any>>

    @FormUrlEncoded
    @PUT("/app/doctor/assigncase")
    fun assignCasetoDoc(
        @Field("cid") cid: Int
    ): Call<Void>


    @FormUrlEncoded
    @POST("/app/doctor/prescribe")
    fun prescribeCase(
        @Field("cid") cid: Int,
        @Field("nextAppointment") nextAppointment:String,
        @Field("observation") observation: String,
        @Field("drugs") drugs: String
    ): Call<Void>

    @GET("/app/doctor/getprescription")
    fun getPrescription(@Query("cid") cid: Int): Call<Map<String, Any>>


}