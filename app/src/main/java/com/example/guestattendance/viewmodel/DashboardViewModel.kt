package com.example.guestattendance.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.guestattendance.model.DashboardResponse
import com.example.guestattendance.repository.AuthRepository
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class DashboardViewModel : ViewModel() {
    private val authRepository = AuthRepository()

    private val _dashboardData = MutableLiveData<Result<DashboardResponse>>()
    val dashboardData: LiveData<Result<DashboardResponse>> = _dashboardData

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun loadDashboard() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = authRepository.getDashboard()
                if (response.isSuccessful) {
                    val dashboardResponse = response.body()
                    if (dashboardResponse != null) {
                        _dashboardData.value = Result.success(dashboardResponse)
                    } else {
                        _dashboardData.value = Result.failure(Exception("Empty response from server"))
                    }
                } else {
                    when (response.code()) {
                        401 -> _dashboardData.value = Result.failure(Exception("Authentication required. Please login again."))
                        404 -> _dashboardData.value = Result.failure(Exception("Dashboard endpoint not found"))
                        500 -> _dashboardData.value = Result.failure(Exception("Server error"))
                        else -> _dashboardData.value = Result.failure(Exception("HTTP ${response.code()}: ${response.message()}"))
                    }
                }
            } catch (e: JsonSyntaxException) {
                _dashboardData.value = Result.failure(Exception("Invalid response format. Please check server configuration."))
            } catch (e: SocketTimeoutException) {
                _dashboardData.value = Result.failure(Exception("Connection timeout. Please check your internet."))
            } catch (e: UnknownHostException) {
                _dashboardData.value = Result.failure(Exception("Cannot connect to server. Check your connection."))
            } catch (e: Exception) {
                _dashboardData.value = Result.failure(Exception("Network error: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }
}