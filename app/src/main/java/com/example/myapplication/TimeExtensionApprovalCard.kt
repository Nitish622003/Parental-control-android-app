package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.StatusPillBadge

/**
 * Micro-component: TimeExtensionApprovalCard
 *
 * Prompts parents when a child requests a screen-time extension for Daily Phone Time,
 * a specific App, or a Category/Section. Allows instant approval or denial.
 */
@Composable
fun TimeExtensionApprovalCard(
    request: TimeExtensionService.ExtensionRequest,
    onApprove: () -> Unit,
    onDeny: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scopeBadgeText = when (request.scope) {
        TimeExtensionService.SCOPE_APP_LIMIT -> "App: ${request.targetDisplayLabel()}"
        TimeExtensionService.SCOPE_CATEGORY_LIMIT -> "Section: ${request.targetDisplayLabel()}"
        else -> "Daily Phone Time"
    }

    GuardianCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreTime,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "+${request.requestedMinutes} Minutes Requested",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${request.deviceName.ifBlank { "Child Device" }} • $scopeBadgeText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            StatusPillBadge(
                text = "+${request.requestedMinutes}m",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.FormatQuote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "\"${request.reason}\"",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CompactOutlinedButton(
                text = "Deny",
                onClick = onDeny,
                modifier = Modifier.weight(1f)
            )

            CompactActionButton(
                text = "Grant +${request.requestedMinutes}m",
                icon = Icons.Rounded.Check,
                onClick = onApprove,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
