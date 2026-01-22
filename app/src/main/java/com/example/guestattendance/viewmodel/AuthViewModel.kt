package com.example.guestattendance.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.guestattendance.model.LoginResponse
import com.example.guestattendance.model.ApiResponse
import com.example.guestattendance.repository.AuthRepository
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AuthViewModel : ViewModel() {
    private val authRepository = AuthRepository()

    private val _loginResult = MutableLiveData<Result<LoginResponse>>()
    val loginResult: LiveData<Result<LoginResponse>> = _loginResult

    private val _forgotPasswordResult = MutableLiveData<Result<ApiResponse>>()
    val forgotPasswordResult: LiveData<Result<ApiResponse>> = _forgotPasswordResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun login(username: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = authRepository.login(username, password)
                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse != null) {
                        _loginResult.value = Result.success(loginResponse)
                    } else {
                        _loginResult.value = Result.failure(Exception("Invalid response from server"))
                    }
                } else {
                    val errorMessage = when (response.code()) {
                        401 -> "Invalid username or password"
                        404 -> "Server not found"
                        500 -> "Server error"
                        else -> "Login failed: ${response.message()}"
                    }
                    _loginResult.value = Result.failure(Exception(errorMessage))
                }
            } catch (e: SocketTimeoutException) {
                _loginResult.value = Result.failure(Exception("Connection timeout. Please check your internet."))
            } catch (e: UnknownHostException) {
                _loginResult.value = Result.failure(Exception("Cannot connect to server. Check your connection."))
            } catch (e: Exception) {
                _loginResult.value = Result.failure(Exception("Network error: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun forgotPassword(email: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = authRepository.forgotPassword(email)
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse != null) {
                        _forgotPasswordResult.value = Result.success(apiResponse)
                    } else {
                        _forgotPasswordResult.value = Result.failure(Exception("Invalid response from server"))
                    }
                } else {
                    _forgotPasswordResult.value = Result.failure(Exception("Request failed: ${response.message()}"))
                }
            } catch (e: Exception) {
                _forgotPasswordResult.value = Result.failure(Exception("Network error: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }
}