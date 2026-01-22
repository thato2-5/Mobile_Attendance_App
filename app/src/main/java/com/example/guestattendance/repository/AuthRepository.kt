package com.example.guestattendance.repository

import com.example.guestattendance.model.*
import com.example.guestattendance.network.ApiService
import com.example.guestattendance.network.RetrofitClient
import retrofit2.Response

class AuthRepository {
    private val apiService: ApiService = RetrofitClient.apiService

    // Existing methods
    suspend fun login(username: String, password: String): Response<LoginResponse> {
        return apiService.login(LoginRequest(username, password))
    }

    suspend fun forgotPassword(email: String): Response<ApiResponse> {
        return apiService.forgotPassword(ForgotPasswordRequest(email))
    }

    suspend fun getDashboard(): Response<DashboardResponse> {
        return apiService.getDashboard()
    }

    // New attendance methods
    suspend fun getGuests(): Response<List<Guest>> {
        return apiService.getGuests()
    }

    suspend fun getAttendance(date: String? = null, guest: String? = null, status: String? = null): Response<List<AttendanceRecord>> {
        return apiService.getAttendance(date, guest, status)
    }

    suspend fun checkIn(guestId: Int, purpose: String): Response<CheckInResponse> {
        return apiService.checkIn(CheckInRequest(guestId, purpose))
    }

    suspend fun checkOut(attendanceId: Int): Response<CheckOutResponse> {
        return apiService.checkOut(attendanceId)
    }

    // Notification methods
    suspend fun getNotifications(): Response<List<Notification>> {
        return apiService.getNotifications()
    }

    suspend fun getNotificationCount(): Response<NotificationCountResponse> {
        return apiService.getNotificationCount()
    }

    suspend fun markNotificationRead(notificationId: Int): Response<MarkReadResponse> {
        return apiService.markNotificationRead(notificationId)
    }

    suspend fun markAllNotificationsRead(): Response<MarkReadResponse> {
        return apiService.markAllNotificationsRead()
    }

    // Add to AuthRepository.kt
    suspend fun bulkCheckIn(guestIds: List<Int>, purpose: String): Response<BulkCheckInResponse> {
        return RetrofitClient.apiService.bulkCheckIn(BulkCheckInRequest(guestIds, purpose))
    }
}