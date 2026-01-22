package com.example.guestattendance.model

import com.google.gson.annotations.SerializedName

data class Guest(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("company") val company: String?
)