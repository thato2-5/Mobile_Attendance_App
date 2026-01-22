package com.example.guestattendance.model

import com.google.gson.annotations.SerializedName

data class AttendanceRecord(
    @SerializedName("id") val id: Int,
    @SerializedName("guest_name") val guestName: String,
    @SerializedName("check_in") val checkIn: String,
    @SerializedName("check_out") val checkOut: String?,
    @SerializedName("duration") val duration: String?,
    @SerializedName("purpose") val purpose: String,
    @SerializedName("status") val status: String,
    @SerializedName("can_check_out") val canCheckOut: Boolean
)

data class CheckInRequest(
    @SerializedName("guest_id") val guestId: Int,
    @SerializedName("purpose") val purpose: String
)

data class CheckInResponse(
    @SerializedName("message") val message: String,
    @SerializedName("attendance_id") val attendanceId: Int
)

data class CheckOutResponse(
    @SerializedName("message") val message: String,
    @SerializedName("check_out_time") val checkOutTime: String
)