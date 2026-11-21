package com.example.myapplication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Device booted. Accessibility Service is managed by OS.")
            // Android OS automatically restarts our AppMonitorService because it is an AccessibilityService.
            // If we later add a Foreground Service for Location Tracking, we will start it here!
        }
    }
}