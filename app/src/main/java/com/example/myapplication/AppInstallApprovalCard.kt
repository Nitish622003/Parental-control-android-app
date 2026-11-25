package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.myapplication.ui.theme.*
import com.example.myapplication.ui.theme.LocalGlassTokens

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
                glassTintAlpha = 0.15f,
                glassBorderColor = BrandAmber,
                glassBorderAlpha = 0.35f
            )
        } else if (alert.actionTaken == "BLOCKED") {
            tokens.copy(
                glassTintColor = BrandRose,
                glassTintAlpha = 0.15f,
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
            .glassCard(statusTokens, cornerRadius = 16.dp)
            .innerHighlight(cornerRadius = 16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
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
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = alert.appName.ifBlank { alert.packageName },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isInstall) "Newly Installed by Child" else "Uninstalled by Child",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (alert.actionTaken) {
                        "BLOCKED" -> BrandRoseContainer
                        "ALLOWED" -> BrandEmeraldContainer
                        else -> BrandAmberContainer
                    }
                ) {
                    Text(
                        text = alert.actionTaken,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (alert.actionTaken) {
                            "BLOCKED" -> BrandOnRoseContainer
                            "ALLOWED" -> BrandOnEmeraldContainer
                            else -> BrandOnAmberContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (isPending && isInstall) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onAllow,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Allow App", style = MaterialTheme.typography.labelSmall)
                    }

                    Button(
                        onClick = onBlock,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandRose),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Icon(Icons.Rounded.Block, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Block Instantly", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
        }
    }
}
