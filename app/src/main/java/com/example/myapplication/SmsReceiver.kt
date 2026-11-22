package com.example.myapplication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    private val firestoreManager = FirestoreManager()
    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            val familyId = PrefsManager.getFamilyId(context) ?: return

            for (message in messages) {
                val sender = message.displayOriginatingAddress ?: "Unknown"
                val body = message.displayMessageBody ?: ""

                Log.d("SmsReceiver", "New SMS received and logged securely")

                scope.launch {
                    firestoreManager.logSms(familyId, sender, body, isIncoming = true)

                    val sensitivity = PrefsManager.getBullyingSensitivity(context)
                    val outcome = BullyingDetectionEngine.evaluateMessageAsync(context, sender, body, sensitivity)
                    if (outcome.isReportable) {
                        Log.w("SmsReceiver", "Bullying detected in SMS: ${outcome.category}")
                        firestoreManager.logBullyingAlert(
                            familyId,
                            FirestoreManager.BullyingAlert(
                                sender = sender,
                                messageSnippet = body.take(100),
                                category = outcome.category,
                                severity = outcome.severity
                            )
                        )
                    }
                }
            }
        }
    }
}