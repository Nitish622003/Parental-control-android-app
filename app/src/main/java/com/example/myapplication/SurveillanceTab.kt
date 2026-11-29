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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.OptionPillRow
import com.example.myapplication.ui.components.SegmentedTabBar
import com.example.myapplication.ui.components.StatusPillBadge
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
    var subTab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        SegmentedTabBar(
            tabs = listOf("Live Tools", "Alerts & Logs"),
            selectedIndex = subTab,
            onTabSelected = { subTab = it },
            badgeCounts = if (bullyingAlertsList.isNotEmpty()) mapOf(1 to bullyingAlertsList.size) else emptyMap()
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (subTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
            ) {
                // Live Screen Stream Card
                item {
                    GuardianCard {
                        GuardianSectionHeader(
                            title = "Screen View & Stream",
                            subtitle = "Capture snapshot or stream child display",
                            icon = Icons.Rounded.Videocam,
                            trailing = if (isLiveStreamingActive) {
                                {
                                    StatusPillBadge(
                                        text = "LIVE",
                                        containerColor = BrandRose,
                                        contentColor = Color.White,
                                        leadingDotColor = Color.White
                                    )
                                }
                            } else null
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CompactOutlinedButton(
                                text = "Snapshot",
                                icon = Icons.Rounded.CameraAlt,
                                onClick = {
                                    if (isPro) scope.launch { firestoreManager.requestQuickScreenshot(email) }
                                    else onRequestPro("Live Screen Snapshot")
                                },
                                modifier = Modifier.weight(1f)
                            )

                            CompactActionButton(
                                text = if (isLiveStreamingActive) "Stop Feed" else "Live Stream",
                                icon = if (isLiveStreamingActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                containerColor = if (isLiveStreamingActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                contentColor = if (isLiveStreamingActive) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary,
                                onClick = {
                                    if (isPro) {
                                        val nextState = !isLiveStreamingActive
                                        scope.launch { firestoreManager.setLiveStreamActive(email, nextState) }
                                    } else {
                                        onRequestPro("Real-time Screen Streaming")
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (liveScreenFrame != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            val (base64Frame, timestamp) = liveScreenFrame
                            val secondsAgo = ((System.currentTimeMillis() - timestamp) / 1000).coerceAtLeast(0)

                            val decodedBitmap = remember(base64Frame) {
                                try {
                                    val bytes = Base64.decode(base64Frame, Base64.DEFAULT)
                                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                } catch (_: Exception) {
                                    null
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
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
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp)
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

                // Ambient Audio Check-In Card
                item {
                    var isAudioRequesting by remember { mutableStateOf(false) }

                    GuardianCard {
                        GuardianSectionHeader(
                            title = "Ambient Audio Check-In",
                            subtitle = "Record a 10-second ambient clip from child mic",
                            icon = Icons.Rounded.Mic,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            iconContainerColor = MaterialTheme.colorScheme.secondaryContainer
                        )

                        Spacer(modifier = Modifier.height(14.dp))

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
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                        ) {
                            if (isAudioRequesting) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                            } else {
                                Icon(Icons.Rounded.Hearing, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Record 10s Audio Clip", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        if (audioSnippet != null) {
                            Spacer(modifier = Modifier.height(12.dp))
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
                                    Spacer(modifier = Modifier.width(10.dp))
                                    CompactActionButton(
                                        text = if (isAudioPlaying) "Playing" else "Play",
                                        icon = if (isAudioPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        containerColor = BrandEmerald,
                                        contentColor = Color.White,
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
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Remote Child Device Finder / Siren Card
                item {
                    var isRingingDevice by remember { mutableStateOf(false) }

                    GuardianCard {
                        GuardianSectionHeader(
                            title = "Find Device / Remote Siren",
                            subtitle = "Play full-volume alert siren even on Silent mode",
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            iconTint = BrandAmber,
                            iconContainerColor = BrandAmberContainer,
                            trailing = if (isRingingDevice) {
                                {
                                    StatusPillBadge(
                                        text = "RINGING",
                                        containerColor = BrandRoseContainer,
                                        contentColor = BrandOnRoseContainer
                                    )
                                }
                            } else null
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CompactActionButton(
                                text = "Ring Siren",
                                icon = Icons.Rounded.RingVolume,
                                enabled = !isRingingDevice,
                                containerColor = BrandAmber,
                                contentColor = Color.White,
                                onClick = {
                                    isRingingDevice = true
                                    scope.launch { firestoreManager.requestRingChildDevice(email) }
                                },
                                modifier = Modifier.weight(1f)
                            )

                            if (isRingingDevice) {
                                CompactOutlinedButton(
                                    text = "Stop Ringing",
                                    icon = Icons.AutoMirrored.Rounded.VolumeOff,
                                    onClick = {
                                        isRingingDevice = false
                                        scope.launch { firestoreManager.stopRingChildDevice(email) }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
            ) {
                // Anti-Bullying Watchdog Card
                item {
                    var currentSensitivity by remember(bullyingSensitivity) { mutableStateOf(bullyingSensitivity) }

                    GuardianCard {
                        GuardianSectionHeader(
                            title = "Cyberbullying Watchdog",
                            subtitle = "AI text analysis flags threats & harassment",
                            icon = Icons.Rounded.GppMaybe,
                            iconTint = BrandRose,
                            iconContainerColor = BrandRoseContainer,
                            trailing = {
                                StatusPillBadge(
                                    text = "${bullyingAlertsList.size} Alerts",
                                    containerColor = if (bullyingAlertsList.isNotEmpty()) BrandRoseContainer else BrandEmeraldContainer,
                                    contentColor = if (bullyingAlertsList.isNotEmpty()) BrandOnRoseContainer else BrandOnEmeraldContainer
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OptionPillRow(
                            options = listOf(
                                "STRICT" to "Strict",
                                "BALANCED" to "Balanced",
                                "SEVERE_ONLY" to "Severe"
                            ),
                            selectedValue = currentSensitivity,
                            onSelect = { mode ->
                                currentSensitivity = mode
                                scope.launch { firestoreManager.updateBullyingSensitivity(email, mode) }
                            }
                        )

                        if (bullyingAlertsList.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                bullyingAlertsList.take(4).forEach { alert ->
                                    Surface(
                                        color = if (alert.severity == "HIGH") BrandRoseContainer else MaterialTheme.colorScheme.surfaceContainer,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "From: ${alert.sender}",
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (alert.severity == "HIGH") BrandOnRoseContainer else MaterialTheme.colorScheme.onSurface,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = dateFormat.format(Date(alert.timestamp)),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.outline,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("\"${alert.messageSnippet}\"", style = MaterialTheme.typography.bodySmall)
                                            Spacer(modifier = Modifier.height(4.dp))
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
                    GuardianCard {
                        GuardianSectionHeader(
                            title = "Calls & SMS Logs",
                            subtitle = "Audit incoming/outgoing calls and messages",
                            icon = Icons.Rounded.Phone
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("Recent Calls (${callLogs.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))

                        if (callLogs.isEmpty()) {
                            Text("No recent calls logged from child device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                callLogs.take(4).forEach { call ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = when (call.type.lowercase()) {
                                                "incoming" -> Icons.AutoMirrored.Rounded.CallReceived
                                                "outgoing" -> Icons.AutoMirrored.Rounded.CallMade
                                                else -> Icons.AutoMirrored.Rounded.CallMissed
                                            },
                                            contentDescription = null,
                                            tint = if (call.type.lowercase() == "missed") BrandRose else BrandEmerald,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = call.number,
                                                fontWeight = FontWeight.SemiBold,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${call.type} • ${call.durationSec}s",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = dateFormat.format(Date(call.timestamp)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Text("Recent SMS Messages (${smsLogs.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))

                        if (smsLogs.isEmpty()) {
                            Text("No recent text messages logged from child device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                smsLogs.take(4).forEach { sms ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = sms.sender,
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = dateFormat.format(Date(sms.timestamp)),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.outline,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(sms.body, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
