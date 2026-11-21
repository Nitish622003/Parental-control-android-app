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
        val action = intent.action
        val data = intent.data ?: return
        val packageName = data.schemeSpecificPart
        val isReplacing = intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)

        // We do not want to alert parents for normal app updates.
        if (isReplacing) {
            Log.d("AppChangeReceiver", "Ignoring package update for: \$packageName")
            return
        }

        val familyId = PrefsManager.getFamilyId(context) ?: return

        val isInstall = action == Intent.ACTION_PACKAGE_ADDED
        val isUninstall = action == Intent.ACTION_PACKAGE_REMOVED

        if (isInstall || isUninstall) {
            // Try to resolve human-readable app name if possible, especially on install
            var appName = packageName
            if (isInstall) {
                try {
                    val packageManager = context.packageManager
                    val appInfo = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
                    appName = packageManager.getApplicationLabel(appInfo).toString()
                } catch (e: PackageManager.NameNotFoundException) {
                    Log.w("AppChangeReceiver", "Could not find name for package: \$packageName")
                }
            }

            val actionStr = if (isInstall) "Installed" else "Uninstalled"
            Log.d("AppChangeReceiver", "App $actionStr: $appName ($packageName)")

            scope.launch {
                firestoreManager.sendAppChangeAlert(familyId, appName, packageName, isInstall)
            }
        }
    }
}