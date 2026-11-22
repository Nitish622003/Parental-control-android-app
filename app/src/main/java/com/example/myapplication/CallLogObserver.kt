package com.example.myapplication

import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.os.Handler
import android.provider.CallLog
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CallLogObserver(
    private val context: Context,
    handler: Handler
) : ContentObserver(handler) {

    private val firestoreManager = FirestoreManager()
    private val scope = CoroutineScope(Dispatchers.IO)
    private var lastCallLogTimestamp: Long = System.currentTimeMillis()

    override fun onChange(selfChange: Boolean) {
        super.onChange(selfChange)

        val familyId = PrefsManager.getFamilyId(context) ?: return

        try {
            val cursor: Cursor? = context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.DURATION, CallLog.Calls.TYPE, CallLog.Calls.DATE),
                "${CallLog.Calls.DATE} > ?",
                arrayOf(lastCallLogTimestamp.toString()),
                "${CallLog.Calls.DATE} DESC"
            )

            cursor?.use {
                if (it.moveToFirst()) {
                    val numberIndex = it.getColumnIndex(CallLog.Calls.NUMBER)
                    val durationIndex = it.getColumnIndex(CallLog.Calls.DURATION)
                    val typeIndex = it.getColumnIndex(CallLog.Calls.TYPE)
                    val dateIndex = it.getColumnIndex(CallLog.Calls.DATE)

                    if (numberIndex != -1 && durationIndex != -1 && typeIndex != -1 && dateIndex != -1) {
                        val number = it.getString(numberIndex) ?: "Unknown"
                        val duration = it.getLong(durationIndex)
                        val typeCode = it.getInt(typeIndex)
                        val callDate = it.getLong(dateIndex)

                        lastCallLogTimestamp = callDate

                        val callType = when (typeCode) {
                            CallLog.Calls.INCOMING_TYPE -> "INCOMING"
                            CallLog.Calls.OUTGOING_TYPE -> "OUTGOING"
                            CallLog.Calls.MISSED_TYPE -> "MISSED"
                            else -> "OTHER"
                        }

                        val maskedNumber = SecurityUtils.maskPhoneNumber(number)
                        Log.d("CallLogObserver", "New call logged: $maskedNumber ($callType, ${duration}s)")

                        scope.launch {
                            firestoreManager.logCall(familyId, number, duration, callType)
                        }
                    }
                }
            }
        } catch (e: SecurityException) {
            Log.e("CallLogObserver", "Call log permission missing", e)
        } catch (e: Exception) {
            Log.e("CallLogObserver", "Error reading call log", e)
        }
    }
}