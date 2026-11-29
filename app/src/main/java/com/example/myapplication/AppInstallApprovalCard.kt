package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.StatusPillBadge
import com.example.myapplication.ui.theme.*

/**
 * Micro-component: AppInstallApprovalCard
 *
 * Dedicated UI card alerting parents when a child installs or uninstalls an application.
 * Allows instant 1-tap "Allow" or "Block" action without navigating deep into rules.
 */
@Composable
fun AppInstallApprovalCard(
    alert: FirestoreManager.AppInstallAlert,
    onAllow: () -> Unit,
    onBlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPending = alert.actionTaken == "PENDING"
    val isInstall = alert.isInstall

    val tokens = LocalGlassTokens.current
    val statusTokens = remember(tokens, isPending, isInstall, alert.actionTaken) {
        if (isPending && isInstall) {
            tokens.copy(
                glassTintColor = BrandAmber,
                glassTintAlpha = 0.14f,
                glassBorderColor = BrandAmber,
                glassBorderAlpha = 0.35f
            )
        } else if (alert.actionTaken == "BLOCKED") {
            tokens.copy(
                glassTintColor = BrandRose,
                glassTintAlpha = 0.14f,
                glassBorderColor = BrandRose,
                glassBorderAlpha = 0.35f
            )
        } else {
            tokens
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .glassCard(statusTokens, cornerRadius = 18.dp)
            .innerHighlight(cornerRadius = 18.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isInstall) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Icon(
                        imageVector = if (isInstall) Icons.Rounded.DownloadForOffline else Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = if (isInstall) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = alert.appName.ifBlank { alert.packageName },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isInstall) "Newly Installed by Child" else "Uninstalled by Child",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                StatusPillBadge(
                    text = alert.actionTaken,
                    containerColor = when (alert.actionTaken) {
                        "BLOCKED" -> BrandRoseContainer
                        "ALLOWED" -> BrandEmeraldContainer
                        else -> BrandAmberContainer
                    },
                    contentColor = when (alert.actionTaken) {
                        "BLOCKED" -> BrandOnRoseContainer
                        "ALLOWED" -> BrandOnEmeraldContainer
                        else -> BrandOnAmberContainer
                    }
                )
            }

            if (isPending && isInstall) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactOutlinedButton(
                        text = "Allow App",
                        icon = Icons.Rounded.Check,
                        onClick = onAllow,
                        modifier = Modifier.weight(1f)
                    )

                    CompactActionButton(
                        text = "Block App",
                        icon = Icons.Rounded.Block,
                        containerColor = BrandRose,
                        contentColor = Color.White,
                        onClick = onBlock,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
