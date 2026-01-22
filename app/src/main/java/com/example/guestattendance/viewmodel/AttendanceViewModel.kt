package com.example.guestattendance.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.guestattendance.model.*
import com.example.guestattendance.repository.AuthRepository
import kotlinx.coroutines.launch

class AttendanceViewModel : ViewModel() {
    private val authRepository = AuthRepository()

    // Guests
    private val _guests = MutableLiveData<Result<List<Guest>>>()
    val guests: LiveData<Result<List<Guest>>> = _guests

    // Attendance records
    private val _attendanceRecords = MutableLiveData<Result<List<AttendanceRecord>>>()
    val attendanceRecords: LiveData<Result<List<AttendanceRecord>>> = _attendanceRecords

    // Check-in result
    private val _checkInResult = MutableLiveData<Result<CheckInResponse>>()
    val checkInResult: LiveData<Result<CheckInResponse>> = _checkInResult

    // Check-out result
    private val _checkOutResult = MutableLiveData<Result<CheckOutResponse>>()
    val checkOutResult: LiveData<Result<CheckOutResponse>> = _checkOutResult

    // Loading states
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Filter states
    private val _filters = MutableLiveData<AttendanceFilters>()
    val filters: LiveData<AttendanceFilters> = _filters

    // Add to AttendanceViewModel.kt

    // Bulk check-in result
    private val _bulkCheckInResult = MutableLiveData<Result<BulkCheckInResponse>>()
    val bulkCheckInResult: LiveData<Result<BulkCheckInResponse>> = _bulkCheckInResult

    fun bulkCheckIn(guestIds: List<Int>, purpose: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = authRepository.bulkCheckIn(guestIds, purpose)
                if (response.isSuccessful && response.body() != null) {
                    _bulkCheckInResult.value = Result.success(response.body()!!)
                } else {
                    _bulkCheckInResult.value = Result.failure(Exception("Failed to check in learners"))
                }
            } catch (e: Exception) {
                _bulkCheckInResult.value = Result.failure(Exception("Network error: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    init {
        _filters.value = AttendanceFilters()
    }

    fun loadGuests() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = authRepository.getGuests()
                if (response.isSuccessful && response.body() != null) {
                    _guests.value = Result.success(response.body()!!)
                } else {
                    _guests.value = Result.failure(Exception("Failed to load learners"))
                }
            } catch (e: Exception) {
                _guests.value = Result.failure(Exception("Network error: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadAttendance(date: String? = null, guest: String? = null, status: String? = null) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = authRepository.getAttendance(date, guest, status)
                if (response.isSuccessful && response.body() != null) {
                    _attendanceRecords.value = Result.success(response.body()!!)
                } else {
                    _attendanceRecords.value = Result.failure(Exception("Failed to load attendance records"))
                }
            } catch (e: Exception) {
                _attendanceRecords.value = Result.failure(Exception("Network error: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun checkInGuest(guestId: Int, purpose: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = authRepository.checkIn(guestId, purpose)
                if (response.isSuccessful && response.body() != null) {
                    _checkInResult.value = Result.success(response.body()!!)
                } else {
                    _checkInResult.value = Result.failure(Exception("Failed to check in learner"))
                }
            } catch (e: Exception) {
                _checkInResult.value = Result.failure(Exception("Network error: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun checkOutGuest(attendanceId: Int) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = authRepository.checkOut(attendanceId)
                if (response.isSuccessful && response.body() != null) {
                    _checkOutResult.value = Result.success(response.body()!!)
                } else {
                    _checkOutResult.value = Result.failure(Exception("Failed to check out learner"))
                }
            } catch (e: Exception) {
                _checkOutResult.value = Result.failure(Exception("Network error: ${e.message}"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateFilters(date: String? = null, guest: String? = null, status: String? = null) {
        _filters.value = AttendanceFilters(date, guest, status)
        loadAttendance(date, guest, status)
    }
}

data class AttendanceFilters(
    val date: String? = null,
    val guest: String? = null,
    val status: String? = null
)