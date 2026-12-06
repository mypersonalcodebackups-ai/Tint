package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalReducedMotion = compositionLocalOf { false }

private val TintDarkColorScheme = darkColorScheme(
  primary = TintCoralLight,
  onPrimary = Color(0xFF1A0006),
  primaryContainer = TintCoralContainerDark,
  onPrimaryContainer = TintOnCoralContainerDark,
  secondary = TintIrisLight,
  onSecondary = Color(0xFF120C3A),
  secondaryContainer = TintIrisContainerDark,
  onSecondaryContainer = Color(0xFFE7E4FF),
  tertiary = TintCyanLight,
  onTertiary = Color(0xFF00242D),
  background = DarkBackground,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  surfaceContainerLow = DarkSurfaceContainerLow,
  surfaceContainer = DarkSurface,
  surfaceContainerHigh = DarkSurfaceContainerHigh,
  outline = DarkOutline,
  outlineVariant = DarkOutline.copy(alpha = 0.55f),
)

private val TintLightColorScheme = lightColorScheme(
  primary = TintCoral,
  onPrimary = Color.White,
  primaryContainer = TintCoralContainerLight,
  onPrimaryContainer = TintOnCoralContainerLight,
  secondary = TintIris,
  onSecondary = Color.White,
  secondaryContainer = TintIrisContainerLight,
  onSecondaryContainer = Color(0xFF1D145B),
  tertiary = TintCyan,
  onTertiary = Color.White,
  background = LightBackground,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  surfaceContainerLow = LightSurfaceContainerLow,
  surfaceContainer = LightSurface,
  surfaceContainerHigh = LightSurfaceContainerHigh,
  outline = LightOutline,
  outlineVariant = LightOutline.copy(alpha = 0.65f),
)

val TintShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun TintTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  reducedMotion: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) TintDarkColorScheme else TintLightColorScheme
  CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = TintTypography,
      shapes = TintShapes,
      content = content,
    )
  }
}
