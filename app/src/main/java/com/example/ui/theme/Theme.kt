package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val UchiDarkColorScheme = darkColorScheme(
  primary = AccentCyan,
  onPrimary = CanvasTop,
  secondary = AccentCobalt,
  onSecondary = TextPrimary,
  tertiary = SemanticEmerald,
  background = CanvasTop,
  onBackground = TextPrimary,
  surface = CardGlass,
  onSurface = TextPrimary,
  surfaceVariant = CardGlassElevated,
  onSurfaceVariant = TextSecondary,
  outline = CardBorder,
  error = SemanticRose,
  onError = TextPrimary,
)

private val UchiShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun UchiScentTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = UchiDarkColorScheme,
    typography = AppTypography,
    shapes = UchiShapes,
    content = content,
  )
}
