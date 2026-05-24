package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val AeroDarkColorScheme = darkColorScheme(
    primary = NeonRed,
    secondary = CyberGold,
    tertiary = AccentRed,
    background = ObsidianBlack,
    surface = TechDarkGray,
    onPrimary = Color.White,
    onSecondary = ObsidianBlack,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force sci-fi dark system view
    dynamicColor: Boolean = false, // Disable dynamic pastels to preserve pristine tech branding
    content: @Composable () -> Unit,
) {
    val colorScheme = AeroDarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
