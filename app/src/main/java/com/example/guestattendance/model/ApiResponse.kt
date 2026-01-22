package com.example.guestattendance.model

import com.google.gson.annotations.SerializedName

data class ApiResponse(
    @SerializedName("message") val message: String? = null,
    @SerializedName("error") val error: String? = null
)