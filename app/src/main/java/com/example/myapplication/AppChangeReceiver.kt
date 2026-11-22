package com.example.myapplication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AppChangeReceiver : BroadcastReceiver() {

    private val firestoreManager = FirestoreManager()
    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val data = intent.data ?: return
        if (data.scheme != "package") return

        val packageName = data.schemeSpecificPart ?: return
        if (packageName.isBlank() || packageName.contains("/") || packageName.contains("\\")) return

        val isReplacing = intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
        if (isReplacing) {
            Log.d("AppChangeReceiver", "Ignoring package update for: $packageName")
            return
        }

        val familyId = PrefsManager.getFamilyId(context) ?: return

        val isInstall = action == Intent.ACTION_PACKAGE_ADDED
        val isUninstall = action == Intent.ACTION_PACKAGE_REMOVED

        if (!isInstall && !isUninstall) return

        // Anti-spoofing check: If an install event is claimed, verify package actually exists on device
        if (isInstall) {
            try {
                context.packageManager.getPackageInfo(packageName, 0)
            } catch (e: PackageManager.NameNotFoundException) {
                Log.w("AppChangeReceiver", "Spoofed package add intent detected: $packageName does not exist")
                return
            }
        }

        var appName = packageName
        if (isInstall) {
            try {
                val packageManager = context.packageManager
                val appInfo = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
                appName = packageManager.getApplicationLabel(appInfo).toString()
            } catch (e: PackageManager.NameNotFoundException) {
                Log.w("AppChangeReceiver", "Could not find name for package: $packageName")
            }
        }

        val actionStr = if (isInstall) "Installed" else "Uninstalled"
        Log.d("AppChangeReceiver", "App $actionStr: $appName ($packageName)")

        scope.launch {
            firestoreManager.sendAppChangeAlert(familyId, appName, packageName, isInstall)
        }
    }
}