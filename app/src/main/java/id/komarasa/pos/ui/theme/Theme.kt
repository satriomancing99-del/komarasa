package id.komarasa.pos.ui.theme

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

private val DarkColorScheme =
  darkColorScheme(
    primary = CaramelWarm_Dark,
    onPrimary = EspressoDark_Dark,
    secondary = SandLight_Dark,
    onSecondary = EspressoDark_Dark,
    tertiary = CaramelWarm,
    background = EspressoDark_Dark,
    surface = EspressoMedium_Dark,
    onBackground = SandLight_Dark,
    onSurface = SandLight_Dark,
    primaryContainer = CreamAccent_Dark,
    onPrimaryContainer = SandLight_Dark,
    secondaryContainer = CreamAccent_Dark,
    onSecondaryContainer = SandLight_Dark
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EspressoMedium,
    onPrimary = Color.White,
    secondary = CaramelWarm,
    onSecondary = Color.White,
    tertiary = EspressoDark,
    background = SandLight,
    surface = Color.White,
    onBackground = EspressoDark,
    onSurface = EspressoDark,
    primaryContainer = CreamAccent,
    onPrimaryContainer = EspressoDark,
    secondaryContainer = CreamAccent,
    onSecondaryContainer = EspressoDark
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
