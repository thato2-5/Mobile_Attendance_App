package com.example.guestattendance.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.guestattendance.MainActivity
import com.example.guestattendance.R

class NotificationService(private val context: Context) {

    companion object {
        private const val CHANNEL_ID = "guest_attendance_channel"
        private const val CHANNEL_NAME = "Guest Attendance Notifications"
        private const val NOTIFICATION_ID = 1
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for guest attendance activities"
                enableLights(true)
                enableVibration(true)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showLocalNotification(title: String, message: String, type: String = "info") {
        // Create intent for when notification is tapped
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Determine icon and color based on notification type
        val (icon, color) = when (type) {
            "success" -> Pair(R.drawable.ic_success, R.color.success)
            "warning" -> Pair(R.drawable.ic_warning, R.color.warning)
            "danger" -> Pair(R.drawable.ic_error, R.color.error)
            else -> Pair(R.drawable.ic_info, R.color.info)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setColor(context.getColor(color))
            .build()

        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID, notification)
        }
    }

    fun showCheckInNotification(guestName: String) {
        showLocalNotification(
            "Guest Checked In",
            "$guestName has been checked in successfully",
            "success"
        )
    }

    fun showCheckOutNotification(guestName: String) {
        showLocalNotification(
            "Guest Checked Out",
            "$guestName has been checked out",
            "info"
        )
    }

    fun showNewGuestNotification(guestName: String) {
        showLocalNotification(
            "New Guest Added",
            "Guest $guestName has been added to the system",
            "success"
        )
    }
}