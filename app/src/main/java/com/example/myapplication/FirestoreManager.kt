package com.example.myapplication

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AppInfo(val name: String, val packageName: String, val category: String = "Other")

class FirestoreManager {
    private val db = FirebaseFirestore.getInstance()
    private val rulesCollection = db.collection("family_rules")
    private val pairingCodesCollection = db.collection("pairing_codes")

    fun sanitizeDocId(id: String): String {
        return SecurityUtils.sanitizeDocId(id)
    }

    private fun getStringList(snapshot: com.google.firebase.firestore.DocumentSnapshot, field: String): List<String> {
        return (snapshot.get(field) as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    }

    private fun getIntMap(snapshot: com.google.firebase.firestore.DocumentSnapshot, field: String): Map<String, Int> {
        val raw = snapshot.get(field) as? Map<*, *> ?: return emptyMap()
        return raw.entries.mapNotNull { (k, v) ->
            val key = k as? String
            val value = (v as? Number)?.toInt()
            if (key != null && value != null) key to value else null
        }.toMap()
    }

    private fun getStringAnyMap(snapshot: com.google.firebase.firestore.DocumentSnapshot, field: String): Map<String, Any>? {
        val raw = snapshot.get(field) as? Map<*, *> ?: return null
        val result = mutableMapOf<String, Any>()
        for ((k, v) in raw) {
            if (k is String && v != null) {
                result[k] = v
            }
        }
        return result
    }

    private fun getMapList(snapshot: com.google.firebase.firestore.DocumentSnapshot, field: String): List<Map<String, Any>> {
        val rawList = snapshot.get(field) as? List<*> ?: return emptyList()
        return rawList.mapNotNull { item ->
            val rawMap = item as? Map<*, *> ?: return@mapNotNull null
            val typed = mutableMapOf<String, Any>()
            for ((k, v) in rawMap) {
                if (k is String && v != null) {
                    typed[k] = v
                }
            }
            typed
        }
    }

    // --- Blocked Apps ---

    fun getBlockedAppsFlow(familyId: String): Flow<List<String>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val blockedApps = getStringList(snapshot, "blockedApps")
                    trySend(blockedApps)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun updateBlockedApps(familyId: String, apps: List<String>) {
        try {
            val data = hashMapOf("blockedApps" to apps)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated blocked apps")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating blocked apps", e)
        }
    }

    // --- Screen Time Stats ---

    data class RangeUsageStats(
        val totalMs: Long = 0L,
        val dailyAverageMs: Long = 0L,
        val appTotals: Map<String, Long> = emptyMap(),
        val dailyTotals: Map<String, Long> = emptyMap() // YYYY-MM-DD -> totalMs
    )

    suspend fun updateUsageStats(familyId: String, stats: Map<String, Long>, dateKey: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) {
        try {
            // Save to 'daily' for instant real-time today monitoring
            rulesCollection.document(sanitizeDocId(familyId)).collection("stats").document("daily").set(stats).await()
            // Save to historical date document YYYY-MM-DD
            rulesCollection.document(sanitizeDocId(familyId)).collection("stats").document(dateKey).set(stats).await()
            Log.d("FirestoreManager", "Successfully updated usage stats for date: $dateKey")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating usage stats", e)
        }
    }

