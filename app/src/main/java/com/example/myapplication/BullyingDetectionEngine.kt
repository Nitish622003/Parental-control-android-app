package com.example.myapplication

object BullyingDetectionEngine {

    enum class EvaluationResult {
        SAFE_BANTER,         // Casual teasing with laughter/softeners (lol, haha, 😂)
        MILD_INSULT,         // Isolated mild word
        TARGETED_BULLYING,   // Severe attack phrase ("go die", "nobody likes you")
        PERSISTENT_HARASSMENT // Repeated hostile messages from same sender
    }

    data class AnalysisOutcome(
        val isReportable: Boolean,
        val resultType: EvaluationResult,
        val category: String,
        val severity: String, // "HIGH", "MEDIUM", "LOW"
        val detectedPhrase: String
    )

    // Banter softeners that indicate casual friendly teasing
    private val banterSofteners = listOf(
        "lol", "lmao", "haha", "hahaha", "jk", "just kidding", "rofl", "lmfao",
        "😂", "🤣", "😭", "😜", "🤪", "😁"
    )

    // Severe targeted attack phrases (Non-negotiable threats)
    private val severeThreatPhrases = listOf(
        "go die", "kill yourself", "nobody likes you", "nobody wants you",
        "everyone hates you", "i will hurt you", "you should die", "kys",
        "get lost forever", "jump off", "hope you die"
    )

    // General insult keywords
    private val insultKeywords = listOf(
        "loser", "ugly", "idiot", "stupid", "dumb", "hate you", "shut up",
        "freak", "fat", "disgusting", "useless", "trash", "terrible", "weirdo"
    )

    // Message frequency counter per sender (Sender -> List of timestamps)
    private val senderHistory = mutableMapOf<String, MutableList<Long>>()

    fun evaluateMessage(
        sender: String,
        messageText: String,
        sensitivityMode: String = "BALANCED" // "STRICT", "BALANCED", "SEVERE_ONLY"
    ): AnalysisOutcome {
        val lowerText = messageText.lowercase().trim()

        // 1. Check for Severe Targeted Attack Phrases (Always Reportable)
        for (threat in severeThreatPhrases) {
            if (lowerText.contains(threat)) {
                recordSenderHistory(sender)
                return AnalysisOutcome(
                    isReportable = true,
                    resultType = EvaluationResult.TARGETED_BULLYING,
                    category = "Severe Threat / Targeted Attack",
                    severity = "HIGH",
                    detectedPhrase = threat
                )
            }
        }

        // 2. Check for Insults
        val matchedInsult = insultKeywords.find { lowerText.contains(it) }

        if (matchedInsult != null) {
            val hasBanterSoftener = banterSofteners.any { lowerText.contains(it) }

            // Check repeat offender frequency
            val recentCount = recordSenderHistory(sender)

            if (recentCount >= 3) {
                // Sender sent 3+ insults within 10 minutes -> Persistent Harassment
                return AnalysisOutcome(
                    isReportable = true,
                    resultType = EvaluationResult.PERSISTENT_HARASSMENT,
                    category = "Persistent Targeted Harassment",
                    severity = "HIGH",
                    detectedPhrase = "$matchedInsult ($recentCount messages in 10m)"
                )
            }

            if (hasBanterSoftener) {
                // Playful banter detected with laughter marker
                return if (sensitivityMode == "STRICT") {
                    AnalysisOutcome(
                        isReportable = true,
                        resultType = EvaluationResult.MILD_INSULT,
                        category = "Cyberbullying / Teasing",
                        severity = "LOW",
                        detectedPhrase = matchedInsult
                    )
                } else {
                    AnalysisOutcome(
                        isReportable = false,
                        resultType = EvaluationResult.SAFE_BANTER,
                        category = "Casual Banter",
                        severity = "NONE",
                        detectedPhrase = matchedInsult
                    )
                }
            } else {
                // Isolated insult without laughter markers
                val isReport = sensitivityMode != "SEVERE_ONLY"
                val severityLevel = if (sensitivityMode == "STRICT") "HIGH" else "MEDIUM"

                return AnalysisOutcome(
                    isReportable = isReport,
                    resultType = EvaluationResult.MILD_INSULT,
                    category = "Cyberbullying / Insult",
                    severity = severityLevel,
                    detectedPhrase = matchedInsult
                )
            }
        }

        // 3. On-Device Neural NLP Classification (detects nuanced slang, sarcasm, and indirect threats)
        val neuralResult = OnDeviceToxicTextClassifier.evaluateSemanticValenceMatrix(messageText, sensitivityMode)
        if (neuralResult.isToxic) {
            recordSenderHistory(sender)
            val resultType = when (neuralResult.category) {
                OnDeviceToxicTextClassifier.ToxicCategory.THREAT -> EvaluationResult.TARGETED_BULLYING
                OnDeviceToxicTextClassifier.ToxicCategory.HARASSMENT -> EvaluationResult.PERSISTENT_HARASSMENT
                else -> EvaluationResult.MILD_INSULT
            }
            return AnalysisOutcome(
                isReportable = true,
                resultType = resultType,
                category = "Neural: ${neuralResult.category.name.replace("_", " ")}",
                severity = neuralResult.severity,
                detectedPhrase = neuralResult.detectedNuance
            )
        }

        return AnalysisOutcome(
            isReportable = false,
            resultType = EvaluationResult.SAFE_BANTER,
            category = "Clean",
            severity = "NONE",
            detectedPhrase = ""
        )
    }

    /**
     * Coroutine-based full neural evaluation with optional TFLite model inference.
     */
    suspend fun evaluateMessageAsync(
        context: android.content.Context?,
        sender: String,
        messageText: String,
        sensitivityMode: String = "BALANCED"
    ): AnalysisOutcome {
        val syncOutcome = evaluateMessage(sender, messageText, sensitivityMode)
        if (syncOutcome.isReportable) return syncOutcome

        if (context != null) {
            val asyncResult = OnDeviceToxicTextClassifier.classifyText(context, messageText, sensitivityMode)
            if (asyncResult.isToxic) {
                recordSenderHistory(sender)
                val resultType = when (asyncResult.category) {
                    OnDeviceToxicTextClassifier.ToxicCategory.THREAT -> EvaluationResult.TARGETED_BULLYING
                    OnDeviceToxicTextClassifier.ToxicCategory.HARASSMENT -> EvaluationResult.PERSISTENT_HARASSMENT
                    else -> EvaluationResult.MILD_INSULT
                }
                return AnalysisOutcome(
                    isReportable = true,
                    resultType = resultType,
                    category = "Neural: ${asyncResult.category.name.replace("_", " ")}",
                    severity = asyncResult.severity,
                    detectedPhrase = asyncResult.detectedNuance
                )
            }
        }

        return syncOutcome
    }

    @Synchronized
    fun clearHistory() {
        senderHistory.clear()
    }

    @Synchronized
    private fun recordSenderHistory(sender: String): Int {
        val now = System.currentTimeMillis()
        val window = 10 * 60 * 1000L // 10 minutes

        val timestamps = senderHistory.getOrPut(sender) { mutableListOf() }
        timestamps.add(now)
        timestamps.removeAll { now - it > window } // Clean up timestamps older than 10 mins

        return timestamps.size
    }
}