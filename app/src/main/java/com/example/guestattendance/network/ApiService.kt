package com.example.guestattendance.network

import com.example.guestattendance.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Existing authentication methods
    @POST("login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>

    @POST("forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<ApiResponse>

    @GET("api/dashboard")
    suspend fun getDashboard(): Response<DashboardResponse>

    // New attendance methods
    @GET("api/guests")
    suspend fun getGuests(): Response<List<Guest>>

    @GET("api/attendance")
    suspend fun getAttendance(
        @Query("date") date: String? = null,
        @Query("guest") guest: String? = null,
        @Query("status") status: String? = null
    ): Response<List<AttendanceRecord>>

    @POST("api/check-in")
    suspend fun checkIn(@Body request: CheckInRequest): Response<CheckInResponse>

    @POST("api/check-out/{attendance_id}")
    suspend fun checkOut(@Path("attendance_id") attendanceId: Int): Response<CheckOutResponse>

    // Notification methods
    @GET("api/notifications")
    suspend fun getNotifications(): Response<List<Notification>>

    @GET("api/notifications/count")
    suspend fun getNotificationCount(): Response<NotificationCountResponse>

    @POST("api/notifications/mark-read/{notification_id}")
    suspend fun markNotificationRead(@Path("notification_id") notificationId: Int): Response<MarkReadResponse>

    @POST("api/notifications/mark-all-read")
    suspend fun markAllNotificationsRead(): Response<MarkReadResponse>

    // Add to ApiService.kt
    @POST("api/bulk-check-in")
    suspend fun bulkCheckIn(@Body request: BulkCheckInRequest): Response<BulkCheckInResponse>
}