package com.example.tracker_water.Main_Page

import com.google.gson.annotations.SerializedName

// Model untuk tiap item history?
data class WaterHistoryResponse(
    val id: String?,              // wajib sesuai API
    val created_at: String?, // harus sesuai nama JSON
    var amount: Float,
    val email: String? = null
)

// Wrapper JSON dari server
data class WaterHistoryListResponse(
    val success: Boolean,
    val data: List<WaterHistoryResponse>
)
