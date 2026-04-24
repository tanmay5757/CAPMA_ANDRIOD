package com.capma

import android.app.Application
import android.util.Log

class CapmaApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "app_started")
    }

    companion object {
        private const val TAG = "CapmaApplication"
    }
}