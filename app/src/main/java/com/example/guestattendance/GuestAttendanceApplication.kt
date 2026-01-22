package com.example.guestattendance

import android.app.Application
import com.example.guestattendance.network.RetrofitClient

class GuestAttendanceApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitClient.initialize(this)
    }
}