    fun getUsageStatsFlow(familyId: String): Flow<Map<String, Long>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("stats").document("daily")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val data = snapshot.data?.mapValues { (it.value as? Number)?.toLong() ?: 0L } ?: emptyMap()
                    trySend(data)
                } else {
                    trySend(emptyMap())
                }
            }

        awaitClose { subscription.remove() }
    }

    fun getUsageStatsForRangeFlow(familyId: String, daysLimit: Int): Flow<RangeUsageStats> = callbackFlow {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val collectionRef = rulesCollection.document(sanitizeDocId(familyId)).collection("stats")

        val query = if (daysLimit > 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -(daysLimit - 1))
            val startDateKey = dateFormat.format(cal.time)
            collectionRef.whereGreaterThanOrEqualTo(com.google.firebase.firestore.FieldPath.documentId(), startDateKey)
        } else {
            collectionRef
        }

        val subscription = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("FirestoreManager", "Range listen failed.", error)
                return@addSnapshotListener
            }

            if (snapshot != null) {
                var totalMs = 0L
                val appTotals = mutableMapOf<String, Long>()
                val dailyTotals = mutableMapOf<String, Long>()

                for (doc in snapshot.documents) {
                    if (doc.id == "daily") continue // Skip internal daily alias
                    val dayData = doc.data?.mapValues { (it.value as? Number)?.toLong() ?: 0L } ?: emptyMap()
                    val dayTotal = dayData.values.sum()
                    dailyTotals[doc.id] = dayTotal
                    totalMs += dayTotal

                    for ((pkg, ms) in dayData) {
                        appTotals[pkg] = (appTotals[pkg] ?: 0L) + ms
                    }
                }

                val activeDays = if (dailyTotals.isNotEmpty()) dailyTotals.size else 1
                val avgMs = totalMs / activeDays
                trySend(RangeUsageStats(totalMs, avgMs, appTotals, dailyTotals))
            } else {
                trySend(RangeUsageStats())
            }
        }

        awaitClose { subscription.remove() }
    }

    // --- Installed Apps ---

    suspend fun updateInstalledApps(familyId: String, apps: List<AppInfo>) {
        try {
            val data = hashMapOf("installedApps" to apps.map { mapOf("name" to it.name, "packageName" to it.packageName, "category" to it.category) })
            rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("apps").set(data).await()
            Log.d("FirestoreManager", "Successfully updated installed apps")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating installed apps", e)
        }
    }

    fun getInstalledAppsFlow(familyId: String): Flow<List<AppInfo>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("apps")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val rawList = getMapList(snapshot, "installedApps")
                    val apps = rawList.mapNotNull {
                        val name = it["name"] as? String
                        val pkg = it["packageName"] as? String
                        val cat = it["category"] as? String ?: "Other"
                        if (name != null && pkg != null) AppInfo(name, pkg, cat) else null
                    }
                    trySend(apps)
                } else {
                    trySend(emptyList())
                }
            }

        awaitClose { subscription.remove() }
    }

    // --- Web Filtering (Chrome) ---

    suspend fun updateBlockedWebsites(familyId: String, sites: List<String>) {
        try {
            val data = hashMapOf("blockedWebsites" to sites)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated blocked websites")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating blocked websites", e)
        }
    }

    fun getBlockedWebsitesFlow(familyId: String): Flow<List<String>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val sites = getStringList(snapshot, "blockedWebsites")
                    trySend(sites)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Screen Time Limits ---

    suspend fun updateDailyLimit(familyId: String, limitMinutes: Int) {
        try {
            val data = hashMapOf("dailyLimitMinutes" to limitMinutes)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated daily limit")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating daily limit", e)
        }
    }

    fun getDailyLimitFlow(familyId: String): Flow<Int> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val limit = (snapshot.get("dailyLimitMinutes") as? Number)?.toInt() ?: 120
                    trySend(limit)
                } else {
                    trySend(120) // Default to 120 minutes (2 hours)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun updateAppTimeLimits(familyId: String, limits: Map<String, Int>) {
        try {
            val data = hashMapOf("appTimeLimits" to limits)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated app time limits")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating app time limits", e)
        }
    }

    fun getAppTimeLimitsFlow(familyId: String): Flow<Map<String, Int>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val limits = getIntMap(snapshot, "appTimeLimits")
                    trySend(limits)
                } else {
                    trySend(emptyMap())
                }
            }
        awaitClose { subscription.remove() }
    }
    
    // --- YouTube Keyword Filtering ---
    
    suspend fun updateBlockedKeywords(familyId: String, keywords: List<String>) {
        try {
            val data = hashMapOf("blockedKeywords" to keywords)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated blocked keywords")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating blocked keywords", e)
        }
    }

    fun getBlockedKeywordsFlow(familyId: String): Flow<List<String>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val keywords = getStringList(snapshot, "blockedKeywords")
                    trySend(keywords)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }
    
    // --- Forced SafeSearch & Restricted Mode ---
    
    suspend fun updateForceSafeSearch(familyId: String, isEnabled: Boolean) {
        try {
            val data = hashMapOf("isForceSafeSearchEnabled" to isEnabled)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated Force SafeSearch status")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating Force SafeSearch status", e)
        }
    }

    fun getForceSafeSearchFlow(familyId: String): Flow<Boolean> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val isEnabled = snapshot.getBoolean("isForceSafeSearchEnabled") ?: false
                    trySend(isEnabled)
                } else {
                    trySend(false)
                }
            }
        awaitClose { subscription.remove() }
    }
    
    // --- Category-Based Time Limits ---
    
    suspend fun updateCategoryTimeLimits(familyId: String, limits: Map<String, Int>) {
        try {
            val data = hashMapOf("categoryTimeLimits" to limits)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated category time limits")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating category time limits", e)
        }
    }

    fun getCategoryTimeLimitsFlow(familyId: String): Flow<Map<String, Int>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val limits = getIntMap(snapshot, "categoryTimeLimits")
                    trySend(limits)
                } else {
                    trySend(emptyMap())
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Always Allowed Apps ---
    
    suspend fun updateAlwaysAllowedApps(familyId: String, apps: List<String>) {
        try {
            val data = hashMapOf("alwaysAllowedApps" to apps)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated always-allowed apps")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating always-allowed apps", e)
        }
    }

    fun getAlwaysAllowedAppsFlow(familyId: String): Flow<List<String>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val allowedApps = getStringList(snapshot, "alwaysAllowedApps")
                    trySend(allowedApps)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }
    
    // --- School & Study Focus Mode ---

    data class FocusSchedule(
        val isEnabled: Boolean = false,
        val startHour: Int = 8,    // 8 AM default
        val startMinute: Int = 0,
        val endHour: Int = 15,     // 3 PM default
        val endMinute: Int = 0,
        val daysOfWeek: List<Int> = listOf(2, 3, 4, 5, 6) // Mon-Fri (Calendar.MONDAY = 2)
    )

    suspend fun updateFocusSchedule(familyId: String, schedule: FocusSchedule) {
        try {
            val data = hashMapOf(
                "focusSchedule" to mapOf(
                    "isEnabled" to schedule.isEnabled,
                    "startHour" to schedule.startHour,
                    "startMinute" to schedule.startMinute,
                    "endHour" to schedule.endHour,
                    "endMinute" to schedule.endMinute,
                    "daysOfWeek" to schedule.daysOfWeek
                )
            )
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated focus schedule")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating focus schedule", e)
        }
    }

    fun getFocusScheduleFlow(familyId: String): Flow<FocusSchedule?> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val data = getStringAnyMap(snapshot, "focusSchedule")
                    if (data != null) {
                        val daysRaw = data["daysOfWeek"] as? List<*>
                        val days = daysRaw?.mapNotNull { (it as? Number)?.toInt() } ?: listOf(2, 3, 4, 5, 6)
                        val schedule = FocusSchedule(
                            isEnabled = data["isEnabled"] as? Boolean ?: false,
                            startHour = (data["startHour"] as? Number)?.toInt() ?: 8,
                            startMinute = (data["startMinute"] as? Number)?.toInt() ?: 0,
                            endHour = (data["endHour"] as? Number)?.toInt() ?: 15,
                            endMinute = (data["endMinute"] as? Number)?.toInt() ?: 0,
                            daysOfWeek = days
                        )
                        trySend(schedule)
                    } else {
                        trySend(null)
                    }
                } else {
                    trySend(null)
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Bedtime Schedule ---
    
    data class BedtimeSchedule(
        val isEnabled: Boolean = false,
        val startHour: Int = 21,   // 9 PM default
        val startMinute: Int = 0,
        val endHour: Int = 7,      // 7 AM default
        val endMinute: Int = 0
    )

    suspend fun updateBedtimeSchedule(familyId: String, schedule: BedtimeSchedule) {
        try {
            val data = hashMapOf(
                "bedtimeSchedule" to mapOf(
                    "isEnabled" to schedule.isEnabled,
                    "startHour" to schedule.startHour,
                    "startMinute" to schedule.startMinute,
                    "endHour" to schedule.endHour,
                    "endMinute" to schedule.endMinute
                )
            )
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated bedtime schedule")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating bedtime schedule", e)
        }
    }

    fun getBedtimeScheduleFlow(familyId: String): Flow<BedtimeSchedule?> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val data = getStringAnyMap(snapshot, "bedtimeSchedule")
                    if (data != null) {
                        val schedule = BedtimeSchedule(
                            isEnabled = data["isEnabled"] as? Boolean ?: false,
                            startHour = (data["startHour"] as? Number)?.toInt() ?: 21,
                            startMinute = (data["startMinute"] as? Number)?.toInt() ?: 0,
                            endHour = (data["endHour"] as? Number)?.toInt() ?: 7,
                            endMinute = (data["endMinute"] as? Number)?.toInt() ?: 0
                        )
                        trySend(schedule)
                    } else {
                        trySend(null)
                    }
                } else {
                    trySend(null)
                }
            }
        awaitClose { subscription.remove() }
    }
    
    // --- Instant Remote Lock ---
    
    suspend fun updateRemoteLockStatus(familyId: String, isLocked: Boolean) {
        try {
            val data = hashMapOf("isRemoteLocked" to isLocked)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated remote lock status")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating remote lock status", e)
        }
    }

    fun getRemoteLockStatusFlow(familyId: String): Flow<Boolean> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val isLocked = snapshot.getBoolean("isRemoteLocked") ?: false
                    trySend(isLocked)
                } else {
                    trySend(false)
                }
            }
        awaitClose { subscription.remove() }
    }
    
    // --- Parent Security PIN ---
    
    suspend fun updateParentPin(familyId: String, pin: String) {
        try {
            val data = hashMapOf("parentPin" to pin)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated Parent PIN")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating Parent PIN", e)
        }
    }

    fun getParentPinFlow(familyId: String): Flow<String?> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val pin = snapshot.getString("parentPin")
                    trySend(pin)
                } else {
                    trySend(null)
                }
            }
        awaitClose { subscription.remove() }
    }
    
    // --- FCM Token Management ---
    
    suspend fun updateParentFcmToken(familyId: String, token: String) {
        try {
            val data = hashMapOf("fcmToken" to token)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated FCM token")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating FCM token", e)
        }
    }
    
    // --- Emergency Alerts (SOS) ---

    data class SosStatus(
        val isActive: Boolean = false,
        val timestamp: Long = 0L,
        val lat: Double = 0.0,
        val lng: Double = 0.0
    )

    suspend fun sendSosAlert(familyId: String, lat: Double, lng: Double) {
        try {
            val now = System.currentTimeMillis()
            val alertData = hashMapOf(
                "type" to "SOS",
                "lat" to lat,
                "lng" to lng,
                "timestamp" to now
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("alerts").add(alertData).await()

            val sosStatus = hashMapOf(
                "isSosActive" to true,
                "sosTimestamp" to now,
                "sosLat" to lat,
                "sosLng" to lng
            )
            rulesCollection.document(sanitizeDocId(familyId)).set(sosStatus, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully logged SOS alert and updated status")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error logging SOS alert", e)
        }
    }

    suspend fun resolveSosAlert(familyId: String) {
        try {
            val data = hashMapOf("isSosActive" to false)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully resolved SOS alert")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error resolving SOS alert", e)
        }
    }

    fun getSosStatusFlow(familyId: String): Flow<SosStatus> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen to SOS failed.", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val isActive = snapshot.getBoolean("isSosActive") ?: false
                    val timestamp = snapshot.getLong("sosTimestamp") ?: 0L
                    val lat = snapshot.getDouble("sosLat") ?: 0.0
                    val lng = snapshot.getDouble("sosLng") ?: 0.0
                    trySend(SosStatus(isActive, timestamp, lat, lng))
                } else {
                    trySend(SosStatus())
                }
            }
        awaitClose { subscription.remove() }
    }
    
    // --- Call & SMS Logging ---
    
    data class SmsLogEntry(val sender: String, val body: String, val timestamp: Long, val isIncoming: Boolean)
    data class CallLogEntry(val number: String, val durationSec: Long, val type: String, val timestamp: Long)

    suspend fun logSms(familyId: String, sender: String, body: String, isIncoming: Boolean) {
        try {
            val data = hashMapOf(
                "sender" to sender,
                "body" to body,
                "timestamp" to System.currentTimeMillis(),
                "isIncoming" to isIncoming
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("sms_logs").add(data).await()
            Log.d("FirestoreManager", "Successfully logged SMS")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error logging SMS", e)
        }
    }

    fun getSmsLogsFlow(familyId: String): Flow<List<SmsLogEntry>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("sms_logs")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val logs = snapshot.documents.mapNotNull { doc ->
                        val sender = doc.getString("sender")
                        val body = doc.getString("body")
                        val timestamp = doc.getLong("timestamp")
                        val isIncoming = doc.getBoolean("isIncoming") ?: true
                        if (sender != null && body != null && timestamp != null) {
                            SmsLogEntry(sender, body, timestamp, isIncoming)
                        } else null
                    }
                    trySend(logs)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun logCall(familyId: String, number: String, durationSec: Long, callType: String) {
        try {
            val data = hashMapOf(
                "number" to number,
                "durationSec" to durationSec,
                "type" to callType,
                "timestamp" to System.currentTimeMillis()
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("call_logs").add(data).await()
            Log.d("FirestoreManager", "Successfully logged call")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error logging call", e)
        }
    }

    fun getCallLogsFlow(familyId: String): Flow<List<CallLogEntry>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("call_logs")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val logs = snapshot.documents.mapNotNull { doc ->
                        val number = doc.getString("number")
                        val duration = doc.getLong("durationSec")
                        val type = doc.getString("type")
                        val timestamp = doc.getLong("timestamp")
                        if (number != null && duration != null && type != null && timestamp != null) {
                            CallLogEntry(number, duration, type, timestamp)
                        } else null
                    }
                    trySend(logs)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Subscription & Pro Tier Management ---

    data class UserSubscription(
        val tier: String = "PRO_TRIAL", // "FREE", "PRO_TRIAL", "PRO"
        val trialEndTimestamp: Long = System.currentTimeMillis() + (14L * 24 * 60 * 60 * 1000L) // 14 days
    ) {
        fun isProActive(): Boolean {
            if (tier == "PRO") return true
            if (tier == "PRO_TRIAL" && System.currentTimeMillis() < trialEndTimestamp) return true
            return false
        }

        fun remainingTrialDays(): Int {
            if (tier != "PRO_TRIAL") return 0
            val diffMs = trialEndTimestamp - System.currentTimeMillis()
            return if (diffMs > 0) (diffMs / (1000 * 60 * 60 * 24)).toInt() + 1 else 0
        }
    }

    fun getSubscriptionStatusFlow(familyId: String): Flow<UserSubscription> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("subscription").document("status")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val tier = snapshot.getString("tier") ?: "PRO_TRIAL"
                    val trialEnd = snapshot.getLong("trialEndTimestamp") ?: (System.currentTimeMillis() + 14L * 24 * 60 * 60 * 1000L)
                    trySend(UserSubscription(tier, trialEnd))
                } else {
                    // Initialize default 14-day trial for new family
                    val defaultSub = UserSubscription()
                    rulesCollection.document(sanitizeDocId(familyId)).collection("subscription").document("status").set(
                        mapOf("tier" to defaultSub.tier, "trialEndTimestamp" to defaultSub.trialEndTimestamp)
                    )
                    trySend(defaultSub)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun upgradeToPro(familyId: String) {
        try {
            val data = mapOf("tier" to "PRO")
            rulesCollection.document(sanitizeDocId(familyId)).collection("subscription").document("status").set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully upgraded family to PRO")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error upgrading to PRO", e)
        }
    }

    suspend fun recordVerifiedPlayStorePurchase(
        familyId: String,
        orderId: String,
        purchaseToken: String,
        productIds: List<String>,
        purchaseTime: Long
    ) {
        try {
            val data = mapOf(
                "tier" to "PRO",
                "verifiedByPlayStore" to true,
                "orderId" to orderId,
                "purchaseToken" to purchaseToken,
                "productIds" to productIds,
                "purchaseTime" to purchaseTime,
                "lastVerifiedAt" to System.currentTimeMillis()
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("subscription").document("status").set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully recorded verified Play Store purchase for $familyId")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error recording Play Store purchase", e)
        }
    }
    
    // --- App Install/Uninstall Alerts & Approval ---

    data class AppInstallAlert(
        val id: String = "",
        val appName: String = "",
        val packageName: String = "",
        val isInstall: Boolean = true,
        val timestamp: Long = 0L,
        val isReviewed: Boolean = false,
        val actionTaken: String = "PENDING" // "ALLOWED", "BLOCKED", "PENDING"
    )

    suspend fun sendAppChangeAlert(familyId: String, appName: String, packageName: String, isInstall: Boolean) {
        try {
            val alertData = hashMapOf(
                "type" to "APP_CHANGE",
                "appName" to appName,
                "packageName" to packageName,
                "isInstall" to isInstall,
                "timestamp" to System.currentTimeMillis(),
                "isReviewed" to false,
                "actionTaken" to "PENDING"
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("alerts").add(alertData).await()
            Log.d("FirestoreManager", "Successfully logged App Change alert")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error logging App Change alert", e)
        }
    }

    fun getAppInstallAlertsFlow(familyId: String): Flow<List<AppInstallAlert>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .collection("alerts")
            .whereEqualTo("type", "APP_CHANGE")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to app alerts", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val alerts = snapshot.documents.mapNotNull { doc ->
                        val appName = doc.getString("appName") ?: return@mapNotNull null
                        val pkg = doc.getString("packageName") ?: ""
                        val isInstall = doc.getBoolean("isInstall") ?: true
                        val time = doc.getLong("timestamp") ?: 0L
                        val reviewed = doc.getBoolean("isReviewed") ?: false
                        val action = doc.getString("actionTaken") ?: "PENDING"
                        AppInstallAlert(
                            id = doc.id,
                            appName = appName,
                            packageName = pkg,
                            isInstall = isInstall,
                            timestamp = time,
                            isReviewed = reviewed,
                            actionTaken = action
                        )
                    }.sortedByDescending { it.timestamp }
                    trySend(alerts)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun reviewAppInstall(familyId: String, alertId: String, packageName: String, shouldBlock: Boolean) {
        try {
            val action = if (shouldBlock) "BLOCKED" else "ALLOWED"
            rulesCollection.document(sanitizeDocId(familyId))
                .collection("alerts")
                .document(alertId)
                .update(mapOf("isReviewed" to true, "actionTaken" to action))
                .await()

            if (shouldBlock) {
                val doc = rulesCollection.document(sanitizeDocId(familyId)).get().await()
                val currentBlocked = getStringList(doc, "blockedApps")
                if (!currentBlocked.contains(packageName)) {
                    updateBlockedApps(familyId, currentBlocked + packageName)
                }
            }
            Log.d("FirestoreManager", "Successfully reviewed app $packageName -> $action")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error reviewing app install", e)
        }
    }

    // --- Vehicle Speed & Driving Safety ---

    suspend fun updateMaxSpeedLimit(familyId: String, speedLimitKmH: Int) {
        try {
            val data = hashMapOf("maxSpeedLimitKmH" to speedLimitKmH)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated max speed limit")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating max speed limit", e)
        }
    }

    fun getMaxSpeedLimitFlow(familyId: String): Flow<Int> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val speedLimit = (snapshot.get("maxSpeedLimitKmH") as? Number)?.toInt() ?: 80 // Default 80 km/h
                    trySend(speedLimit)
                } else {
                    trySend(80)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun logSpeedAlert(familyId: String, currentSpeedKmH: Int, speedLimitKmH: Int) {
        try {
            val alertData = hashMapOf(
                "type" to "SPEEDING",
                "currentSpeedKmH" to currentSpeedKmH,
                "speedLimitKmH" to speedLimitKmH,
                "timestamp" to System.currentTimeMillis()
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("alerts").add(alertData).await()
            Log.d("FirestoreManager", "Successfully logged speeding alert")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error logging speeding alert", e)
        }
    }

    // --- Location Tracking ---

    suspend fun updateLocation(familyId: String, lat: Double, lng: Double, speedKmH: Int = 0) {
        try {
            val data = hashMapOf(
                "lat" to lat,
                "lng" to lng,
                "speedKmH" to speedKmH,
                "timestamp" to System.currentTimeMillis()
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("location").set(data).await()
            Log.d("FirestoreManager", "Successfully updated location")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating location", e)
        }
    }

    fun getLocationFlow(familyId: String): Flow<Triple<Double, Double, Int>?> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("location")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val lat = snapshot.getDouble("lat")
                    val lng = snapshot.getDouble("lng")
                    val speed = snapshot.getLong("speedKmH")?.toInt() ?: 0
                    if (lat != null && lng != null) {
                        trySend(Triple(lat, lng, speed))
                    } else {
                        trySend(null)
                    }
                } else {
                    trySend(null)
                }
            }

        awaitClose { subscription.remove() }
    }
    
    // --- Geofencing ---
    
    data class GeofenceRule(val id: String, val lat: Double, val lng: Double, val radiusMeters: Float)

    suspend fun updateGeofences(familyId: String, geofences: List<GeofenceRule>) {
        try {
            val data = hashMapOf("geofences" to geofences.map { 
                mapOf("id" to it.id, "lat" to it.lat, "lng" to it.lng, "radiusMeters" to it.radiusMeters) 
            })
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated geofences")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating geofences", e)
        }
    }

    fun getGeofencesFlow(familyId: String): Flow<List<GeofenceRule>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val rawList = getMapList(snapshot, "geofences")
                    val rules = rawList.mapNotNull {
                        val id = it["id"] as? String
                        val lat = (it["lat"] as? Number)?.toDouble()
                        val lng = (it["lng"] as? Number)?.toDouble()
                        val radius = (it["radiusMeters"] as? Number)?.toFloat()
                        
                        if (id != null && lat != null && lng != null && radius != null) {
                            GeofenceRule(id, lat, lng, radius)
                        } else null
                    }
                    trySend(rules)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }
    
    suspend fun logGeofenceAlert(familyId: String, geofenceId: String, transitionType: String) {
        try {
            val alertData = hashMapOf(
                "geofenceId" to geofenceId,
                "transitionType" to transitionType,
                "timestamp" to System.currentTimeMillis()
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("alerts").add(alertData).await()
            Log.d("FirestoreManager", "Successfully logged geofence alert")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error logging geofence alert", e)
        }
    }

    // --- Remote Screen Streaming & Quick Screenshot ---

    suspend fun setLiveStreamActive(familyId: String, isActive: Boolean) {
        try {
            val data = hashMapOf("isLiveStreamingActive" to isActive)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated live stream status: $isActive")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating live stream status", e)
        }
    }

    suspend fun requestQuickScreenshot(familyId: String) {
        try {
            val data = hashMapOf("quickScreenshotTrigger" to System.currentTimeMillis())
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully requested quick screenshot")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error requesting quick screenshot", e)
        }
    }

    fun getLiveStreamStatusFlow(familyId: String): Flow<Boolean> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val isActive = snapshot.getBoolean("isLiveStreamingActive") ?: false
                    trySend(isActive)
                } else {
                    trySend(false)
                }
            }
        awaitClose { subscription.remove() }
    }

    fun getQuickScreenshotRequestFlow(familyId: String): Flow<Long> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val trigger = snapshot.getLong("quickScreenshotTrigger") ?: 0L
                    trySend(trigger)
                } else {
                    trySend(0L)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun uploadScreenFrame(familyId: String, base64Jpeg: String) {
        try {
            val data = hashMapOf(
                "frame" to base64Jpeg,
                "timestamp" to System.currentTimeMillis()
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("screen_stream").set(data).await()
            Log.d("FirestoreManager", "Successfully uploaded screen frame")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error uploading screen frame", e)
        }
    }

    fun getLiveStreamFrameFlow(familyId: String): Flow<Pair<String, Long>?> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("screen_stream")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val frame = snapshot.getString("frame")
                    val timestamp = snapshot.getLong("timestamp") ?: 0L
                    if (frame != null) {
                        trySend(Pair(frame, timestamp))
                    } else {
                        trySend(null)
                    }
                } else {
                    trySend(null)
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Remote Ambient Audio Check-In ---

    suspend fun requestAudioCheckIn(familyId: String) {
        try {
            val data = hashMapOf("audioCheckInTrigger" to System.currentTimeMillis())
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully requested audio check-in")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error requesting audio check-in", e)
        }
    }

    fun getAudioCheckInRequestFlow(familyId: String): Flow<Long> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val trigger = snapshot.getLong("audioCheckInTrigger") ?: 0L
                    trySend(trigger)
                } else {
                    trySend(0L)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun uploadAudioSnippet(familyId: String, base64M4a: String) {
        try {
            val data = hashMapOf(
                "audio" to base64M4a,
                "timestamp" to System.currentTimeMillis()
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("audio_checkin").set(data).await()
            Log.d("FirestoreManager", "Successfully uploaded audio snippet")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error uploading audio snippet", e)
        }
    }

    fun getAudioSnippetFlow(familyId: String): Flow<Pair<String, Long>?> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("audio_checkin")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val audio = snapshot.getString("audio")
                    val timestamp = snapshot.getLong("timestamp") ?: 0L
                    if (audio != null) {
                        trySend(Pair(audio, timestamp))
                    } else {
                        trySend(null)
                    }
                } else {
                    trySend(null)
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Device Health & Live Usage Status ---

    data class DeviceHealth(
        val batteryLevel: Int = 100,
        val isCharging: Boolean = false,
        val connectionType: String = "Wi-Fi",
        val isScreenOn: Boolean = true,
        val activeAppName: String = "",
        val lastActiveTimestamp: Long = System.currentTimeMillis()
    )

    suspend fun updateDeviceHealth(familyId: String, health: DeviceHealth) {
        try {
            val data = hashMapOf(
                "batteryLevel" to health.batteryLevel,
                "isCharging" to health.isCharging,
                "connectionType" to health.connectionType,
                "isScreenOn" to health.isScreenOn,
                "activeAppName" to health.activeAppName,
                "lastActiveTimestamp" to health.lastActiveTimestamp
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("health").set(data).await()
            Log.d("FirestoreManager", "Successfully updated device health")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating device health", e)
        }
    }

    fun getDeviceHealthFlow(familyId: String): Flow<DeviceHealth?> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("health")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val batteryLevel = snapshot.getLong("batteryLevel")?.toInt() ?: 100
                    val isCharging = snapshot.getBoolean("isCharging") ?: false
                    val connectionType = snapshot.getString("connectionType") ?: "Wi-Fi"
                    val isScreenOn = snapshot.getBoolean("isScreenOn") ?: true
                    val activeAppName = snapshot.getString("activeAppName") ?: ""
                    val lastActiveTimestamp = snapshot.getLong("lastActiveTimestamp") ?: System.currentTimeMillis()

                    trySend(DeviceHealth(batteryLevel, isCharging, connectionType, isScreenOn, activeAppName, lastActiveTimestamp))
                } else {
                    trySend(null)
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Remote Child Device Finder / Siren ---

    suspend fun requestRingChildDevice(familyId: String) {
        try {
            val data = hashMapOf(
                "ringPhoneTrigger" to System.currentTimeMillis(),
                "isRingingActive" to true
            )
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully requested remote phone ring")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error requesting phone ring", e)
        }
    }

    suspend fun stopRingChildDevice(familyId: String) {
        try {
            val data = hashMapOf("isRingingActive" to false)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully stopped remote phone ring")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error stopping phone ring", e)
        }
    }

    fun getRingPhoneTriggerFlow(familyId: String): Flow<Pair<Long, Boolean>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen to ring trigger failed", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val trigger = snapshot.getLong("ringPhoneTrigger") ?: 0L
                    val isActive = snapshot.getBoolean("isRingingActive") ?: false
                    trySend(Pair(trigger, isActive))
                } else {
                    trySend(Pair(0L, false))
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Quick Focus Timer Presets ---

    data class QuickFocusPreset(
        val isActive: Boolean = false,
        val name: String = "",
        val durationMinutes: Int = 0,
        val startTimestamp: Long = 0L,
        val expiryTimestamp: Long = 0L
    ) {
        fun isExpired(): Boolean = !isActive || System.currentTimeMillis() >= expiryTimestamp
        fun remainingMinutes(): Int {
            if (!isActive) return 0
            val remaining = (expiryTimestamp - System.currentTimeMillis()) / (60 * 1000L)
            return kotlin.math.max(0, remaining.toInt())
        }
    }

    suspend fun startQuickFocusPreset(familyId: String, name: String, durationMinutes: Int) {
        try {
            val now = System.currentTimeMillis()
            val expiry = now + (durationMinutes * 60 * 1000L)
            val data = hashMapOf(
                "quickFocusPreset" to mapOf(
                    "isActive" to true,
                    "name" to name,
                    "durationMinutes" to durationMinutes,
                    "startTimestamp" to now,
                    "expiryTimestamp" to expiry
                )
            )
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Started quick focus preset: $name ($durationMinutes mins)")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error starting quick focus preset", e)
        }
    }

    suspend fun stopQuickFocusPreset(familyId: String) {
        try {
            val data = hashMapOf(
                "quickFocusPreset" to mapOf(
                    "isActive" to false,
                    "expiryTimestamp" to 0L
                )
            )
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Stopped quick focus preset")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error stopping quick focus preset", e)
        }
    }

    fun getQuickFocusPresetFlow(familyId: String): Flow<QuickFocusPreset> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen to quick focus preset failed", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val raw = getStringAnyMap(snapshot, "quickFocusPreset")
                    if (raw != null) {
                        val isActive = raw["isActive"] as? Boolean ?: false
                        val name = raw["name"] as? String ?: ""
                        val duration = (raw["durationMinutes"] as? Number)?.toInt() ?: 0
                        val start = (raw["startTimestamp"] as? Number)?.toLong() ?: 0L
                        val expiry = (raw["expiryTimestamp"] as? Number)?.toLong() ?: 0L
                        trySend(QuickFocusPreset(isActive, name, duration, start, expiry))
                    } else {
                        trySend(QuickFocusPreset())
                    }
                } else {
                    trySend(QuickFocusPreset())
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Multi-Device Child Fleet Management ---

    data class ChildDeviceInfo(
        val deviceId: String = "",
        val deviceName: String = "",
        val manufacturer: String = "",
        val model: String = "",
        val osVersion: String = "",
        val apiLevel: Int = 0,
        val appVersion: String = "",
        val batteryLevel: Int = 100,
        val isCharging: Boolean = false,
        val networkType: String = "Wi-Fi",
        val isScreenOn: Boolean = true,
        val activeAppName: String = "",
        val lastSeenTimestamp: Long = 0L,
        val pairedAtTimestamp: Long = 0L,
        val isDeviceAdminActive: Boolean = true,
        val isAccessibilityActive: Boolean = true,
        val isLocationActive: Boolean = true,
        val countryCode: String = "",
        val countryFlag: String = ""
    ) {
        fun isOnline(): Boolean = (System.currentTimeMillis() - lastSeenTimestamp) < 120_000L
    }

    suspend fun registerOrUpdateDevice(familyId: String, device: ChildDeviceInfo) {
        if (device.deviceId.isBlank()) return
        try {
            val data = hashMapOf(
                "deviceId" to device.deviceId,
                "deviceName" to device.deviceName,
                "manufacturer" to device.manufacturer,
                "model" to device.model,
                "osVersion" to device.osVersion,
                "apiLevel" to device.apiLevel,
                "appVersion" to device.appVersion,
                "batteryLevel" to device.batteryLevel,
                "isCharging" to device.isCharging,
                "networkType" to device.networkType,
                "isScreenOn" to device.isScreenOn,
                "activeAppName" to device.activeAppName,
                "lastSeenTimestamp" to (if (device.lastSeenTimestamp > 0) device.lastSeenTimestamp else System.currentTimeMillis()),
                "pairedAtTimestamp" to (if (device.pairedAtTimestamp > 0) device.pairedAtTimestamp else System.currentTimeMillis()),
                "isDeviceAdminActive" to device.isDeviceAdminActive,
                "isAccessibilityActive" to device.isAccessibilityActive,
                "isLocationActive" to device.isLocationActive,
                "countryCode" to device.countryCode,
                "countryFlag" to device.countryFlag
            )
            rulesCollection.document(sanitizeDocId(familyId))
                .collection("devices")
                .document(device.deviceId)
                .set(data, SetOptions.merge())
                .await()
            Log.d("FirestoreManager", "Successfully registered/updated device: ${device.deviceName} (${device.deviceId})")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating device info", e)
        }
    }

    fun getConnectedDevicesFlow(familyId: String): Flow<List<ChildDeviceInfo>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .collection("devices")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to devices", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val devices = snapshot.documents.mapNotNull { doc ->
                        val devId = doc.getString("deviceId") ?: doc.id
                        val name = doc.getString("deviceName") ?: "Child Device"
                        val manufacturer = doc.getString("manufacturer") ?: ""
                        val model = doc.getString("model") ?: ""
                        val osVersion = doc.getString("osVersion") ?: ""
                        val apiLevel = doc.getLong("apiLevel")?.toInt() ?: 0
                        val appVersion = doc.getString("appVersion") ?: ""
                        val battery = doc.getLong("batteryLevel")?.toInt() ?: 100
                        val charging = doc.getBoolean("isCharging") ?: false
                        val network = doc.getString("networkType") ?: "Wi-Fi"
                        val screenOn = doc.getBoolean("isScreenOn") ?: true
                        val activeApp = doc.getString("activeAppName") ?: ""
                        val lastSeen = doc.getLong("lastSeenTimestamp") ?: 0L
                        val pairedAt = doc.getLong("pairedAtTimestamp") ?: 0L
                        val admin = doc.getBoolean("isDeviceAdminActive") ?: true
                        val access = doc.getBoolean("isAccessibilityActive") ?: true
                        val loc = doc.getBoolean("isLocationActive") ?: true
                        val cCode = doc.getString("countryCode") ?: ""
                        val cFlag = doc.getString("countryFlag") ?: ""

                        ChildDeviceInfo(
                            deviceId = devId,
                            deviceName = name,
                            manufacturer = manufacturer,
                            model = model,
                            osVersion = osVersion,
                            apiLevel = apiLevel,
                            appVersion = appVersion,
                            batteryLevel = battery,
                            isCharging = charging,
                            networkType = network,
                            isScreenOn = screenOn,
                            activeAppName = activeApp,
                            lastSeenTimestamp = lastSeen,
                            pairedAtTimestamp = pairedAt,
                            isDeviceAdminActive = admin,
                            isAccessibilityActive = access,
                            isLocationActive = loc,
                            countryCode = cCode,
                            countryFlag = cFlag
                        )
                    }
                    trySend(devices)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun updateDeviceNickname(familyId: String, deviceId: String, newName: String) {
        if (deviceId.isBlank() || newName.isBlank()) return
        try {
            val data = mapOf("deviceName" to newName.trim())
            rulesCollection.document(sanitizeDocId(familyId))
                .collection("devices")
                .document(deviceId)
                .set(data, SetOptions.merge())
                .await()
            Log.d("FirestoreManager", "Successfully renamed device $deviceId to $newName")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error renaming device", e)
        }
    }

    suspend fun unlinkDevice(familyId: String, deviceId: String) {
        if (deviceId.isBlank()) return
        try {
            rulesCollection.document(sanitizeDocId(familyId))
                .collection("devices")
                .document(deviceId)
                .delete()
                .await()
            Log.d("FirestoreManager", "Successfully unlinked device $deviceId")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error unlinking device", e)
        }
    }

    fun isDeviceLinkedFlow(familyId: String, deviceId: String): Flow<Boolean> = callbackFlow {
        if (familyId.isBlank() || deviceId.isBlank()) {
            trySend(false)
            close()
            return@callbackFlow
        }
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .collection("devices")
            .document(deviceId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to device link status", error)
                    return@addSnapshotListener
                }
                val isLinked = snapshot != null && snapshot.exists()
                trySend(isLinked)
            }
        awaitClose { subscription.remove() }
    }

    // --- Remote Parent Device Commands (Revoke Admin, Pause/Resume Supervision, Release) ---

    data class DeviceCommand(
        val commandId: String = "",
        val commandType: String = "", // "REVOKE_ADMIN", "PAUSE_MONITORING", "RESUME_MONITORING", "UNLINK_AND_RESET"
        val timestamp: Long = 0L,
        val targetDeviceId: String = "",
        val isExecuted: Boolean = false
    )

    suspend fun sendDeviceCommand(familyId: String, deviceId: String, commandType: String) {
        if (familyId.isBlank() || deviceId.isBlank()) return
        try {
            val cmdId = java.util.UUID.randomUUID().toString()
            val data = mapOf(
                "commandId" to cmdId,
                "commandType" to commandType,
                "timestamp" to System.currentTimeMillis(),
                "targetDeviceId" to deviceId,
                "isExecuted" to false
            )
            rulesCollection.document(sanitizeDocId(familyId))
                .collection("device_commands")
                .document(cmdId)
                .set(data)
                .await()
            Log.d("FirestoreManager", "Successfully sent remote command $commandType to device $deviceId")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error sending device command", e)
        }
    }

    fun getDeviceCommandsFlow(familyId: String, deviceId: String): Flow<List<DeviceCommand>> = callbackFlow {
        if (familyId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .collection("device_commands")
            .whereEqualTo("targetDeviceId", deviceId)
            .whereEqualTo("isExecuted", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to device commands", error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { it.toObject(DeviceCommand::class.java) } ?: emptyList()
                trySend(list)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun markCommandExecuted(familyId: String, commandId: String) {
        if (familyId.isBlank() || commandId.isBlank()) return
        try {
            rulesCollection.document(sanitizeDocId(familyId))
                .collection("device_commands")
                .document(commandId)
                .update("isExecuted", true)
                .await()
            Log.d("FirestoreManager", "Marked command $commandId as executed")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error marking command executed", e)
        }
    }

    suspend fun updateDeviceAdminStatus(familyId: String, deviceId: String, isActive: Boolean) {
        if (familyId.isBlank() || deviceId.isBlank()) return
        try {
            val data = mapOf("isDeviceAdminActive" to isActive)
            rulesCollection.document(sanitizeDocId(familyId))
                .collection("devices")
                .document(deviceId)
                .set(data, SetOptions.merge())
                .await()
            Log.d("FirestoreManager", "Updated device admin status to $isActive for $deviceId")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating device admin status", e)
        }
    }

    // --- 6-Digit Pairing Codes for Safe Device Onboarding ---

    data class PairingCodeInfo(
        val code: String = "",
        val parentEmail: String = "",
        val expiresAt: Long = 0L,
        val isClaimed: Boolean = false
    ) {
        fun isExpired(): Boolean = expiresAt > 0L && System.currentTimeMillis() > expiresAt
        fun remainingSeconds(): Long = if (expiresAt > 0L) ((expiresAt - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L) else Long.MAX_VALUE
    }

    sealed class PairingClaimResult {
        data class Success(val parentEmail: String) : PairingClaimResult()
        object InvalidCode : PairingClaimResult()
        object Expired : PairingClaimResult()
        object AlreadyClaimed : PairingClaimResult()
        data class Error(val message: String) : PairingClaimResult()
    }

    suspend fun generatePairingCode(parentEmail: String, forceRegenerate: Boolean = false): String? {
        if (parentEmail.isBlank()) return null
        val cleanEmail = parentEmail.trim().lowercase()

        // 1. If not forcing regeneration, reuse existing active code if already generated
        if (!forceRegenerate) {
            try {
                val existingDoc = rulesCollection.document(sanitizeDocId(cleanEmail)).get().await()
                if (existingDoc.exists()) {
                    val existingCode = existingDoc.getString("activePairingCode") ?: ""
                    if (existingCode.length == 6) {
                        try {
                            pairingCodesCollection.document(existingCode).set(
                                hashMapOf(
                                    "code" to existingCode,
                                    "parentEmail" to cleanEmail,
                                    "familyId" to cleanEmail,
                                    "createdAt" to (existingDoc.getLong("pairingCodeCreatedAt") ?: System.currentTimeMillis()),
                                    "expiresAt" to 0L,
                                    "isClaimed" to false
                                ),
                                SetOptions.merge()
                            ).await()
                        } catch (e: Exception) {
                            Log.w("FirestoreManager", "Ensuring pairingCodesCollection document", e)
                        }
                        Log.d("FirestoreManager", "Reusing existing persistent pairing code $existingCode for $cleanEmail")
                        return existingCode
                    }
                }
            } catch (e: Exception) {
                Log.w("FirestoreManager", "Could not check existing pairing code", e)
            }
        }

        // 2. Generate new 6-digit random code
        val randomCode = (100000..999999).random().toString()
        val now = System.currentTimeMillis()

        return try {
            val codeData = hashMapOf(
                "code" to randomCode,
                "parentEmail" to cleanEmail,
                "familyId" to cleanEmail,
                "createdAt" to now,
                "expiresAt" to 0L, // 0L means permanent / no expiry
                "isClaimed" to false,
                "lastClaimedAt" to 0L
            )

            pairingCodesCollection.document(randomCode).set(codeData).await()

            try {
                rulesCollection.document(sanitizeDocId(cleanEmail)).set(
                    mapOf(
                        "activePairingCode" to randomCode,
                        "pairingCodeCreatedAt" to now,
                        "pairingCodeExpiresAt" to 0L
                    ),
                    SetOptions.merge()
                ).await()
            } catch (e: Exception) {
                Log.w("FirestoreManager", "Secondary write to family_rules activePairingCode skipped", e)
            }

            Log.d("FirestoreManager", "Successfully generated persistent pairing code $randomCode for $cleanEmail")
            randomCode
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error generating pairing code in Firestore, returning valid generated code", e)
            randomCode
        }
    }

    fun getActivePairingCodeFlow(parentEmail: String): Flow<PairingCodeInfo?> = callbackFlow {
        if (parentEmail.isBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val cleanEmail = parentEmail.trim().lowercase()
        val subscription = rulesCollection.document(sanitizeDocId(cleanEmail))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to active pairing code", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val code = snapshot.getString("activePairingCode") ?: ""
                    val expiresAt = snapshot.getLong("pairingCodeExpiresAt") ?: 0L
                    // 0L means permanent; or if expiresAt > 0L, verify current time
                    if (code.isNotBlank() && (expiresAt == 0L || System.currentTimeMillis() < expiresAt)) {
                        trySend(PairingCodeInfo(code = code, parentEmail = cleanEmail, expiresAt = expiresAt))
                    } else {
                        trySend(null)
                    }
                } else {
                    trySend(null)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun verifyAndClaimPairingCode(code: String, device: ChildDeviceInfo): PairingClaimResult {
        val cleanCode = code.trim().filter { it.isDigit() }
        if (cleanCode.length != 6) return PairingClaimResult.InvalidCode

        // Ensure anonymous auth if child is unauthenticated
        try {
            if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser == null) {
                com.google.firebase.auth.FirebaseAuth.getInstance().signInAnonymously().await()
            }
        } catch (e: Exception) {
            Log.w("FirestoreManager", "Anonymous auth failed or not enabled", e)
        }

        return try {
            val doc = pairingCodesCollection.document(cleanCode).get().await()
            if (!doc.exists()) {
                return PairingClaimResult.InvalidCode
            }

            val expiresAt = doc.getLong("expiresAt") ?: 0L
            if (expiresAt > 0L && System.currentTimeMillis() > expiresAt) {
                return PairingClaimResult.Expired
            }

            val parentEmail = doc.getString("parentEmail") ?: ""
            if (parentEmail.isBlank()) {
                return PairingClaimResult.InvalidCode
            }

            // Update pairing document tracking without locking out other children
            try {
                pairingCodesCollection.document(cleanCode).set(
                    mapOf(
                        "lastClaimedByDeviceId" to device.deviceId,
                        "lastClaimedAt" to System.currentTimeMillis()
                    ),
                    SetOptions.merge()
                ).await()
            } catch (e: Exception) {
                Log.w("FirestoreManager", "Failed to update pairingCodesCollection tracking", e)
            }

            // Keep activePairingCode visible to parent on dashboard permanently!
            try {
                registerOrUpdateDevice(parentEmail, device)
            } catch (e: Exception) {
                Log.w("FirestoreManager", "Failed to register device in rulesCollection", e)
            }

            Log.d("FirestoreManager", "Pairing code $cleanCode successfully claimed by ${device.deviceId} for parent $parentEmail")
            PairingClaimResult.Success(parentEmail)
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error claiming pairing code", e)
            PairingClaimResult.Error(e.localizedMessage ?: "Network or database error during pairing.")
        }
    }

    // --- Bonus Screen Time Rewards ("Chores for Minutes") ---

    data class ChoreTask(
        val id: String = "",
        val title: String = "",
        val bonusMinutes: Int = 15,
        val isCompletedByChild: Boolean = false,
        val isApprovedByParent: Boolean = false
    )

    suspend fun addChoreTask(familyId: String, title: String, bonusMinutes: Int) {
        try {
            val docRef = rulesCollection.document(sanitizeDocId(familyId)).collection("chores").document()
            val choreData = hashMapOf(
                "id" to docRef.id,
                "title" to title,
                "bonusMinutes" to bonusMinutes,
                "isCompletedByChild" to false,
                "isApprovedByParent" to false
            )
            docRef.set(choreData).await()
            Log.d("FirestoreManager", "Successfully added chore task: $title")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding chore task", e)
        }
    }

    suspend fun updateChoreStatus(familyId: String, taskId: String, isCompleted: Boolean, isApproved: Boolean) {
        try {
            val updates = hashMapOf<String, Any>(
                "isCompletedByChild" to isCompleted,
                "isApprovedByParent" to isApproved
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("chores").document(taskId).update(updates).await()
            Log.d("FirestoreManager", "Successfully updated chore task status: $taskId")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating chore task status", e)
        }
    }

    fun getChoreTasksFlow(familyId: String): Flow<List<ChoreTask>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("chores")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val chores = snapshot.documents.mapNotNull { doc ->
                        val id = doc.id
                        val title = doc.getString("title") ?: ""
                        val bonus = doc.getLong("bonusMinutes")?.toInt() ?: 15
                        val completed = doc.getBoolean("isCompletedByChild") ?: false
                        val approved = doc.getBoolean("isApprovedByParent") ?: false
                        if (title.isNotBlank()) ChoreTask(id, title, bonus, completed, approved) else null
                    }
                    trySend(chores)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Trusted Contacts & Call Blocker ---

    data class ContactItem(val name: String = "", val number: String = "", val isBlocked: Boolean = false)

    suspend fun updateContactsList(familyId: String, contacts: List<ContactItem>) {
        try {
            val data = hashMapOf("contacts" to contacts.map { mapOf("name" to it.name, "number" to it.number) })
            rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("contacts").set(data).await()
            Log.d("FirestoreManager", "Successfully updated contacts list")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating contacts list", e)
        }
    }

    suspend fun updateBlockedContacts(familyId: String, blockedNumbers: List<String>) {
        try {
            val data = hashMapOf("blockedNumbers" to blockedNumbers)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated blocked numbers")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating blocked numbers", e)
        }
    }

    fun getContactsFlow(familyId: String): Flow<List<ContactItem>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("device").document("contacts")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val rawList = getMapList(snapshot, "contacts")
                    val contacts = rawList.mapNotNull {
                        val name = it["name"] as? String ?: ""
                        val number = it["number"] as? String ?: ""
                        if (name.isNotBlank() || number.isNotBlank()) ContactItem(name, number) else null
                    }
                    trySend(contacts)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    fun getBlockedContactsFlow(familyId: String): Flow<List<String>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val numbers = getStringList(snapshot, "blockedNumbers")
                    trySend(numbers)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Digital Wellbeing Badges & Streak Rewards ---

    data class WellbeingStreak(
        val underLimitStreakDays: Int = 0,
        val bedtimeStreakDays: Int = 0,
        val earnedBadges: List<String> = emptyList()
    )

    suspend fun updateWellbeingStreak(familyId: String, streak: WellbeingStreak) {
        try {
            val data = hashMapOf(
                "underLimitStreakDays" to streak.underLimitStreakDays,
                "bedtimeStreakDays" to streak.bedtimeStreakDays,
                "earnedBadges" to streak.earnedBadges
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("wellbeing").document("streak").set(data).await()
            Log.d("FirestoreManager", "Successfully updated wellbeing streak")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating wellbeing streak", e)
        }
    }

    fun getWellbeingStreakFlow(familyId: String): Flow<WellbeingStreak> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("wellbeing").document("streak")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val underLimit = snapshot.getLong("underLimitStreakDays")?.toInt() ?: 0
                    val bedtime = snapshot.getLong("bedtimeStreakDays")?.toInt() ?: 0
                    val badges = getStringList(snapshot, "earnedBadges")
                    trySend(WellbeingStreak(underLimit, bedtime, badges))
                } else {
                    trySend(WellbeingStreak())
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Anti-Bullying & Harassment Protection ---

    data class BullyingAlert(
        val sender: String = "",
        val messageSnippet: String = "",
        val category: String = "",
        val severity: String = "MEDIUM",
        val timestamp: Long = System.currentTimeMillis()
    )

    suspend fun updateBullyingSensitivity(familyId: String, sensitivity: String) {
        try {
            val data = hashMapOf("bullyingSensitivity" to sensitivity)
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated bullying sensitivity")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating bullying sensitivity", e)
        }
    }

    fun getBullyingSensitivityFlow(familyId: String): Flow<String> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val sensitivity = snapshot.getString("bullyingSensitivity") ?: "BALANCED"
                    trySend(sensitivity)
                } else {
                    trySend("BALANCED")
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun logBullyingAlert(familyId: String, alert: BullyingAlert) {
        try {
            val alertData = hashMapOf(
                "type" to "BULLYING",
                "sender" to alert.sender,
                "messageSnippet" to alert.messageSnippet,
                "category" to alert.category,
                "severity" to alert.severity,
                "timestamp" to alert.timestamp
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("alerts").add(alertData).await()
            Log.d("FirestoreManager", "Successfully logged bullying alert")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error logging bullying alert", e)
        }
    }

    fun getBullyingAlertsFlow(familyId: String): Flow<List<BullyingAlert>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("alerts")
            .whereEqualTo("type", "BULLYING")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val alerts = snapshot.documents.mapNotNull { doc ->
                        val sender = doc.getString("sender") ?: ""
                        val snippet = doc.getString("messageSnippet") ?: ""
                        val category = doc.getString("category") ?: ""
                        val severity = doc.getString("severity") ?: "MEDIUM"
                        val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                        if (snippet.isNotBlank()) BullyingAlert(sender, snippet, category, severity, timestamp) else null
                    }
                    trySend(alerts.sortedByDescending { it.timestamp })
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Web Category Filter Policy ---

    data class WebCategoryPolicy(
        val blockAdult: Boolean = true,
        val blockAge18Plus: Boolean = true,
        val blockGambling: Boolean = true,
        val blockSocialMedia: Boolean = false,
        val blockGaming: Boolean = false
    )

    suspend fun updateWebCategoryPolicy(familyId: String, policy: WebCategoryPolicy) {
        try {
            val data = mapOf(
                "blockAdultWeb" to policy.blockAdult,
                "blockAge18PlusWeb" to policy.blockAge18Plus,
                "blockGamblingWeb" to policy.blockGambling,
                "blockSocialMediaWeb" to policy.blockSocialMedia,
                "blockGamingWeb" to policy.blockGaming
            )
            rulesCollection.document(sanitizeDocId(familyId)).set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated web category policy")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating web category policy", e)
        }
    }

    fun getWebCategoryPolicyFlow(familyId: String): Flow<WebCategoryPolicy> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to web category policy", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val adult = snapshot.getBoolean("blockAdultWeb") ?: true
                    val age18Plus = snapshot.getBoolean("blockAge18PlusWeb") ?: true
                    val gambling = snapshot.getBoolean("blockGamblingWeb") ?: true
                    val social = snapshot.getBoolean("blockSocialMediaWeb") ?: false
                    val gaming = snapshot.getBoolean("blockGamingWeb") ?: false
                    trySend(WebCategoryPolicy(adult, age18Plus, gambling, social, gaming))
                } else {
                    trySend(WebCategoryPolicy())
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Geofence Safe Zones & Transition Logs ---

    suspend fun saveSafeZone(familyId: String, zone: SafeZoneDataService.SafeZone) {
        try {
            val zoneId = if (zone.id.isBlank()) rulesCollection.document(sanitizeDocId(familyId)).collection("safe_zones").document().id else zone.id
            val data = hashMapOf(
                "id" to zoneId,
                "name" to zone.name,
                "latitude" to zone.latitude,
                "longitude" to zone.longitude,
                "radiusMeters" to zone.radiusMeters,
                "iconType" to zone.iconType
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("safe_zones").document(zoneId).set(data).await()
            Log.d("FirestoreManager", "Successfully saved safe zone: ${zone.name}")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error saving safe zone", e)
        }
    }

    suspend fun deleteSafeZone(familyId: String, zoneId: String) {
        try {
            rulesCollection.document(sanitizeDocId(familyId)).collection("safe_zones").document(zoneId).delete().await()
            Log.d("FirestoreManager", "Successfully deleted safe zone: $zoneId")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting safe zone", e)
        }
    }

    fun getSafeZonesFlow(familyId: String): Flow<List<SafeZoneDataService.SafeZone>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("safe_zones")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to safe zones", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val zones = snapshot.documents.mapNotNull { doc ->
                        val id = doc.getString("id") ?: doc.id
                        val name = doc.getString("name") ?: "Safe Zone"
                        val lat = doc.getDouble("latitude") ?: 0.0
                        val lng = doc.getDouble("longitude") ?: 0.0
                        val radius = doc.getDouble("radiusMeters")?.toFloat() ?: 200f
                        val icon = doc.getString("iconType") ?: "SCHOOL"
                        SafeZoneDataService.SafeZone(id, name, lat, lng, radius, icon)
                    }
                    trySend(zones)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun logGeofenceTransition(familyId: String, zoneName: String, transitionType: String, deviceId: String) {
        try {
            val data = hashMapOf(
                "zoneName" to zoneName,
                "transitionType" to transitionType,
                "timestamp" to System.currentTimeMillis(),
                "deviceId" to deviceId
            )
            rulesCollection.document(sanitizeDocId(familyId)).collection("geofence_events").add(data).await()
            Log.d("FirestoreManager", "Successfully logged geofence event: $zoneName ($transitionType)")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error logging geofence event", e)
        }
    }

    fun getGeofenceEventsFlow(familyId: String): Flow<List<SafeZoneDataService.GeofenceTransitionEvent>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("geofence_events")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(25)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to geofence events", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val events = snapshot.documents.mapNotNull { doc ->
                        val zone = doc.getString("zoneName") ?: return@mapNotNull null
                        val type = doc.getString("transitionType") ?: "ARRIVED"
                        val time = doc.getLong("timestamp") ?: 0L
                        val devId = doc.getString("deviceId") ?: ""
                        SafeZoneDataService.GeofenceTransitionEvent(doc.id, zone, type, time, devId)
                    }
                    trySend(events)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Screen Time Extension Requests & Auto-Approve Policy ---

    suspend fun updateExtensionAutoApprovePolicy(
        familyId: String,
        policy: TimeExtensionService.ExtensionAutoApprovePolicy
    ) {
        try {
            val safeId = sanitizeDocId(familyId)
            val data = hashMapOf(
                "isEnabled" to policy.isEnabled,
                "maxMinutesPerRequest" to policy.maxMinutesPerRequest,
                "maxAutoApprovalsPerDay" to policy.maxAutoApprovalsPerDay,
                "allowedReasons" to policy.allowedReasons,
                "allowedAppPackages" to policy.allowedAppPackages,
                "allowedCategories" to policy.allowedCategories,
                "allowDailyLimitExtensions" to policy.allowDailyLimitExtensions,
                "allowAppExtensions" to policy.allowAppExtensions,
                "allowCategoryExtensions" to policy.allowCategoryExtensions,
                "blockDuringBedtime" to policy.blockDuringBedtime
            )
            // Mirror into device/auto_approve_policy so paired child devices can read it reliably
            rulesCollection.document(safeId).collection("device").document("auto_approve_policy")
                .set(data, SetOptions.merge()).await()
            Log.d("FirestoreManager", "Successfully updated extension auto-approve policy")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating extension auto-approve policy", e)
        }
    }

    fun getExtensionAutoApprovePolicyFlow(familyId: String): Flow<TimeExtensionService.ExtensionAutoApprovePolicy> = callbackFlow {
        val safeId = sanitizeDocId(familyId)
        val subscription = rulesCollection.document(safeId)
            .collection("device").document("auto_approve_policy")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to extension auto-approve policy", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(parseAutoApprovePolicy(snapshot))
                } else {
                    trySend(TimeExtensionService.ExtensionAutoApprovePolicy())
                }
            }
        awaitClose { subscription.remove() }
    }

    private fun parseAutoApprovePolicy(doc: com.google.firebase.firestore.DocumentSnapshot): TimeExtensionService.ExtensionAutoApprovePolicy {
        return TimeExtensionService.ExtensionAutoApprovePolicy(
            isEnabled = doc.getBoolean("isEnabled") ?: false,
            maxMinutesPerRequest = doc.getLong("maxMinutesPerRequest")?.toInt() ?: 15,
            maxAutoApprovalsPerDay = doc.getLong("maxAutoApprovalsPerDay")?.toInt() ?: 2,
            allowedReasons = if (doc.contains("allowedReasons")) getStringList(doc, "allowedReasons") else listOf("Homework", "Study", "School", "Family Call", "Emergency"),
            allowedAppPackages = getStringList(doc, "allowedAppPackages"),
            allowedCategories = if (doc.contains("allowedCategories")) getStringList(doc, "allowedCategories") else listOf("Education"),
            allowDailyLimitExtensions = doc.getBoolean("allowDailyLimitExtensions") ?: true,
            allowAppExtensions = doc.getBoolean("allowAppExtensions") ?: true,
            allowCategoryExtensions = doc.getBoolean("allowCategoryExtensions") ?: true,
            blockDuringBedtime = doc.getBoolean("blockDuringBedtime") ?: true
        )
    }

    private fun parseExtensionRequest(doc: com.google.firebase.firestore.DocumentSnapshot): TimeExtensionService.ExtensionRequest {
        return TimeExtensionService.ExtensionRequest(
            id = doc.getString("id") ?: doc.id,
            requestedMinutes = doc.getLong("requestedMinutes")?.toInt() ?: 15,
            reason = doc.getString("reason") ?: "Study & Homework",
            timestamp = doc.getLong("timestamp") ?: 0L,
            status = doc.getString("status") ?: TimeExtensionService.STATUS_PENDING,
            deviceId = doc.getString("deviceId") ?: "",
            deviceName = doc.getString("deviceName") ?: "Child Device",
            scope = doc.getString("scope") ?: TimeExtensionService.SCOPE_DAILY_LIMIT,
            targetPackage = doc.getString("targetPackage") ?: "",
            targetAppName = doc.getString("targetAppName") ?: "",
            targetCategory = doc.getString("targetCategory") ?: "",
            autoApproved = doc.getBoolean("autoApproved") ?: false,
            autoApprovalNote = doc.getString("autoApprovalNote") ?: "",
            appliedToLimit = doc.getBoolean("appliedToLimit") ?: false
        )
    }

    suspend fun requestTimeExtension(
        familyId: String,
        minutes: Int,
        reason: String,
        deviceId: String,
        deviceName: String,
        scope: String = TimeExtensionService.SCOPE_DAILY_LIMIT,
        targetPackage: String = "",
        targetAppName: String = "",
        targetCategory: String = "",
        isBedtimeActive: Boolean = false
    ): TimeExtensionService.ExtensionRequest? {
        return try {
            val safeId = sanitizeDocId(familyId)
            val docRef = rulesCollection.document(safeId).collection("time_requests").document()
            val now = System.currentTimeMillis()
            val baseRequest = TimeExtensionService.ExtensionRequest(
                id = docRef.id,
                requestedMinutes = minutes,
                reason = reason.trim(),
                timestamp = now,
                status = TimeExtensionService.STATUS_PENDING,
                deviceId = deviceId,
                deviceName = deviceName,
                scope = scope,
                targetPackage = targetPackage,
                targetAppName = targetAppName,
                targetCategory = targetCategory
            )

            // Evaluate Parent's Auto-Review & Approve Policy
            val policySnap = runCatching {
                rulesCollection.document(safeId).collection("device").document("auto_approve_policy").get().await()
            }.getOrNull()
            val policy = if (policySnap != null && policySnap.exists()) {
                parseAutoApprovePolicy(policySnap)
            } else {
                TimeExtensionService.ExtensionAutoApprovePolicy()
            }

            val autoApprovedToday = if (policy.isEnabled) {
                val cal = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                    set(java.util.Calendar.MINUTE, 0)
                    set(java.util.Calendar.SECOND, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }
                val startOfDay = cal.timeInMillis
                runCatching {
                    rulesCollection.document(safeId).collection("time_requests")
                        .whereEqualTo("status", TimeExtensionService.STATUS_AUTO_APPROVED)
                        .get().await()
                        .documents
                        .count { (it.getLong("timestamp") ?: 0L) >= startOfDay }
                }.getOrDefault(0)
            } else 0

            val decision = TimeExtensionService.evaluateAutoApproval(
                request = baseRequest,
                policy = policy,
                autoApprovedCountToday = autoApprovedToday,
                isBedtimeActive = isBedtimeActive
            )

            val finalStatus = if (decision.shouldAutoApprove) {
                TimeExtensionService.STATUS_AUTO_APPROVED
            } else {
                TimeExtensionService.STATUS_PENDING
            }

            val finalRequest = baseRequest.copy(
                status = finalStatus,
                autoApproved = decision.shouldAutoApprove,
                autoApprovalNote = decision.explanation,
                appliedToLimit = false
            )

            val data = hashMapOf(
                "id" to finalRequest.id,
                "requestedMinutes" to finalRequest.requestedMinutes,
                "reason" to finalRequest.reason,
                "timestamp" to finalRequest.timestamp,
                "status" to finalRequest.status,
                "deviceId" to finalRequest.deviceId,
                "deviceName" to finalRequest.deviceName,
                "scope" to finalRequest.scope,
                "targetPackage" to finalRequest.targetPackage,
                "targetAppName" to finalRequest.targetAppName,
                "targetCategory" to finalRequest.targetCategory,
                "autoApproved" to finalRequest.autoApproved,
                "autoApprovalNote" to finalRequest.autoApprovalNote,
                "appliedToLimit" to finalRequest.appliedToLimit
            )
            docRef.set(data).await()

            if (decision.shouldAutoApprove) {
                // Attempt direct limit update if authorized; Parent Dashboard also reconciles if needed
                applyExtensionLimitIncrease(safeId, finalRequest)
            }

            Log.d("FirestoreManager", "Sent time extension request -> ${finalRequest.status}")
            finalRequest
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error requesting time extension", e)
            null
        }
    }

    fun getTimeExtensionRequestsFlow(familyId: String): Flow<List<TimeExtensionService.ExtensionRequest>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("time_requests")
            .whereEqualTo("status", TimeExtensionService.STATUS_PENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to time requests", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val requests = snapshot.documents
                        .map { parseExtensionRequest(it) }
                        .sortedByDescending { it.timestamp }
                    trySend(requests)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    fun getRecentTimeExtensionRequestsFlow(familyId: String): Flow<List<TimeExtensionService.ExtensionRequest>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId)).collection("time_requests")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(25)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to recent time requests", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.documents.map { parseExtensionRequest(it) })
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun applyExtensionLimitIncrease(
        familyId: String,
        request: TimeExtensionService.ExtensionRequest
    ): Boolean {
        return try {
            val safeId = sanitizeDocId(familyId)
            val rulesDoc = rulesCollection.document(safeId).get().await()
            when (request.scope) {
                TimeExtensionService.SCOPE_APP_LIMIT -> {
                    if (request.targetPackage.isNotBlank()) {
                        val currentAppLimits = getIntMap(rulesDoc, "appTimeLimits").toMutableMap()
                        val baseMins = currentAppLimits[request.targetPackage] ?: 30
                        currentAppLimits[request.targetPackage] = (baseMins + request.requestedMinutes).coerceAtMost(480)
                        updateAppTimeLimits(safeId, currentAppLimits)
                    }
                }
                TimeExtensionService.SCOPE_CATEGORY_LIMIT -> {
                    if (request.targetCategory.isNotBlank()) {
                        val currentCatLimits = getIntMap(rulesDoc, "categoryTimeLimits").toMutableMap()
                        val baseMins = currentCatLimits[request.targetCategory] ?: 60
                        currentCatLimits[request.targetCategory] = (baseMins + request.requestedMinutes).coerceAtMost(480)
                        updateCategoryTimeLimits(safeId, currentCatLimits)
                    }
                }
                else -> {
                    val currentDaily = (rulesDoc.get("dailyLimitMinutes") as? Number)?.toInt() ?: 120
                    updateDailyLimit(safeId, (currentDaily + request.requestedMinutes).coerceAtMost(720))
                }
            }
            if (request.id.isNotBlank()) {
                rulesCollection.document(safeId).collection("time_requests").document(request.id)
                    .update(mapOf("appliedToLimit" to true)).await()
            }
            true
        } catch (e: Exception) {
            Log.w("FirestoreManager", "Could not apply extension limit directly yet: ${e.message}")
            false
        }
    }

    suspend fun reviewTimeExtension(
        familyId: String,
        requestId: String,
        minutes: Int,
        isApproved: Boolean,
        request: TimeExtensionService.ExtensionRequest? = null
    ) {
        try {
            val safeId = sanitizeDocId(familyId)
            val status = if (isApproved) TimeExtensionService.STATUS_APPROVED else TimeExtensionService.STATUS_DENIED
            rulesCollection.document(safeId).collection("time_requests").document(requestId)
                .update(mapOf("status" to status)).await()

            if (isApproved) {
                val targetReq = request ?: runCatching {
                    val doc = rulesCollection.document(safeId).collection("time_requests").document(requestId).get().await()
                    if (doc.exists()) parseExtensionRequest(doc) else null
                }.getOrNull() ?: TimeExtensionService.ExtensionRequest(
                    id = requestId,
                    requestedMinutes = minutes,
                    scope = TimeExtensionService.SCOPE_DAILY_LIMIT
                )
                applyExtensionLimitIncrease(safeId, targetReq)
            }
            Log.d("FirestoreManager", "Successfully reviewed time extension -> $status")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error reviewing time extension", e)
        }
    }

    // --- Parent <-> Child Real-Time Family Chat ---

    data class FamilyMessage(
        val id: String = "",
        val senderRole: String = "CHILD", // "CHILD" or "PARENT"
        val senderName: String = "",
        val text: String = "",
        val category: String = "CHAT", // "CHAT", "CHECK_IN", "SYSTEM"
        val timestamp: Long = 0L,
        val isUrgent: Boolean = false
    )

    suspend fun sendFamilyMessage(
        familyId: String,
        senderRole: String,
        senderName: String,
        text: String,
        category: String = "CHAT",
        isUrgent: Boolean = false
    ) {
        val cleanText = text.trim()
        if (cleanText.isBlank()) return
        try {
            val safeId = sanitizeDocId(familyId)
            val docRef = rulesCollection.document(safeId).collection("family_messages").document()
            val data = hashMapOf(
                "id" to docRef.id,
                "senderRole" to senderRole,
                "senderName" to senderName.ifBlank { if (senderRole == "PARENT") "Parent" else "Child" },
                "text" to cleanText.take(500),
                "category" to category,
                "timestamp" to System.currentTimeMillis(),
                "isUrgent" to isUrgent
            )
            docRef.set(data).await()
            Log.d("FirestoreManager", "Sent family chat message ($senderRole)")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error sending family message", e)
        }
    }

    fun getFamilyMessagesFlow(familyId: String): Flow<List<FamilyMessage>> = callbackFlow {
        val subscription = rulesCollection.document(sanitizeDocId(familyId))
            .collection("family_messages")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.ASCENDING)
            .limitToLast(60)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to family messages", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val messages = snapshot.documents.mapNotNull { doc ->
                        val msgText = doc.getString("text") ?: return@mapNotNull null
                        FamilyMessage(
                            id = doc.getString("id") ?: doc.id,
                            senderRole = doc.getString("senderRole") ?: "CHILD",
                            senderName = doc.getString("senderName") ?: "Family",
                            text = msgText,
                            category = doc.getString("category") ?: "CHAT",
                            timestamp = doc.getLong("timestamp") ?: 0L,
                            isUrgent = doc.getBoolean("isUrgent") ?: false
                        )
                    }
                    trySend(messages)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { subscription.remove() }
    }
}