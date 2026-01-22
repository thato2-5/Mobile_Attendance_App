package com.example.guestattendance.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.guestattendance.model.NotificationCountResponse
import com.example.guestattendance.network.RetrofitClient
import com.example.guestattendance.service.NotificationService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "NotificationWorker"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Checking for new notifications...")

            val response = RetrofitClient.apiService.getNotificationCount()
            if (response.isSuccessful) {
                val count = response.body()?.count ?: 0
                Log.d(TAG, "Unread notifications count: $count")

                if (count > 0) {
                    // Show local notification if there are unread notifications
                    val notificationService = NotificationService(applicationContext)
                    notificationService.showLocalNotification(
                        "New Notifications",
                        "You have $count unread notification(s)",
                        "info"
                    )
                }

                Result.success()
            } else {
                Log.e(TAG, "Failed to fetch notification count: ${response.code()}")
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in notification worker: ${e.message}")
            Result.retry()
        }
    }
}