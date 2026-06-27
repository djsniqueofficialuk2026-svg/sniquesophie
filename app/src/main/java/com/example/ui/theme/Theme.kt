package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = EditorialRose600,
    secondary = EditorialRose400,
    tertiary = EditorialRose800,
    background = EditorialDarkBg,
    surface = EditorialDarkSurface,
    onBackground = EditorialDarkOnBg,
    onSurface = EditorialDarkOnBg,
    onPrimary = Color.White,
    onSecondary = Color.White,
    surfaceVariant = EditorialDarkSurface,
    onSurfaceVariant = EditorialRose400
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EditorialRose600,
    secondary = EditorialRose400,
    tertiary = EditorialRose900,
    background = EditorialBackground,
    surface = Color.White,
    onBackground = EditorialText,
    onSurface = EditorialText,
    onPrimary = Color.White,
    onSecondary = Color.White,
    surfaceVariant = EditorialRose50,
    onSurfaceVariant = EditorialRose900
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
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
