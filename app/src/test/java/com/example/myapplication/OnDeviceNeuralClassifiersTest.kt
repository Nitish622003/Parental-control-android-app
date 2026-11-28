package com.example.myapplication

import org.junit.Assert.*
import org.junit.Test

class OnDeviceNeuralClassifiersTest {

    // --- On-Device Vision Classifier Unit Tests ---

    @Test
    fun testSkinTonePixelDetectionRules() {
        // True skin tones across tones and lighting
        assertTrue(OnDeviceVisionClassifier.isSkinTonePixel(210, 160, 130)) // Fair/medium
        assertTrue(OnDeviceVisionClassifier.isSkinTonePixel(180, 130, 95))  // Olive/tan
        assertTrue(OnDeviceVisionClassifier.isSkinTonePixel(140, 90, 60))   // Deeper melanin

        // Non-skin colors must be rejected
        assertFalse(OnDeviceVisionClassifier.isSkinTonePixel(0, 0, 255))    // Pure blue
        assertFalse(OnDeviceVisionClassifier.isSkinTonePixel(30, 200, 40))  // Green grass
        assertFalse(OnDeviceVisionClassifier.isSkinTonePixel(10, 10, 10))   // Black
        assertFalse(OnDeviceVisionClassifier.isSkinTonePixel(240, 240, 240))// White background
        assertFalse(OnDeviceVisionClassifier.isSkinTonePixel(255, 0, 0))    // Pure red
    }

    @Test
    fun testVisionClassifierExplicitAdultDetection() {
        val width = 100
        val height = 100
        val pixels = IntArray(width * height)

        // Fill 75% of image with skin tone pixels (simulating nudity/explicit content)
        val skinPixel = (255 shl 24) or (210 shl 16) or (160 shl 8) or 130
        val backgroundPixel = (255 shl 24) or (20 shl 16) or (20 shl 8) or 20

        for (i in pixels.indices) {
            pixels[i] = if (i % 4 != 0) skinPixel else backgroundPixel
        }

        val result = OnDeviceVisionClassifier.evaluatePixelDistribution(pixels, width, height)
        assertTrue(result.isInappropriate)
        assertEquals(OnDeviceVisionClassifier.VisionCategory.EXPLICIT_ADULT, result.category)
        assertTrue(result.confidence >= 0.75f)
        assertEquals("Perceptual_Distribution_Fallback", result.engineType)
    }

    @Test
    fun testVisionClassifierSafeContentDetection() {
        val width = 100
        val height = 100
        val pixels = IntArray(width * height)

        // Fill with blue sky and green grass (normal app or gaming screen)
        val skyPixel = (255 shl 24) or (100 shl 16) or (150 shl 8) or 240
        for (i in pixels.indices) {
            pixels[i] = skyPixel
        }

        val result = OnDeviceVisionClassifier.evaluatePixelDistribution(pixels, width, height)
        assertFalse(result.isInappropriate)
        assertEquals(OnDeviceVisionClassifier.VisionCategory.SAFE, result.category)
        assertTrue(result.confidence > 0.90f)
    }

    // --- On-Device Cyberbullying & Toxic Text Classifier Unit Tests ---

    @Test
    fun testSevereThreatDetection() {
        val threats = listOf(
            "kys nobody likes you",
            "go die in a hole",
            "jump off and delete your life",
            "i will hurt you watch your back"
        )

        for (phrase in threats) {
            val result = OnDeviceToxicTextClassifier.evaluateSemanticValenceMatrix(phrase, "BALANCED")
            assertTrue("Expected toxic for: $phrase", result.isToxic)
            assertEquals(OnDeviceToxicTextClassifier.ToxicCategory.THREAT, result.category)
            assertEquals("HIGH", result.severity)
            assertTrue(result.toxicityScore >= 0.95f)
        }
    }

    @Test
    fun testSlangAndHarassmentDetection() {
        val harassment = listOf(
            "you are such an ugly loser",
            "nobody asked touch grass clown",
            "you are useless trash leave forever",
            "shut up you disgusting weirdo"
        )

        for (msg in harassment) {
            val result = OnDeviceToxicTextClassifier.evaluateSemanticValenceMatrix(msg, "BALANCED")
            assertTrue("Expected toxic for: $msg", result.isToxic)
            assertTrue(result.category == OnDeviceToxicTextClassifier.ToxicCategory.HARASSMENT ||
                    result.category == OnDeviceToxicTextClassifier.ToxicCategory.CYBERBULLYING)
            assertTrue(result.toxicityScore >= 0.60f)
        }
    }

