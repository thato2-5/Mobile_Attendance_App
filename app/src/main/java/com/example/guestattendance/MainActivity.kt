package com.example.guestattendance

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.guestattendance.databinding.ActivityMainBinding
import com.example.guestattendance.helper.WorkManagerHelper
import com.example.guestattendance.viewmodel.NotificationViewModel
import kotlinx.coroutines.launch


class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private val notificationViewModel: NotificationViewModel by viewModels()

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Simple setup without toolbar to avoid crashes
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // Setup bottom navigation
        binding.bottomNavigation.setupWithNavController(navController)

        // Setup app bar configuration
        val appBarConfiguration = AppBarConfiguration(
            setOf(R.id.dashboardFragment, R.id.attendanceFragment, R.id.notificationsFragment)
        )
        setupActionBarWithNavController(navController, appBarConfiguration)

        // Setup notification badge
        setupNotificationBadge()

        // Start background notification check
        WorkManagerHelper.scheduleNotificationCheck(this)
    }

    private fun setupNotificationBadge() {
        // Observe notification count and update badge
        notificationViewModel.notificationCount.observe(this) { result ->
            result.onSuccess { count ->
                updateNotificationBadge(count)
            }
        }

        // Load initial notification count
        lifecycleScope.launch {
            notificationViewModel.loadNotificationCount()
        }
    }

    private fun updateNotificationBadge(count: Int) {
        val badge = binding.bottomNavigation.getOrCreateBadge(R.id.notificationsFragment)
        if (count > 0) {
            badge.number = count
            badge.isVisible = true
        } else {
            badge.isVisible = false
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Cancel background work when app is destroyed
        WorkManagerHelper.cancelNotificationCheck(this)
    }

}