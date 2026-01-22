package com.example.guestattendance.model

import com.google.gson.annotations.SerializedName
import java.util.Date

data class Notification(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String,
    @SerializedName("type") val type: String, // info, success, warning, danger
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("action_url") val actionUrl: String?
)

data class NotificationCountResponse(
    @SerializedName("count") val count: Int
)

data class MarkReadResponse(
    @SerializedName("success") val success: Boolean
)