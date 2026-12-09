package com.yourcoffeeshop.loyalty.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Coffee = Color(0xFF5B3828)
private val Roast = Color(0xFF38261E)
private val Cream = Color(0xFFF7F2EA)
private val Latte = Color(0xFFEADCCB)
private val Sage = Color(0xFF54715C)
private val LightColors = lightColorScheme(primary = Coffee, onPrimary = Color.White, secondary = Sage, background = Cream, surface = Color(0xFFFFFCF7), onSurface = Roast, surfaceVariant = Latte, onBackground = Roast)
private val DarkColors = darkColorScheme(primary = Color(0xFFE2BFA2), secondary = Color(0xFFB0C8B3), background = Color(0xFF1E1713), surface = Color(0xFF2A201B), onSurface = Color(0xFFF4E9DD), surfaceVariant = Color(0xFF49382E))

@Composable fun CoffeeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, typography = MaterialTheme.typography, content = content)
}
