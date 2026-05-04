package com.example.tindahelp.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Green palette matching Figma mockup
val GreenPrimary     = Color(0xFF4A7C3F)
val GreenDark        = Color(0xFF2D5A27)
val GreenLight       = Color(0xFFD8EDCF)
val GreenBackground  = Color(0xFFEAF5E5)
val GoldAccent       = Color(0xFF8B7D2A)
val White            = Color(0xFFFFFFFF)
val LightGray        = Color(0xFFF5F5F5)
val DarkText         = Color(0xFF1A1A1A)
val SubText          = Color(0xFF666666)
val AlertRed         = Color(0xFFFFCDD2)
val AlertRedText     = Color(0xFFC62828)
val PositiveGreen    = Color(0xFF2E7D32)

private val TindaHelpColorScheme = lightColorScheme(
    primary          = GreenPrimary,
    onPrimary        = White,
    primaryContainer = GreenLight,
    onPrimaryContainer = GreenDark,
    secondary        = GoldAccent,
    onSecondary      = White,
    background       = GreenBackground,
    onBackground     = DarkText,
    surface          = White,
    onSurface        = DarkText,
    error            = AlertRedText,
    onError          = White
)

@Composable
fun TindaHelpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TindaHelpColorScheme,
        typography = Typography(),
        content = content
    )
}
