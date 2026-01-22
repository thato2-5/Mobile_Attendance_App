package com.example.guestattendance.ui.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.guestattendance.R
import com.example.guestattendance.databinding.FragmentDashboardBinding
import com.example.guestattendance.helper.WorkManagerHelper
import com.example.guestattendance.model.DashboardResponse
import com.example.guestattendance.network.RetrofitClient
import com.example.guestattendance.viewmodel.DashboardViewModel

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val dashboardViewModel: DashboardViewModel by viewModels()

    companion object {
        private const val TAG = "DashboardFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d(TAG, "DashboardFragment created")
        setupObservers()
        setupClickListeners()
        loadDashboardData()

        // Set up refresh listener
        binding.swipeRefresh.setOnRefreshListener {
            Log.d(TAG, "Manual refresh triggered")
            loadDashboardData()
        }
    }

    private fun setupObservers() {
        dashboardViewModel.dashboardData.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            result.onSuccess { dashboardResponse ->
                Log.d(TAG, "Dashboard data loaded successfully: $dashboardResponse")
                updateUI(dashboardResponse)
            }.onFailure { exception ->
                Log.e(TAG, "Failed to load dashboard: ${exception.message}", exception)
                Toast.makeText(
                    requireContext(),
                    "Failed to load dashboard: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
                showEmptyState()
            }
        }

        dashboardViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            Log.d(TAG, "Loading state: $isLoading")
            if (!binding.swipeRefresh.isRefreshing) {
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                if (isLoading) {
                    binding.contentGroup.visibility = View.GONE
                    binding.errorGroup.visibility = View.GONE
                }
            }
        }
    }

    private fun setupClickListeners() {
        // Navigate to Attendance Fragment
        binding.viewAttendanceButton.setOnClickListener {
            Log.d(TAG, "Navigate to attendance fragment")
            navigateToAttendance()
        }

        // Add Guest button (you can implement this later)
        binding.addGuestButton.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Add Learner feature coming soon!",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Navigate to Notifications Fragment
        binding.viewNotificationsButton.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Add Notification feature coming soon!",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Retry button for error state
        binding.retryButton.setOnClickListener {
            loadDashboardData()
        }

        // Logout button
        binding.logoutButton.setOnClickListener {
            Log.d(TAG, "Logout button clicked")
            showLogoutConfirmation()
        }
    }

    private fun navigateToAttendance() {
        try {
            // Using Navigation Component
            findNavController().navigate(R.id.action_dashboardFragment_to_attendanceFragment)
        } catch (e: Exception) {
            Log.e(TAG, "Navigation error: ${e.message}")
            Toast.makeText(
                requireContext(),
                "Navigation error: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun navigateToNotifications() {
        try {
            // Using Navigation Component
            findNavController().navigate(R.id.action_dashboardFragment_to_notificationsFragment)
        } catch (e: Exception) {
            Log.e(TAG, "Navigation to notifications error: ${e.message}")
            Toast.makeText(
                requireContext(),
                "Navigation error: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { dialog, which ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .setIcon(R.drawable.ic_logout)
            .show()
    }

    private fun performLogout() {
        try {
            Log.d(TAG, "Performing logout...")

            // Clear session data
            RetrofitClient.clearCookies()
            RetrofitClient.clearSession()

            // Cancel background notification checks
            WorkManagerHelper.cancelNotificationCheck(requireContext())

            // Show logout message
            Toast.makeText(
                requireContext(),
                "Logged out successfully",
                Toast.LENGTH_SHORT
            ).show()

            // Navigate back to login screen
            navigateToLogin()

        } catch (e: Exception) {
            Log.e(TAG, "Logout error: ${e.message}")
            Toast.makeText(
                requireContext(),
                "Logout failed: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()

            // Force navigation to login even if there's an error
            navigateToLogin()
        }
    }

    private fun navigateToLogin() {
        try {
            // Navigate to login fragment
            findNavController().navigate(R.id.action_dashboardFragment_to_loginFragment)
        } catch (e: Exception) {
            Log.e(TAG, "Navigation to login error: ${e.message}")
            // If navigation fails, try to clear the back stack and navigate
            try {
                findNavController().popBackStack(R.id.loginFragment, false)
            } catch (e2: Exception) {
                Log.e(TAG, "Fallback navigation also failed: ${e2.message}")
                // Last resort: restart the app
                requireActivity().finish()
            }
        }
    }

    private fun loadDashboardData() {
        Log.d(TAG, "Loading dashboard data...")
        dashboardViewModel.loadDashboard()
    }

    private fun updateUI(dashboard: DashboardResponse) {
        Log.d(TAG, "Updating UI with dashboard data")

        // Make content visible
        binding.contentGroup.visibility = View.VISIBLE
        binding.errorGroup.visibility = View.GONE

        // Update stats cards
        binding.totalGuestsText.text = dashboard.totalGuests.toString()
        binding.todayAttendanceText.text = dashboard.todayAttendance.toString()
        binding.activeGuestsText.text = dashboard.activeGuests.toString()
        binding.weeklyAttendanceText.text = dashboard.weeklyAttendance.toString()

        // Update recent activity
        if (dashboard.recentActivity.isNotEmpty()) {
            binding.recentActivityList.visibility = View.VISIBLE
            binding.emptyRecentActivity.visibility = View.GONE

            val recentActivity = dashboard.recentActivity
            val latestActivity = recentActivity.first()

            binding.latestGuestName.text = latestActivity.guestName
            binding.latestCheckInTime.text = latestActivity.checkIn
            binding.latestStatus.text = latestActivity.status

            // Set appropriate background based on status
            val statusBackground = when (latestActivity.status) {
                "Active" -> R.drawable.bg_status_active
                "Checked Out" -> R.drawable.bg_status_checked_out
                else -> R.drawable.bg_status_active
            }
            binding.latestStatus.setBackgroundResource(statusBackground)

            Log.d(TAG, "Recent activity updated: ${recentActivity.size} items")
        } else {
            binding.recentActivityList.visibility = View.GONE
            binding.emptyRecentActivity.visibility = View.VISIBLE
            Log.d(TAG, "No recent activity found")
        }
    }

    private fun showEmptyState() {
        binding.contentGroup.visibility = View.GONE
        binding.errorGroup.visibility = View.VISIBLE
        binding.errorText.text = "Unable to load dashboard data. Please check your connection and try again."
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}