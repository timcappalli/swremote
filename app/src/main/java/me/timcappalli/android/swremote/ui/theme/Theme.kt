package me.timcappalli.android.swremote.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme

private val SwRemoteColorScheme = ColorScheme(
    primary = Color(0xFF9ECE6A),
    onPrimary = Color(0xFF1A3700),
    primaryContainer = Color(0xFF2E5000),
    onPrimaryContainer = Color(0xFFBDF282),
    secondary = Color(0xFF7AA2F7),
    onSecondary = Color(0xFF003062),
    secondaryContainer = Color(0xFF004689),
    onSecondaryContainer = Color(0xFFD6E3FF),
    background = Color(0xFF000000),
    onBackground = Color(0xFFEEEEEE),
    surfaceContainer = Color(0xFF1A1D24),
    onSurface = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFFC5C6D0),
    error = Color(0xFFFF5370),
    onError = Color(0xFF60000A),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun SwRemoteTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SwRemoteColorScheme,
        content = content
    )
}