    @Test
    fun testLeetspeakAndObfuscationNormalization() {
        val normalized = OnDeviceToxicTextClassifier.normalizeText("k.y.s  l000ser  d!eeee")
        assertTrue(normalized.contains("kys"))
        assertTrue(normalized.contains("loser"))
        assertTrue(normalized.contains("die"))
    }

    @Test
    fun testBanterSoftenersDampenMildTeasing() {
        val playfulMsg = "you are a funny loser haha lol jk"
        val result = OnDeviceToxicTextClassifier.evaluateSemanticValenceMatrix(playfulMsg, "BALANCED")
        assertFalse("Expected safe banter due to softeners", result.isToxic)
        assertEquals(OnDeviceToxicTextClassifier.ToxicCategory.SAFE, result.category)
    }

    @Test
    fun testSarcasmMultiplierIncreasesHostility() {
        val sarcasticMsg = "you think you're so smart idiot"
        val result = OnDeviceToxicTextClassifier.evaluateSemanticValenceMatrix(sarcasticMsg, "BALANCED")
        assertTrue(result.isToxic)
        assertTrue(result.detectedNuance.contains("Sarcastic framing"))
    }

    @Test
    fun testCleanNormalMessagesAreSafe() {
        val safeMessages = listOf(
            "Hey mom, I am at the library studying for math.",
            "Can you pick me up after soccer practice at 5pm?",
            "Good morning! Have a great day at work.",
            "The science project presentation is tomorrow."
        )

        for (msg in safeMessages) {
            val result = OnDeviceToxicTextClassifier.evaluateSemanticValenceMatrix(msg, "BALANCED")
            assertFalse("Expected clean for: $msg", result.isToxic)
            assertEquals(OnDeviceToxicTextClassifier.ToxicCategory.SAFE, result.category)
            assertEquals("NONE", result.severity)
        }
    }

    @Test
    fun testSensitivityModeThresholds() {
        val borderlineMsg = "you are dumb shut up"

        // Strict catches borderline teasing
        val strictResult = OnDeviceToxicTextClassifier.evaluateSemanticValenceMatrix(borderlineMsg, "STRICT")
        assertTrue(strictResult.isToxic)

        // Severe Only ignores mild insults unless it is a severe threat
        val severeOnlyResult = OnDeviceToxicTextClassifier.evaluateSemanticValenceMatrix(borderlineMsg, "SEVERE_ONLY")
        assertFalse(severeOnlyResult.isToxic)
    }

    @Test
    fun testBullyingDetectionEngineNeuralIntegration() {
        BullyingDetectionEngine.clearHistory()
        // Testing that BullyingDetectionEngine now seamlessly delegates to the neural classifier
        val outcome = BullyingDetectionEngine.evaluateMessage("BulliedClassmate", "touch grass nobody asked you clown")
        assertTrue(outcome.isReportable)
        assertTrue(outcome.category.contains("Neural"))
    }

    @Test
    fun testVisionClassifierInvalidDimensionsDoNotCrash() {
        val zeroWidth = OnDeviceVisionClassifier.evaluatePixelDistribution(IntArray(0), 0, 10)
        assertFalse(zeroWidth.isInappropriate)
        assertEquals(OnDeviceVisionClassifier.VisionCategory.UNKNOWN, zeroWidth.category)

        val undersized = OnDeviceVisionClassifier.evaluatePixelDistribution(IntArray(5), 10, 10)
        assertFalse(undersized.isInappropriate)
        assertEquals(OnDeviceVisionClassifier.VisionCategory.UNKNOWN, undersized.category)
    }

    @Test
    fun testBullyingDetectionEnginePersistentHarassmentEscalation() {
        BullyingDetectionEngine.clearHistory()
        val sender = "RepeatBully_99"
        // Even with banter softeners, 3 repeated insults within 10m escalate to PERSISTENT_HARASSMENT
        val first = BullyingDetectionEngine.evaluateMessage(sender, "you loser haha")
        val second = BullyingDetectionEngine.evaluateMessage(sender, "you idiot lol")
        val third = BullyingDetectionEngine.evaluateMessage(sender, "you dumb jk")

        assertFalse(first.isReportable)
        assertFalse(second.isReportable)
        assertTrue(third.isReportable)
        assertEquals(BullyingDetectionEngine.EvaluationResult.PERSISTENT_HARASSMENT, third.resultType)
        assertEquals("HIGH", third.severity)
        BullyingDetectionEngine.clearHistory()
    }
}
