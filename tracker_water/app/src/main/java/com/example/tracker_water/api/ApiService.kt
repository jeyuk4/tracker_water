package com.example.tracker_water.api

import com.example.tracker_water.Main_Page.WaterHistoryListResponse
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    @FormUrlEncoded
    @POST("login.php")
    fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<ResponseModel>

    @FormUrlEncoded
    @POST("register.php")
    fun register(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<ResponseModel>

    @FormUrlEncoded
    @POST("reset_password.php")
    fun resetPassword(
        @Field("email") email: String,
        @Field("new_password") newPassword: String
    ): Call<ResponseModel>

    @FormUrlEncoded
    @POST("update_profile.php")
    fun saveProfile(
        @Field("email") email: String,
        @Field("weight") weight: Int,
        @Field("height") height: Int,
        @Field("unit_weight") unitWeight: String,
        @Field("unit_height") unitHeight: String
    ): Call<ResponseModel>

    @FormUrlEncoded
    @POST("add_water.php")
    fun addWater(
        @Field("email") email: String,
        @Field("amount") amount: Double
    ): Call<WaterResponse>

    @FormUrlEncoded
    @POST("get_profile.php")
    fun getProfile(@Field("email") email: String): Call<ProfileResponse>

    // Ambil total air hari ini
    @GET("getTodayWater.php")
    fun getTodayWater(
        @Query("email") email: String
    ): Call<WaterResponse>

    // Ambil history (day/week/month)
    @GET("getHistory.php")
    fun getHistory(
        @Query("email") email: String,
        @Query("filter") filter: String
    ): Call<WaterHistoryListResponse>

    // ===========================
    // Edit / Hapus History
    // ===========================

    @FormUrlEncoded
    @POST("update_history.php")
    fun updateHistory(
        @Field("id") id: Int,
        @Field("amount") amount: Float
    ): Call<GenericResponse>

    @FormUrlEncoded
    @POST("delete_history.php")
    fun deleteHistory(
        @Field("id") id: Int
    ): Call<GenericResponse>

}
