package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MetroShapes =
  Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(2.dp),
    extraLarge = RoundedCornerShape(4.dp),
  )

@Composable
fun LumiaTheme(
  darkTheme: Boolean = true,
  accentColor: Color = LumiaAccents.first().color,
  content: @Composable () -> Unit,
) {
  val onAccent = if (accentColor.luminance() > 0.6f) Color(0xFF111111) else Color.White

  val colorScheme =
    if (darkTheme) {
      darkColorScheme(
        primary = accentColor,
        onPrimary = onAccent,
        primaryContainer = accentColor.copy(alpha = 0.28f),
        onPrimaryContainer = Color.White,
        secondary = accentColor,
        onSecondary = onAccent,
        background = MetroBlack,
        onBackground = Color.White,
        surface = MetroDarkSurface,
        onSurface = Color.White,
        surfaceVariant = MetroDarkSurfaceVariant,
        onSurfaceVariant = Color(0xFFB8B8B8),
        outline = Color(0xFF444444),
      )
    } else {
      lightColorScheme(
        primary = accentColor,
        onPrimary = onAccent,
        primaryContainer = accentColor.copy(alpha = 0.16f),
        onPrimaryContainer = Color(0xFF111111),
        secondary = accentColor,
        onSecondary = onAccent,
        background = MetroWhite,
        onBackground = Color(0xFF111111),
        surface = MetroLightSurface,
        onSurface = Color(0xFF111111),
        surfaceVariant = MetroLightSurfaceVariant,
        onSurfaceVariant = Color(0xFF555555),
        outline = Color(0xFFC8C8C8),
      )
    }

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = !darkTheme
      controller.isAppearanceLightNavigationBars = !darkTheme
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = LumiaTypography,
    shapes = MetroShapes,
    content = content,
  )
}
