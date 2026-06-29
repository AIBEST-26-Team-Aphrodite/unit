package fs.cty.aphrodite.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    // primary family -> Rose
    primary = RosePrimary,
    onPrimary = Pearl,
    primaryContainer = RoseLight,
    onPrimaryContainer = RoseDark,

    // secondary family -> Plum
    secondary = PlumSecondary,
    onSecondary = Pearl,
    secondaryContainer = PlumLight,
    onSecondaryContainer = PlumDark,

    // tertiary family -> Gold
    tertiary = Gold,
    onTertiary = Pearl,
    tertiaryContainer = GoldLight,
    onTertiaryContainer = GoldDark,

    // surfaces
    background = Blush,
    onBackground = Ink,
    surface = Pearl,
    onSurface = Ink,
    surfaceVariant = RoseLight,
    onSurfaceVariant = Mist,

    // errors
    error = AlertRed,
    onError = Pearl,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,

    // misc
    outline = Mist,
    outlineVariant = RoseLight,
    scrim = PlumDark,

    // inverse
    inverseSurface = Ink,
    inverseOnSurface = Pearl,
    inversePrimary = RoseLight,
)

private val DarkColorScheme = darkColorScheme(
    // primary family
    primary = RoseLight,
    onPrimary = RoseDark,
    primaryContainer = RoseDark,
    onPrimaryContainer = RoseLight,

    // secondary family
    secondary = PlumLight,
    onSecondary = PlumDark,
    secondaryContainer = PlumDark,
    onSecondaryContainer = PlumLight,

    // tertiary family
    tertiary = GoldLight,
    onTertiary = GoldDark,
    tertiaryContainer = GoldDark,
    onTertiaryContainer = GoldLight,

    // surfaces
    background = Ink,
    onBackground = Pearl,
    surface = SurfaceDark,
    onSurface = Pearl,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = RoseLight,

    // errors
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,

    // misc
    outline = Mist,
    outlineVariant = SurfaceVariantDark,
    scrim = PlumDark,

    // inverse
    inverseSurface = Ink,
    inverseOnSurface = Pearl,
    inversePrimary = RosePrimary,
)

@Composable
fun AphroditeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}