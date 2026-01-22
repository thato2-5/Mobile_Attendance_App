package com.example.guestattendance.ui.fragments

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.guestattendance.R
import com.example.guestattendance.model.Guest

class GuestSelectionAdapter : ListAdapter<Guest, GuestSelectionAdapter.GuestViewHolder>(DiffCallback) {

    private val selectedGuests = mutableSetOf<Int>()

    fun getSelectedGuestIds(): List<Int> = selectedGuests.toList()

    fun selectAll() {
        selectedGuests.clear()
        currentList.forEach { guest ->
            selectedGuests.add(guest.id)
        }
        notifyDataSetChanged()
    }

    fun deselectAll() {
        selectedGuests.clear()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_guest_selection, parent, false)
        return GuestViewHolder(view)
    }

    override fun onBindViewHolder(holder: GuestViewHolder, position: Int) {
        val guest = getItem(position)
        holder.bind(guest)
    }

    inner class GuestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val checkBox: CheckBox = itemView.findViewById(R.id.guestCheckBox)
        private val nameText: TextView = itemView.findViewById(R.id.guestNameText)
        private val detailsText: TextView = itemView.findViewById(R.id.guestDetailsText)

        fun bind(guest: Guest) {
            nameText.text = guest.name
            detailsText.text = buildString {
                if (!guest.email.isNullOrEmpty()) append("${guest.email} ")
                if (!guest.company.isNullOrEmpty()) append("- ${guest.company}")
            }.trim().ifEmpty { "No contact info" }

            checkBox.isChecked = selectedGuests.contains(guest.id)

            checkBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectedGuests.add(guest.id)
                } else {
                    selectedGuests.remove(guest.id)
                }
            }

            itemView.setOnClickListener {
                checkBox.isChecked = !checkBox.isChecked
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Guest>() {
        override fun areItemsTheSame(oldItem: Guest, newItem: Guest): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Guest, newItem: Guest): Boolean {
            return oldItem == newItem
        }
    }
}