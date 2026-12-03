package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val HibaLightColorScheme =
  lightColorScheme(
    primary = RoseDarkAccent,
    onPrimary = Color.White,
    primaryContainer = RoseSoftContainer,
    onPrimaryContainer = CharcoalText,
    secondary = RoseGoldPrimary,
    onSecondary = Color.White,
    secondaryContainer = BlushSurface,
    onSecondaryContainer = RoseDarkAccent,
    tertiary = GoldStar,
    onTertiary = Color.White,
    background = IvoryBackground,
    onBackground = CharcoalText,
    surface = PureCard,
    onSurface = CharcoalText,
    surfaceVariant = BlushSurface,
    onSurfaceVariant = MutedTaupeText,
    outline = SoftBorder,
    outlineVariant = RoseSoftContainer,
  )

private val HibaDarkColorScheme =
  darkColorScheme(
    primary = DarkRosePrimary,
    onPrimary = DarkEspressoBackground,
    primaryContainer = DarkRoseContainer,
    onPrimaryContainer = DarkIvoryText,
    secondary = RoseGoldPrimary,
    onSecondary = Color.White,
    secondaryContainer = DarkEspressoSurface,
    onSecondaryContainer = DarkRosePrimary,
    tertiary = GoldStar,
    onTertiary = DarkEspressoBackground,
    background = DarkEspressoBackground,
    onBackground = DarkIvoryText,
    surface = DarkEspressoSurface,
    onSurface = DarkIvoryText,
    surfaceVariant = Color(0xFF352826),
    onSurfaceVariant = DarkMutedText,
    outline = DarkBorder,
    outlineVariant = Color(0xFF53403C),
  )

val HibaShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
  )

@Composable
fun HibaCristalTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) HibaDarkColorScheme else HibaLightColorScheme

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = HibaTypography,
      shapes = HibaShapes,
      content = content,
    )
  }
}
