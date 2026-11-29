package com.example.myapplication

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.GuardianCard
import com.example.myapplication.ui.components.GuardianSectionHeader
import com.example.myapplication.ui.components.StatusPillBadge
import com.example.myapplication.ui.theme.*

/**
 * Micro-component: WebCategoryFilterCard
 *
 * Provides 1-tap toggles for category-based web filtering (Adult, Gambling, Social Media, Gaming)
 * powered by on-device zero-cost WebCategoryFilterEngine.
 */
@Composable
fun WebCategoryFilterCard(
    policy: FirestoreManager.WebCategoryPolicy,
    onPolicyChange: (FirestoreManager.WebCategoryPolicy) -> Unit,
    modifier: Modifier = Modifier
) {
    GuardianCard(modifier = modifier) {
        GuardianSectionHeader(
            title = "Web Category Filters",
            subtitle = "Automated on-device URL blocking",
            icon = Icons.Rounded.FilterAlt,
            trailing = {
                StatusPillBadge(
                    text = "On-Device",
                    containerColor = BrandEmeraldContainer,
                    contentColor = BrandOnEmeraldContainer
                )
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        CategoryToggleRow(
            label = "Adult & Explicit Content",
            description = "Blocks pornography, adult forums, and explicit search results.",
            isChecked = policy.blockAdult,
            onCheckedChange = { onPolicyChange(policy.copy(blockAdult = it)) }
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )

        CategoryToggleRow(
            label = "18+ Age-Restricted Sites",
            description = "Blocks non-NSFW 18+ sites (alcohol, vaping, weapons, 18+ dating & chat).",
            isChecked = policy.blockAge18Plus,
            onCheckedChange = { onPolicyChange(policy.copy(blockAge18Plus = it)) }
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )

        CategoryToggleRow(
            label = "Gambling & Betting Sites",
            description = "Blocks online casinos, sports betting, lottery, and slots.",
            isChecked = policy.blockGambling,
            onCheckedChange = { onPolicyChange(policy.copy(blockGambling = it)) }
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )

        CategoryToggleRow(
            label = "Social Media in Browser",
            description = "Blocks web access to Instagram, TikTok, Reddit, and X.",
            isChecked = policy.blockSocialMedia,
            onCheckedChange = { onPolicyChange(policy.copy(blockSocialMedia = it)) }
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )

        CategoryToggleRow(
            label = "Web Games & Distractions",
            description = "Blocks browser mini-games (Poki, CrazyGames, Krunker).",
            isChecked = policy.blockGaming,
            onCheckedChange = { onPolicyChange(policy.copy(blockGaming = it)) }
        )
    }
}

@Composable
private fun CategoryToggleRow(
    label: String,
    description: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
