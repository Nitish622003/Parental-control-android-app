package com.example.myapplication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.EmptyStatePanel
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.StatusPillBadge
import com.example.myapplication.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Shared real-time Family Chat UI used by both Child Companion Hub and Parent Dashboard.
 */
@Composable
fun FamilyChatPanel(
    messages: List<FirestoreManager.FamilyMessage>,
    viewerRole: String, // "CHILD" or "PARENT"
    quickChips: List<String>,
    onSendMessage: (text: String, isUrgent: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var draftMessage by remember { mutableStateOf("") }
    var isUrgent by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GuardianCard {
            GuardianSectionHeader(
                title = "Family Chat",
                subtitle = if (viewerRole == "CHILD") "Direct messages with your parent" else "Direct messages with your child",
                icon = Icons.Rounded.Forum,
                trailing = {
                    StatusPillBadge(
                        text = "${messages.size}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (messages.isEmpty()) {
                EmptyStatePanel(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    title = "No Messages Yet",
                    subtitle = if (viewerRole == "CHILD") {
                        "Send a quick note to let your parent know where you are or why you need extra time."
                    } else {
                        "Send a quick check-in message or respond to your child's updates here."
                    }
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    messages.takeLast(20).forEach { msg ->
                        val isMine = msg.senderRole.equals(viewerRole, ignoreCase = true)
                        val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp))
                        val bubbleColor = when {
                            msg.isUrgent -> BrandRoseContainer
                            isMine -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                        val contentColor = when {
                            msg.isUrgent -> BrandOnRoseContainer
                            isMine -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isMine) 16.dp else 4.dp,
                                    bottomEnd = if (isMine) 4.dp else 16.dp
                                ),
                                color = bubbleColor,
                                border = if (msg.isUrgent) BorderStroke(1.dp, BrandRose.copy(alpha = 0.5f)) else null,
                                modifier = Modifier.widthIn(max = 270.dp)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (msg.isUrgent) {
                                            Icon(
                                                imageVector = Icons.Rounded.PriorityHigh,
                                                contentDescription = null,
                                                tint = BrandRose,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        } else if (msg.category == "CHECK_IN") {
                                            Icon(
                                                imageVector = Icons.Rounded.VerifiedUser,
                                                contentDescription = null,
                                                tint = BrandEmerald,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = if (isMine) "You" else msg.senderName.ifBlank { msg.senderRole },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = contentColor.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = timeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = contentColor.copy(alpha = 0.65f),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = contentColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick tap message chips (scrollable row, safe on 360dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickChips.forEach { preset ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSendMessage(preset, false)
                            }
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isUrgent) BrandRose else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (isUrgent) BrandRose else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { isUrgent = !isUrgent }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationImportant,
                            contentDescription = "Mark Urgent",
                            tint = if (isUrgent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = draftMessage,
                    onValueChange = { draftMessage = it },
                    placeholder = {
                        Text(
                            if (isUrgent) "Urgent message..." else "Type a message...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = CircleShape,
                    color = if (draftMessage.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = draftMessage.isNotBlank()) {
                            onSendMessage(draftMessage.trim(), isUrgent)
                            draftMessage = ""
                            isUrgent = false
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send",
                            tint = if (draftMessage.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
