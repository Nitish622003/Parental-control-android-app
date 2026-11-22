package com.example.myapplication

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MyDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.i("DeviceAdmin", "Family Guardian Device Administrator enabled successfully.")
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        Log.w("DeviceAdmin", "Unauthorized Device Administrator deactivation requested.")
        val familyId = PrefsManager.getFamilyId(context)
        if (familyId != null) {
            val firestoreManager = FirestoreManager()
            CoroutineScope(Dispatchers.IO).launch {
                firestoreManager.logBullyingAlert(
                    familyId,
                    FirestoreManager.BullyingAlert(
                        sender = "System Security",
                        messageSnippet = "Warning: Child attempted to deactivate Device Administrator protection.",
                        category = "SECURITY_TAMPER",
                        severity = "HIGH"
                    )
                )
            }
        }
        return "Device Administrator is strictly required to enforce Family Guardian protection policies. Deactivating this will alert your parents and lock the device."
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.w("DeviceAdmin", "Device Administrator disabled.")
    }
}
