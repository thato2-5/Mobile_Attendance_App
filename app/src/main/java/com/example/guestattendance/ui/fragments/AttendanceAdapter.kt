package com.example.guestattendance.ui.fragments

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.guestattendance.R
import com.example.guestattendance.databinding.ItemAttendanceBinding
import com.example.guestattendance.model.AttendanceRecord

class AttendanceAdapter(
    private val onItemClick: (AttendanceRecord) -> Unit
) : ListAdapter<AttendanceRecord, AttendanceAdapter.AttendanceViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendanceViewHolder {
        val binding = ItemAttendanceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AttendanceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AttendanceViewHolder, position: Int) {
        val attendanceRecord = getItem(position)
        holder.bind(attendanceRecord)
    }

    inner class AttendanceViewHolder(private val binding: ItemAttendanceBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(attendanceRecord: AttendanceRecord) {
            binding.guestNameText.text = attendanceRecord.guestName
            binding.checkInText.text = "Check-in: ${attendanceRecord.checkIn}"
            binding.checkOutText.text = "Check-out: ${attendanceRecord.checkOut ?: "-"}"
            binding.durationText.text = "Duration: ${attendanceRecord.duration ?: "In progress..."}"
            binding.purposeText.text = "Purpose: ${attendanceRecord.purpose}"
            binding.statusText.text = attendanceRecord.status

            // Set status color
            val statusColor = when (attendanceRecord.status) {
                "Active" -> R.color.warning
                "Completed" -> R.color.success
                else -> R.color.gray
            }
            binding.statusText.setTextColor(ContextCompat.getColor(binding.root.context, statusColor))

            // Show/hide check-out button
            if (attendanceRecord.canCheckOut) {
                binding.checkOutButton.visibility = View.VISIBLE
                binding.checkOutButton.setOnClickListener {
                    onItemClick(attendanceRecord)
                }
            } else {
                binding.checkOutButton.visibility = View.GONE
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<AttendanceRecord>() {
        override fun areItemsTheSame(oldItem: AttendanceRecord, newItem: AttendanceRecord): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AttendanceRecord, newItem: AttendanceRecord): Boolean {
            return oldItem == newItem
        }
    }
}