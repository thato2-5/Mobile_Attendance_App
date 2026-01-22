package com.example.guestattendance.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.guestattendance.model.MarkReadResponse
import com.example.guestattendance.model.Notification
import com.example.guestattendance.model.NotificationCountResponse
import com.example.guestattendance.repository.AuthRepository
import kotlinx.coroutines.launch

class NotificationViewModel : ViewModel() {
    private val authRepository = AuthRepository()

    // Notifications list
    private val _notifications = MutableLiveData<Result<List<Notification>>>()
    val notifications: LiveData<Result<List<Notification>>> = _notifications

    // Notification count
    private val _notificationCount = MutableLiveData<Result<Int>>()
    val notificationCount: LiveData<Result<Int>> = _notificationCount

    // Mark read result
    private val _markReadResult = MutableLiveData<Result<Boolean>>()
    val markReadResult: LiveData<Result<Boolean>> = _markReadResult

    // Loading states
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadNotifications() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = authRepository.getNotifications()
                if (response.isSuccessful && response.body() != null) {
                    _notifications.value = Result.success(response.body()!!)
                } else {
                    _notifications.value = Result.failure(Exception("Failed to load notifications"))
                }
            } catch (e: Exception) {
                _notifications.value = Result.failure(Exception("Network error: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadNotificationCount() {
        viewModelScope.launch {
            try {
                val response = authRepository.getNotificationCount()
                if (response.isSuccessful && response.body() != null) {
                    _notificationCount.value = Result.success(response.body()!!.count)
                } else {
                    _notificationCount.value = Result.failure(Exception("Failed to load notification count"))
                }
            } catch (e: Exception) {
                _notificationCount.value = Result.failure(Exception("Network error: ${e.message}"))
            }
        }
    }

    fun markNotificationAsRead(notificationId: Int) {
        viewModelScope.launch {
            try {
                val response = authRepository.markNotificationRead(notificationId)
                if (response.isSuccessful && response.body() != null) {
                    _markReadResult.value = Result.success(response.body()!!.success)
                    // Reload notifications and count after marking as read
                    loadNotifications()
                    loadNotificationCount()
                } else {
                    _markReadResult.value = Result.failure(Exception("Failed to mark notification as read"))
                }
            } catch (e: Exception) {
                _markReadResult.value = Result.failure(Exception("Network error: ${e.message}"))
            }
        }
    }

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            try {
                val response = authRepository.markAllNotificationsRead()
                if (response.isSuccessful && response.body() != null) {
                    _markReadResult.value = Result.success(response.body()!!.success)
                    // Reload notifications and count after marking all as read
                    loadNotifications()
                    loadNotificationCount()
                } else {
                    _markReadResult.value = Result.failure(Exception("Failed to mark all notifications as read"))
                }
            } catch (e: Exception) {
                _markReadResult.value = Result.failure(Exception("Network error: ${e.message}"))
            }
        }
    }
}