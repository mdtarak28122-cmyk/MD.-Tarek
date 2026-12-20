package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
  primary = EmeraldPrimaryDark,
  onPrimary = OnEmeraldPrimaryDark,
  primaryContainer = EmeraldPrimaryContainerDark,
  onPrimaryContainer = OnEmeraldPrimaryContainerDark,
  secondary = NavySecondaryDark,
  onSecondary = OnNavySecondaryDark,
  secondaryContainer = NavySecondaryContainerDark,
  onSecondaryContainer = OnNavySecondaryContainerDark,
  tertiary = GoldTertiaryDark,
  onTertiary = OnGoldTertiaryDark,
  tertiaryContainer = GoldTertiaryContainerDark,
  onTertiaryContainer = OnGoldTertiaryContainerDark,
  background = AcademicBackgroundDark,
  onBackground = AcademicOnBackgroundDark,
  surface = AcademicSurfaceDark,
  onSurface = AcademicOnSurfaceDark,
  surfaceVariant = AcademicSurfaceVariantDark,
  onSurfaceVariant = AcademicOnSurfaceVariantDark,
  outline = AcademicOutlineDark,
  outlineVariant = AcademicOutlineVariantDark,
  surfaceContainerLowest = AcademicSurfaceContainerLowestDark,
  surfaceContainerLow = AcademicSurfaceContainerLowDark,
  surfaceContainer = AcademicSurfaceContainerDark,
  surfaceContainerHigh = AcademicSurfaceContainerHighDark,
  surfaceContainerHighest = AcademicSurfaceContainerHighestDark,
  error = StatusFail,
  errorContainer = StatusFailContainer,
)

private val LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = OnEmeraldPrimary,
  primaryContainer = EmeraldPrimaryContainer,
  onPrimaryContainer = OnEmeraldPrimaryContainer,
  secondary = NavySecondary,
  onSecondary = OnNavySecondary,
  secondaryContainer = NavySecondaryContainer,
  onSecondaryContainer = OnNavySecondaryContainer,
  tertiary = GoldTertiary,
  onTertiary = OnGoldTertiary,
  tertiaryContainer = GoldTertiaryContainer,
  onTertiaryContainer = OnGoldTertiaryContainer,
  background = AcademicBackground,
  onBackground = AcademicOnBackground,
  surface = AcademicSurface,
  onSurface = AcademicOnSurface,
  surfaceVariant = AcademicSurfaceVariant,
  onSurfaceVariant = AcademicOnSurfaceVariant,
  outline = AcademicOutline,
  outlineVariant = AcademicOutlineVariant,
  surfaceContainerLowest = AcademicSurfaceContainerLowest,
  surfaceContainerLow = AcademicSurfaceContainerLow,
  surfaceContainer = AcademicSurfaceContainer,
  surfaceContainerHigh = AcademicSurfaceContainerHigh,
  surfaceContainerHighest = AcademicSurfaceContainerHighest,
  error = StatusFail,
  errorContainer = StatusFailContainer,
)

val SchoolShapes = Shapes(
  extraSmall = RoundedCornerShape(6.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun SchoolResultTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = SchoolShapes,
    content = content,
  )
}
