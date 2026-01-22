package com.example.guestattendance.ui.fragments

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.guestattendance.R
import com.example.guestattendance.databinding.ItemNotificationBinding
import com.example.guestattendance.model.Notification

class NotificationsAdapter(
    private val onNotificationClick: (Notification) -> Unit
) : ListAdapter<Notification, NotificationsAdapter.NotificationViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val notification = getItem(position)
        holder.bind(notification)
    }

    inner class NotificationViewHolder(private val binding: ItemNotificationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(notification: Notification) {
            binding.notificationTitle.text = notification.title
            binding.notificationMessage.text = notification.message
            binding.notificationTime.text = notification.createdAt

            // Set notification type styling
            val (backgroundColor, icon) = when (notification.type) {
                "success" -> Pair(R.drawable.bg_notification_success, R.drawable.ic_success)
                "warning" -> Pair(R.drawable.bg_notification_warning, R.drawable.ic_warning)
                "danger" -> Pair(R.drawable.bg_notification_danger, R.drawable.ic_error)
                else -> Pair(R.drawable.bg_notification_info, R.drawable.ic_info)
            }

            binding.notificationCard.setCardBackgroundColor(
                ContextCompat.getColor(binding.root.context, backgroundColor)
            )
            binding.notificationIcon.setImageResource(icon)

            // Set click listener
            binding.root.setOnClickListener {
                onNotificationClick(notification)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Notification>() {
        override fun areItemsTheSame(oldItem: Notification, newItem: Notification): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Notification, newItem: Notification): Boolean {
            return oldItem == newItem
        }
    }
}