package me.timcappalli.android.swremote.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

private val WearColorPalette = Colors(
    primary = Color(0xFF9ECE6A),
    primaryVariant = Color(0xFF2E5000),
    secondary = Color(0xFF7AA2F7),
    secondaryVariant = Color(0xFF004689),
    background = Color(0xFF000000),
    surface = Color(0xFF1A1D24),
    error = Color(0xFFFF5370),
    onPrimary = Color(0xFF1A3700),
    onSecondary = Color(0xFF003062),
    onBackground = Color(0xFFEEEEEE),
    onSurface = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFFC5C6D0),
    onError = Color(0xFF60000A)
)

@Composable
fun SwRemoteTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colors = WearColorPalette,
        content = content
    )
}
