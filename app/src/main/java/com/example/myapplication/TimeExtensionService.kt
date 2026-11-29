package com.example.myapplication

import java.util.Locale

/**
 * Microservice: TimeExtensionService
 *
 * Models and pure policy evaluator for child screen time extension requests
 * (Daily Phone Time, App-Specific Limits, and Category/Section Limits)
 * plus Parent Auto-Review & Approval rules.
 */
object TimeExtensionService {

    const val SCOPE_DAILY_LIMIT = "DAILY_LIMIT"
    const val SCOPE_APP_LIMIT = "APP_LIMIT"
    const val SCOPE_CATEGORY_LIMIT = "CATEGORY_LIMIT"

    const val STATUS_PENDING = "PENDING"
    const val STATUS_APPROVED = "APPROVED"
    const val STATUS_AUTO_APPROVED = "AUTO_APPROVED"
    const val STATUS_DENIED = "DENIED"

    data class ExtensionRequest(
        val id: String = "",
        val requestedMinutes: Int = 15,
        val reason: String = "Homework & Study",
        val timestamp: Long = 0L,
        val status: String = STATUS_PENDING, // "PENDING", "APPROVED", "AUTO_APPROVED", "DENIED"
        val deviceId: String = "",
        val deviceName: String = "",
        val scope: String = SCOPE_DAILY_LIMIT, // DAILY_LIMIT, APP_LIMIT, CATEGORY_LIMIT
        val targetPackage: String = "",
        val targetAppName: String = "",
        val targetCategory: String = "",
        val autoApproved: Boolean = false,
        val autoApprovalNote: String = "",
        val appliedToLimit: Boolean = false
    ) {
        fun targetDisplayLabel(): String = when (scope) {
            SCOPE_APP_LIMIT -> targetAppName.ifBlank { targetPackage.ifBlank { "Specific App" } }
            SCOPE_CATEGORY_LIMIT -> targetCategory.ifBlank { "Section Limit" }
            else -> "Daily Phone Time"
        }
    }

    data class ExtensionAutoApprovePolicy(
        val isEnabled: Boolean = false,
        val maxMinutesPerRequest: Int = 15,
        val maxAutoApprovalsPerDay: Int = 2,
        val allowedReasons: List<String> = listOf("Homework", "Study", "School", "Family Call", "Emergency"),
        val allowedAppPackages: List<String> = emptyList(), // Empty = any app allowed if allowAppExtensions = true
        val allowedCategories: List<String> = listOf("Education"),
        val allowDailyLimitExtensions: Boolean = true,
        val allowAppExtensions: Boolean = true,
        val allowCategoryExtensions: Boolean = true,
        val blockDuringBedtime: Boolean = true
    )

    data class AutoApprovalDecision(
        val shouldAutoApprove: Boolean,
        val explanation: String
    )

    /**
     * Pure deterministic evaluator checking whether a child's extension request qualifies
     * for hands-free automatic approval under the parent's ExtensionAutoApprovePolicy.
     */
    fun evaluateAutoApproval(
        request: ExtensionRequest,
        policy: ExtensionAutoApprovePolicy,
        autoApprovedCountToday: Int,
        isBedtimeActive: Boolean
    ): AutoApprovalDecision {
        if (!policy.isEnabled) {
            return AutoApprovalDecision(false, "Auto-approval disabled by parent")
        }
        if (policy.blockDuringBedtime && isBedtimeActive) {
            return AutoApprovalDecision(false, "Bedtime active; requires manual parent review")
        }
        if (autoApprovedCountToday >= policy.maxAutoApprovalsPerDay) {
            return AutoApprovalDecision(false, "Daily auto-approval cap (${policy.maxAutoApprovalsPerDay}) reached")
        }
        if (request.requestedMinutes <= 0 || request.requestedMinutes > policy.maxMinutesPerRequest) {
            return AutoApprovalDecision(false, "Requested +${request.requestedMinutes}m exceeds auto-approve cap (${policy.maxMinutesPerRequest}m)")
        }

        val cleanReason = request.reason.trim().lowercase(Locale.ROOT)
        if (cleanReason.isBlank()) {
            return AutoApprovalDecision(false, "A reason is required for automatic approval")
        }
        if (policy.allowedReasons.isNotEmpty()) {
            val matchedReason = policy.allowedReasons.firstOrNull { keyword ->
                val cleanKw = keyword.trim().lowercase(Locale.ROOT)
                cleanKw.isNotBlank() && cleanReason.contains(cleanKw)
            }
            if (matchedReason == null) {
                return AutoApprovalDecision(false, "Reason does not match parent pre-approved keywords")
            }
        }

        when (request.scope) {
            SCOPE_DAILY_LIMIT -> {
                if (!policy.allowDailyLimitExtensions) {
                    return AutoApprovalDecision(false, "Daily phone limit extensions require manual review")
                }
            }
            SCOPE_APP_LIMIT -> {
                if (!policy.allowAppExtensions) {
                    return AutoApprovalDecision(false, "App-specific extensions require manual review")
                }
                if (policy.allowedAppPackages.isNotEmpty() && !policy.allowedAppPackages.contains(request.targetPackage)) {
                    return AutoApprovalDecision(false, "${request.targetDisplayLabel()} is not pre-approved for auto-extension")
                }
            }
            SCOPE_CATEGORY_LIMIT -> {
                if (!policy.allowCategoryExtensions) {
                    return AutoApprovalDecision(false, "Section extensions require manual review")
                }
                if (policy.allowedCategories.isNotEmpty() &&
                    policy.allowedCategories.none { it.equals(request.targetCategory, ignoreCase = true) }
                ) {
                    return AutoApprovalDecision(false, "Section '${request.targetCategory}' requires manual review")
                }
            }
        }

        return AutoApprovalDecision(
            shouldAutoApprove = true,
            explanation = "Auto-approved +${request.requestedMinutes}m for ${request.targetDisplayLabel()}"
        )
    }
}
