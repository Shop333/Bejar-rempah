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

private val DarkColorScheme =
  darkColorScheme(
    primary = SpicePrimary,
    secondary = SpiceSecondary,
    tertiary = SpiceTertiary,
    background = SpiceBgDark,
    surface = SpiceSurfaceDark,
    onPrimary = SpiceTextLight,
    onSecondary = SpiceTextLight,
    onTertiary = SpiceTextLight,
    onBackground = SpiceTextLight,
    onSurface = SpiceTextLight
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SpicePrimary,
    secondary = SpiceSecondary,
    tertiary = SpiceTertiary,
    background = SpiceBgLight,
    surface = SpiceSurfaceLight,
    onPrimary = SpiceTextLight,
    onSecondary = SpiceTextDark,
    onTertiary = SpiceTextLight,
    onBackground = SpiceTextDark,
    onSurface = SpiceTextDark
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Force clean premium custom branding instead of device-dynamic slop
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
