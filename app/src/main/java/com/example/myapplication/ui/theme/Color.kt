package com.example.myapplication.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Modern Commercial Palette - Slate & Indigo & Mint
val BrandIndigo = Color(0xFF4F46E5)
val BrandIndigoLight = Color(0xFF818CF8)
val BrandIndigoDark = Color(0xFF3730A3)
val BrandIndigoContainer = Color(0xFFEEF2FF)
val BrandOnIndigoContainer = Color(0xFF312E81)

val BrandCyan = Color(0xFF0EA5E9)
val BrandCyanContainer = Color(0xFFE0F2FE)
val BrandOnCyanContainer = Color(0xFF0369A1)

val BrandEmerald = Color(0xFF10B981)
val BrandEmeraldContainer = Color(0xFFD1FAE5)
val BrandOnEmeraldContainer = Color(0xFF065F46)

val BrandAmber = Color(0xFFF59E0B)
val BrandAmberContainer = Color(0xFFFEF3C7)
val BrandOnAmberContainer = Color(0xFF92400E)

val BrandRose = Color(0xFFF43F5E)
val BrandRoseContainer = Color(0xFFFFE4E6)
val BrandOnRoseContainer = Color(0xFF9F1239)

// Light Surfaces
val SurfaceLight = Color(0xFFFFFFFF)
val BackgroundLight = Color(0xFFF8FAFC)
val SurfaceContainerLight = Color(0xFFF1F5F9)
val SurfaceContainerHighLight = Color(0xFFE2E8F0)
val OutlineLight = Color(0xFFCBD5E1)
val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF64748B)

// Dark Surfaces
val SurfaceDark = Color(0xFF131927)
val BackgroundDark = Color(0xFF0B0F19)
val SurfaceContainerDark = Color(0xFF1E2638)
val SurfaceContainerHighDark = Color(0xFF28334A)
val OutlineDark = Color(0xFF334155)
val TextPrimaryDark = Color(0xFFF8FAFC)
val TextSecondaryDark = Color(0xFF94A3B8)

// Modern Gradients
val PrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF6366F1), Color(0xFF4F46E5))
)

val AccentGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF06B6D4), Color(0xFF3B82F6))
)

val SuccessGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF10B981), Color(0xFF059669))
)

val WarningGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFF59E0B), Color(0xFFD97706))
)

val DangerGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFF43F5E), Color(0xFFE11D48))
)

val CardGlowGradient = Brush.verticalGradient(
    colors = listOf(Color(0x084F46E5), Color(0x00FFFFFF))
)
