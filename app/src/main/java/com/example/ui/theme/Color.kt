package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

private var riderDarkPalette by mutableStateOf(true)
fun updateRiderDarkPalette(dark: Boolean) { riderDarkPalette = dark }

val RiderBlack: Color get() = if (riderDarkPalette) Color(0xFF0A0A0C) else Color(0xFFF5F7FA)
val RiderCharcoal: Color get() = if (riderDarkPalette) Color(0xFF16161A) else Color(0xFFE9EEF5)
val RiderCardBg: Color get() = if (riderDarkPalette) Color(0xFF1E1E24) else Color(0xFFFFFFFF)
val RiderSurfaceVariant: Color get() = if (riderDarkPalette) Color(0xFF26262F) else Color(0xFFE8EDF3)
val RiderSkyBlue = Color(0xFF38BDF8)
val RiderSkyBlueDark = Color(0xFF0284C7)
val RiderSkyContainer: Color get() = if (riderDarkPalette) Color(0xFF0C4A6E) else Color(0xFFD8F1FF)
val RiderTextPrimary: Color get() = if (riderDarkPalette) Color(0xFFF8FAFC) else Color(0xFF111827)
val RiderTextSecondary: Color get() = if (riderDarkPalette) Color(0xFF94A3B8) else Color(0xFF526174)
val RiderBorderColor: Color get() = if (riderDarkPalette) Color(0xFF2E2E38) else Color(0xFFD6DEE8)
val RiderSuccess = Color(0xFF22C55E)
val RiderWarning = Color(0xFFEAB308)
val RiderError = Color(0xFFEF4444)
