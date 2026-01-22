package com.example.guestattendance.ui.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.guestattendance.R
import com.example.guestattendance.databinding.FragmentNotificationsBinding
import com.example.guestattendance.model.Notification
import com.example.guestattendance.viewmodel.NotificationViewModel

class NotificationsFragment : Fragment() {
    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!
    private val notificationViewModel: NotificationViewModel by viewModels()

    private lateinit var notificationsAdapter: NotificationsAdapter

    companion object {
        private const val TAG = "NotificationsFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d(TAG, "NotificationsFragment created")
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
        loadNotifications()
    }

    private fun setupRecyclerView() {
        notificationsAdapter = NotificationsAdapter { notification ->
            markNotificationAsRead(notification)
        }

        binding.notificationsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = notificationsAdapter
        }
    }

    private fun setupObservers() {
        notificationViewModel.notifications.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            binding.progressBar.visibility = View.GONE

            result.onSuccess { notifications ->
                Log.d(TAG, "Loaded ${notifications.size} notifications")
                if (notifications.isNotEmpty()) {
                    binding.notificationsRecyclerView.visibility = View.VISIBLE
                    binding.emptyState.visibility = View.GONE
                    notificationsAdapter.submitList(notifications)
                } else {
                    binding.notificationsRecyclerView.visibility = View.GONE
                    binding.emptyState.visibility = View.VISIBLE
                }
            }.onFailure { exception ->
                Log.e(TAG, "Failed to load notifications: ${exception.message}")
                binding.notificationsRecyclerView.visibility = View.GONE
                binding.emptyState.visibility = View.VISIBLE
                Toast.makeText(
                    requireContext(),
                    "Failed to load notifications: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        notificationViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (!binding.swipeRefresh.isRefreshing) {
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            }
        }

        notificationViewModel.markReadResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { success ->
                if (success) {
                    Toast.makeText(
                        requireContext(),
                        "Notification marked as read",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Failed to mark notification as read: ${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun setupClickListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            loadNotifications()
        }

        binding.markAllReadButton.setOnClickListener {
            markAllNotificationsAsRead()
        }

        // Back button - navigate to dashboard
        binding.backButton.setOnClickListener {
            navigateToDashboard()
        }
    }

    private fun navigateToDashboard() {
        try {
            // Using Navigation Component to go back to dashboard
            findNavController().navigate(R.id.action_notificationsFragment_to_dashboardFragment)
        } catch (e: Exception) {
            Log.e(TAG, "Navigation to dashboard error: ${e.message}")
            // Fallback: try to pop back stack or navigate up
            try {
                if (!findNavController().popBackStack()) {
                    findNavController().navigateUp()
                }
            } catch (e2: Exception) {
                Log.e(TAG, "Fallback navigation also failed: ${e2.message}")
                Toast.makeText(
                    requireContext(),
                    "Navigation error",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun loadNotifications() {
        notificationViewModel.loadNotifications()
    }

    private fun markNotificationAsRead(notification: Notification) {
        notificationViewModel.markNotificationAsRead(notification.id)
    }

    private fun markAllNotificationsAsRead() {
        notificationViewModel.markAllNotificationsAsRead()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}