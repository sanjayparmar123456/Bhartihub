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

private val DarkColorScheme = darkColorScheme(
    primary = Saffron,
    secondary = IndigoNavyLight,
    tertiary = GreenAshoka,
    background = SlateBlackBg,
    surface = SlateCardBg,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = OffWhite,
    onSurface = OffWhite,
    primaryContainer = SaffronContainerDark,
    surfaceVariant = SlateBorder,
    onSurfaceVariant = LightGray
)

private val LightColorScheme = lightColorScheme(
    primary = IndigoNavy,
    secondary = Saffron,
    tertiary = GreenAshoka,
    background = OffWhite,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = SlateBlackBg,
    onSurface = SlateBlackBg,
    primaryContainer = IndigoNavyLight,
    surfaceVariant = LightGray,
    onSurfaceVariant = GrayText
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  // Dynamic color is available on Android 12+ (disabling by default for customized branding)
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
