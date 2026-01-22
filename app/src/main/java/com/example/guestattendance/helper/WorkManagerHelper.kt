package com.example.guestattendance.helper

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.guestattendance.worker.NotificationWorker
import java.util.concurrent.TimeUnit

object WorkManagerHelper {

    private const val NOTIFICATION_WORK_NAME = "notification_check_work"

    fun scheduleNotificationCheck(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val notificationWorkRequest: PeriodicWorkRequest =
            PeriodicWorkRequestBuilder<NotificationWorker>(
                15, // Repeat every 15 minutes
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            NOTIFICATION_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            notificationWorkRequest
        )
    }

    fun cancelNotificationCheck(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(NOTIFICATION_WORK_NAME)
    }
}