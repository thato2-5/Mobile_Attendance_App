package com.example.guestattendance.model

import com.google.gson.annotations.SerializedName

data class DashboardResponse(
    @SerializedName("total_guests") val totalGuests: Int,
    @SerializedName("today_attendance") val todayAttendance: Int,
    @SerializedName("active_guests") val activeGuests: Int,
    @SerializedName("weekly_attendance") val weeklyAttendance: Int,
    @SerializedName("recent_activity") val recentActivity: List<RecentActivity>
)

data class RecentActivity(
    @SerializedName("guest_name") val guestName: String,
    @SerializedName("check_in") val checkIn: String,
    @SerializedName("check_out") val checkOut: String?,
    @SerializedName("status") val status: String
)