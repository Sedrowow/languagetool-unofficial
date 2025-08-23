package cz.lastaapps.languagetool.ui.theme

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import cz.lastaapps.languagetool.ui.theme.generated.darkScheme
import cz.lastaapps.languagetool.ui.theme.generated.lightScheme

@Composable
fun AppTheme(
    isDarkMode: Boolean = isSystemInDarkTheme(),
    useDynamic: Boolean = false,
    activityForStatusBar: ComponentActivity? = null,
    content: @Composable () -> Unit,
) {
    val isLightMode = !isDarkMode

    val colorScheme =
        if (useDynamic) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isLightMode) {
                    dynamicLightColorScheme(LocalContext.current)
                } else {
                    dynamicDarkColorScheme(LocalContext.current)
                }
            } else {
                error("You've fucked up")
            }
        } else {
            if (isLightMode) {
                lightScheme
            } else {
                darkScheme
            }
        }.animated()

    val lightScrim = android.graphics.Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
    val darkScrim = android.graphics.Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    DisposableEffect(isDarkMode) {
        activityForStatusBar?.enableEdgeToEdge(
            statusBarStyle =
                SystemBarStyle.auto(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT,
                ) { isDarkMode },
            navigationBarStyle =
                SystemBarStyle.auto(
                    lightScrim,
                    darkScrim,
                ) { isDarkMode },
        )
        onDispose {}
    }

    MaterialTheme(
        colorScheme = colorScheme,
    ) {
        CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.bodyMedium) {
            content()
        }
    }
}

@Suppress("AnimateAsStateLabel")
@Composable
private fun ColorScheme.animated(): ColorScheme =
    ColorScheme(
        primary = animateColorAsState(primary).value,
        onPrimary = animateColorAsState(onPrimary).value,
        primaryContainer = animateColorAsState(primaryContainer).value,
        onPrimaryContainer = animateColorAsState(onPrimaryContainer).value,
        inversePrimary = animateColorAsState(inversePrimary).value,
        secondary = animateColorAsState(secondary).value,
        onSecondary = animateColorAsState(onSecondary).value,
        secondaryContainer = animateColorAsState(secondaryContainer).value,
        onSecondaryContainer = animateColorAsState(onSecondaryContainer).value,
        tertiary = animateColorAsState(tertiary).value,
        onTertiary = animateColorAsState(onTertiary).value,
        tertiaryContainer = animateColorAsState(tertiaryContainer).value,
        onTertiaryContainer = animateColorAsState(onTertiaryContainer).value,
        background = animateColorAsState(background).value,
        onBackground = animateColorAsState(onBackground).value,
        surface = animateColorAsState(surface).value,
        onSurface = animateColorAsState(onSurface).value,
        surfaceVariant = animateColorAsState(surfaceVariant).value,
        onSurfaceVariant = animateColorAsState(onSurfaceVariant).value,
        surfaceTint = animateColorAsState(surfaceTint).value,
        inverseSurface = animateColorAsState(inverseSurface).value,
        inverseOnSurface = animateColorAsState(inverseOnSurface).value,
        error = animateColorAsState(error).value,
        onError = animateColorAsState(onError).value,
        errorContainer = animateColorAsState(errorContainer).value,
        onErrorContainer = animateColorAsState(onErrorContainer).value,
        outline = animateColorAsState(outline).value,
        outlineVariant = animateColorAsState(outlineVariant).value,
        scrim = animateColorAsState(scrim).value,
        surfaceBright = animateColorAsState(surfaceBright).value,
        surfaceDim = animateColorAsState(surfaceDim).value,
        surfaceContainer = animateColorAsState(surfaceContainer).value,
        surfaceContainerHigh = animateColorAsState(surfaceContainerHigh).value,
        surfaceContainerHighest = animateColorAsState(surfaceContainerHighest).value,
        surfaceContainerLow = animateColorAsState(surfaceContainerLow).value,
        surfaceContainerLowest = animateColorAsState(surfaceContainerLowest).value,
    )
