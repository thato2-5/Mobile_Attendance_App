package com.example.guestattendance.model

import com.google.gson.annotations.SerializedName

data class BulkCheckInRequest(
    @SerializedName("guest_ids") val guestIds: List<Int>,
    @SerializedName("purpose") val purpose: String
)

data class BulkCheckInResponse(
    @SerializedName("message") val message: String,
    @SerializedName("checked_in_count") val checkedInCount: Int
)