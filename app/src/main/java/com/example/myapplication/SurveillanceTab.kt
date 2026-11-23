package com.example.myapplication

import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SurveillanceTab(
    isPro: Boolean,
    email: String,
    isLiveStreamingActive: Boolean,
    liveScreenFrame: Pair<String, Long>?,
    audioSnippet: Pair<String, Long>?,
    isAudioPlaying: Boolean,
    onAudioPlayChanged: (Boolean) -> Unit,
    smsLogs: List<FirestoreManager.SmsLogEntry>,
    callLogs: List<FirestoreManager.CallLogEntry>,
    bullyingSensitivity: String,
    bullyingAlertsList: List<FirestoreManager.BullyingAlert>,
    onRequestPro: (String) -> Unit,
    firestoreManager: FirestoreManager,
    scope: CoroutineScope
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
    ) {
        // Live Screen Stream Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Videocam, contentDescription = null, tint = BrandIndigo, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Screen View & Stream", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        if (isLiveStreamingActive) {
                            Surface(shape = RoundedCornerShape(10.dp), color = BrandRose) {
                                Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color.White))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("LIVE", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Capture a real-time snapshot or stream child phone display",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (isPro) scope.launch { firestoreManager.requestQuickScreenshot(email) }
                                else onRequestPro("Live Screen Snapshot")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Snapshot", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall)
                        }

                        Button(
                            onClick = {
                                if (isPro) {
                                    val nextState = !isLiveStreamingActive
                                    scope.launch { firestoreManager.setLiveStreamActive(email, nextState) }
                                } else {
                                    onRequestPro("Real-time Screen Streaming")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLiveStreamingActive) BrandRose else BrandIndigo
                            ),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Icon(if (isLiveStreamingActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isLiveStreamingActive) "Stop Feed" else "Live Stream", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    if (liveScreenFrame != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        val (base64Frame, timestamp) = liveScreenFrame
                        val secondsAgo = ((System.currentTimeMillis() - timestamp) / 1000).coerceAtLeast(0)

                        val decodedBitmap = remember(base64Frame) {
                            try {
                                val bytes = Base64.decode(base64Frame, Base64.DEFAULT)
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            } catch (e: Exception) {
                                null
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().height(220.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (decodedBitmap != null) {
                                    Image(
                                        bitmap = decodedBitmap.asImageBitmap(),
                                        contentDescription = "Child Screen Frame",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                                    ) {
                                        Text(
                                            text = "${secondsAgo}s ago",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                } else {
                                    Text("Waiting for screen frame...", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Ambient Audio Check-In Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = BrandCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ambient Audio Check-In", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Record a 10-second ambient audio clip from the child microphone", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(12.dp))

                    var isAudioRequesting by remember { mutableStateOf(false) }

                    Button(
                        onClick = {
                            if (isPro) {
                                isAudioRequesting = true
                                scope.launch {
                                    firestoreManager.requestAudioCheckIn(email)
                                    isAudioRequesting = false
                                }
                            } else {
                                onRequestPro("Ambient Audio Recording")
                            }
                        },
                        enabled = !isAudioRequesting,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandCyan),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        if (isAudioRequesting) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                        } else {
                            Icon(Icons.Rounded.Hearing, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Record 10s Audio Clip", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    if (audioSnippet != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val (base64M4a, timestamp) = audioSnippet
                        val minsAgo = ((System.currentTimeMillis() - timestamp) / (1000 * 60)).coerceAtLeast(0)

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Audio Recording Ready", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                    Text("Captured $minsAgo mins ago", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Button(
                                    onClick = {
                                        try {
                                            val bytes = Base64.decode(base64M4a, Base64.DEFAULT)
                                            val tempFile = java.io.File(context.cacheDir, "play_checkin.m4a")
                                            tempFile.writeBytes(bytes)

                                            val player = android.media.MediaPlayer()
                                            player.setDataSource(tempFile.absolutePath)
                                            player.prepare()
                                            player.start()
                                            onAudioPlayChanged(true)
                                            player.setOnCompletionListener {
                                                onAudioPlayChanged(false)
                                                player.release()
                                            }
                                        } catch (e: Exception) {
                                            Log.e("ParentDashboard", "Error playing audio", e)
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald)
                                ) {
                                    Icon(if (isAudioPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isAudioPlaying) "Playing" else "Play", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Remote Child Device Finder / Siren Card
        item {
            var isRingingDevice by remember { mutableStateOf(false) }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = BrandAmber, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Find Device / Remote Siren", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }

                        if (isRingingDevice) {
                            Surface(shape = RoundedCornerShape(8.dp), color = BrandRose.copy(alpha = 0.15f)) {
                                Text(
                                    "RINGING",
                                    color = BrandRose,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Play a full-volume alert siren on the child's phone even if set to Silent or Vibrate mode.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                isRingingDevice = true
                                scope.launch {
                                    firestoreManager.requestRingChildDevice(email)
                                }
                            },
                            enabled = !isRingingDevice,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandAmber),
                            modifier = Modifier.weight(1f).height(42.dp)
                        ) {
                            Icon(Icons.Rounded.RingVolume, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ring Full Volume", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall)
                        }

                        if (isRingingDevice) {
                            OutlinedButton(
                                onClick = {
                                    isRingingDevice = false
                                    scope.launch {
                                        firestoreManager.stopRingChildDevice(email)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Stop Ringing", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Anti-Bullying Watchdog Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.GppMaybe, contentDescription = null, tint = BrandRose, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cyberbullying Watchdog", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (bullyingAlertsList.isNotEmpty()) BrandRoseContainer else BrandEmeraldContainer
                        ) {
                            Text(
                                text = "${bullyingAlertsList.size} Alerts",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (bullyingAlertsList.isNotEmpty()) BrandOnRoseContainer else BrandOnEmeraldContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("AI analysis checks texts to intercept targeted threats & harassment", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(10.dp))

                    var currentSensitivity by remember(bullyingSensitivity) { mutableStateOf(bullyingSensitivity) }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf("STRICT" to "Strict", "BALANCED" to "Balanced", "SEVERE_ONLY" to "Severe Only").forEach { (mode, label) ->
                            FilterChip(
                                selected = currentSensitivity == mode,
                                onClick = {
                                    currentSensitivity = mode
                                    scope.launch { firestoreManager.updateBullyingSensitivity(email, mode) }
                                },
                                label = { Text(label, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    if (bullyingAlertsList.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        bullyingAlertsList.take(4).forEach { alert ->
                            Surface(
                                color = if (alert.severity == "HIGH") BrandRoseContainer else MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("From: ${alert.sender}", fontWeight = FontWeight.Bold, color = if (alert.severity == "HIGH") BrandOnRoseContainer else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall)
                                        Text(dateFormat.format(Date(alert.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("\"${alert.messageSnippet}\"", style = MaterialTheme.typography.bodySmall)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(alert.category, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = BrandRose)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Call & SMS Logs Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Phone, contentDescription = null, tint = BrandIndigo, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Calls & SMS Telephony Logs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Audit incoming and outgoing phone calls and text messages", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Recent Calls (${callLogs.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))

                    if (callLogs.isEmpty()) {
                        Text("No recent calls logged from child device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        callLogs.take(3).forEach { call ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (call.type.lowercase()) {
                                            "incoming" -> Icons.AutoMirrored.Rounded.CallReceived
                                            "outgoing" -> Icons.AutoMirrored.Rounded.CallMade
                                            else -> Icons.AutoMirrored.Rounded.CallMissed
                                        },
                                        contentDescription = null,
                                        tint = if (call.type.lowercase() == "missed") BrandRose else BrandEmerald,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(call.number, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                        Text("${call.type} • ${call.durationSec}s", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                    }
                                }
                                Text(dateFormat.format(Date(call.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Recent SMS Messages (${smsLogs.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))

                    if (smsLogs.isEmpty()) {
                        Text("No recent text messages logged from child device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        smsLogs.take(3).forEach { sms ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(sms.sender, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                        Text(dateFormat.format(Date(sms.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(sms.body, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
