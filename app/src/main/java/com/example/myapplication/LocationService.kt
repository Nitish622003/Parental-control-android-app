package com.example.myapplication

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest

class LocationService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private lateinit var geofenceManager: GeofenceManager
    private var callLogObserver: CallLogObserver? = null
    private val firestoreManager = FirestoreManager()

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)
    private var familyId: String? = null
    private var maxSpeedLimitKmH = 80

    override fun onCreate() {
        super.onCreate()
        Log.d("LocationService", "LocationService started")

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        geofenceManager = GeofenceManager(this)
        familyId = PrefsManager.getFamilyId(this)

        setupLocationUpdates()
        registerCallLogObserver()

        if (familyId != null) {
            setupGeofencingSync(familyId!!)
            setupSpeedLimitSync(familyId!!)
            syncContactsToFirestore(familyId!!)
        }
    }

    private fun setupSpeedLimitSync(familyId: String) {
        serviceScope.launch {
            firestoreManager.getMaxSpeedLimitFlow(familyId).collectLatest { limit ->
                Log.d("LocationService", "Received updated max speed limit: $limit km/h")
                maxSpeedLimitKmH = limit
            }
        }
    }

    private fun setupLocationUpdates() {
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, 5 * 60 * 1000L) // 5 minutes
            .setMinUpdateIntervalMillis(60 * 1000L) // 1 min
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                for (location in locationResult.locations) {
                    Log.d("LocationService", "New location: ${location.latitude}, ${location.longitude}")
                    pushLocationToFirestore(location)
                }
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
        } catch (e: SecurityException) {
            Log.e("LocationService", "Location permission missing", e)
        }
    }

    private fun pushLocationToFirestore(location: Location) {
        val speedKmH = if (location.hasSpeed()) (location.speed * 3.6f).toInt() else 0
        familyId?.let { id ->
            serviceScope.launch {
                firestoreManager.updateLocation(id, location.latitude, location.longitude, speedKmH)

                // Speeding Alert Enforcement
                if (speedKmH > maxSpeedLimitKmH) {
                    Log.w("LocationService", "Speeding detected: $speedKmH km/h > limit $maxSpeedLimitKmH km/h")
                    firestoreManager.logSpeedAlert(id, speedKmH, maxSpeedLimitKmH)
                }
            }
        }
    }

    private fun setupGeofencingSync(familyId: String) {
        serviceScope.launch {
            firestoreManager.getGeofencesFlow(familyId).collectLatest { geofences ->
                Log.d("LocationService", "Received updated geofences: \$geofences")
                geofenceManager.updateGeofences(geofences)
            }
        }
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Location Monitoring Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Actively monitoring location for parental controls"
            }
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setContentTitle("Monitoring Active")
        .setContentText("Your location is being shared with your parent.")
        .setSmallIcon(android.R.drawable.ic_menu_mylocation)
        .setOngoing(true)
        .build()

    private fun registerCallLogObserver() {
        try {
            callLogObserver = CallLogObserver(this, Handler(Looper.getMainLooper()))
            contentResolver.registerContentObserver(
                CallLog.Calls.CONTENT_URI,
                true,
                callLogObserver!!
            )
            Log.d("LocationService", "Registered CallLogObserver")
        } catch (e: Exception) {
            Log.e("LocationService", "Error registering CallLogObserver", e)
        }
    }

    private fun syncContactsToFirestore(familyId: String) {
        if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_CONTACTS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Log.w("LocationService", "READ_CONTACTS permission missing")
            return
        }

        serviceScope.launch(Dispatchers.IO) {
            try {
                val contactsList = mutableListOf<FirestoreManager.ContactItem>()
                val cursor = contentResolver.query(
                    android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(
                        android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null, null, null
                )

                cursor?.use {
                    val nameIdx = it.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val numIdx = it.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER)

                    while (it.moveToNext()) {
                        val name = if (nameIdx >= 0) it.getString(nameIdx) ?: "" else ""
                        val num = if (numIdx >= 0) it.getString(numIdx) ?: "" else ""
                        if (num.isNotBlank()) {
                            contactsList.add(FirestoreManager.ContactItem(name, num))
                        }
                    }
                }

                if (contactsList.isNotEmpty()) {
                    firestoreManager.updateContactsList(familyId, contactsList.distinctBy { it.number })
                    Log.d("LocationService", "Successfully synced ${contactsList.size} contacts")
                }
            } catch (e: Exception) {
                Log.e("LocationService", "Error syncing contacts", e)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        callLogObserver?.let {
            contentResolver.unregisterContentObserver(it)
        }
        serviceJob.cancel()
    }

    companion object {
        private const val NOTIFICATION_ID = 12345
        private const val CHANNEL_ID = "LocationServiceChannel"
    }
}