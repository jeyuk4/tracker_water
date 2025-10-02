package com.example.tracker_water.api

data class ProfileResponse(
    val success: Boolean,
    val message: String,
    val weight: Int?,
    val height: Int?,
    val unit_weight: String?,
    val unit_height: String?,
    val username: String?,
    val userId: Int?,            // id database
    val user_unique_id: String?  // id unik user
)


