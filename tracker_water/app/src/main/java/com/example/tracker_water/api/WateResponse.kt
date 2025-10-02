package com.example.tracker_water.api

data class WaterResponse(
    val success: Boolean,
    val message: String,
    val totalWater: Double = 0.0
    )

