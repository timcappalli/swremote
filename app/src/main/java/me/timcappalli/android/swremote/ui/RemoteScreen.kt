package me.timcappalli.android.swremote.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import me.timcappalli.android.swremote.ui.viewmodel.ConnectionUiState
import me.timcappalli.android.swremote.ui.viewmodel.FocusState
import me.timcappalli.android.swremote.ui.viewmodel.RemoteViewModel
import me.timcappalli.android.swremote.ui.viewmodel.ShutterState

@SuppressLint("MissingPermission")
@Composable
fun RemoteScreen(
    viewModel: RemoteViewModel,
    onNavigateBack: () -> Unit
) {
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val focusState by viewModel.focusState.collectAsStateWithLifecycle()
    val shutterState by viewModel.shutterState.collectAsStateWithLifecycle()

    ScreenScaffold {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (val state = connectionState) {
                is ConnectionUiState.Connecting -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(36.dp), strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Connecting...",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is ConnectionUiState.Disconnected -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Disconnected",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.reason,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onNavigateBack,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            label = {
                                Text(
                                    text = "Return to Scan",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                is ConnectionUiState.Connected -> {
                    RemoteControlsLayout(
                        focusState = focusState,
                        shutterState = shutterState,
                        onShutterDown = { viewModel.onShutterDown() },
                        onShutterUp = { viewModel.onShutterUp() },
                        onZoomInDown = { viewModel.onZoomInDown() },
                        onZoomInUp = { viewModel.onZoomInUp() },
                        onZoomOutDown = { viewModel.onZoomOutDown() },
                        onZoomOutUp = { viewModel.onZoomOutUp() },
                        onCustomDown = { viewModel.onCustomDown() },
                        onCustomUp = { viewModel.onCustomUp() },
                        onRecordDown = { viewModel.onRecordDown() },
                        onRecordUp = { viewModel.onRecordUp() },
                        onAfOnDown = { viewModel.onAfOnDown() },
                        onAfOnUp = { viewModel.onAfOnUp() }
                    )
                }
            }
        }
    }
}

@Composable
private fun RemoteControlsLayout(
    focusState: FocusState,
    shutterState: ShutterState,
    onShutterDown: () -> Unit,
    onShutterUp: () -> Unit,
    onZoomInDown: () -> Unit,
    onZoomInUp: () -> Unit,
    onZoomOutDown: () -> Unit,
    onZoomOutUp: () -> Unit,
    onCustomDown: () -> Unit,
    onCustomUp: () -> Unit,
    onRecordDown: () -> Unit,
    onRecordUp: () -> Unit,
    onAfOnDown: () -> Unit,
    onAfOnUp: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Status Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FocusBadge(focusState)
            Spacer(modifier = Modifier.width(8.dp))
            ShutterBadge(shutterState)
        }

        // Middle Control Section (Zoom W / Shutter / Zoom T)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HoldableCircleButton(
                text = "W",
                onDown = onZoomOutDown,
                onUp = onZoomOutUp,
                size = 44.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )

            CentralShutterButton(
                shutterState = shutterState,
                onDown = onShutterDown,
                onUp = onShutterUp
            )

            HoldableCircleButton(
                text = "T",
                onDown = onZoomInDown,
                onUp = onZoomInUp,
                size = 44.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        }

        // Bottom Function Buttons (C1 / REC / AF-ON)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HoldableCircleButton(
                text = "C1",
                onDown = onCustomDown,
                onUp = onCustomUp,
                size = 38.dp,
                containerColor = MaterialTheme.colorScheme.secondary
            )

            HoldableCircleButton(
                text = "REC",
                onDown = onRecordDown,
                onUp = onRecordUp,
                size = 42.dp,
                containerColor = if (shutterState == ShutterState.RECORDING) Color(0xFFFF5370) else MaterialTheme.colorScheme.error
            )

            HoldableCircleButton(
                text = "AF",
                onDown = onAfOnDown,
                onUp = onAfOnUp,
                size = 38.dp,
                containerColor = Color(0xFFF7768E)
            )
        }
    }
}

@Composable
private fun FocusBadge(focusState: FocusState) {
    val (text, color) = when (focusState) {
        FocusState.READY -> "FOCUS READY" to Color(0xFF9ECE6A)
        FocusState.BUSY -> "FOCUS BUSY" to Color(0xFFE0AF68)
        FocusState.LOST -> "FOCUS LOST" to Color(0xFFF7768E)
        FocusState.IDLE -> "READY" to Color(0xFFA9B1D6)
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun ShutterBadge(shutterState: ShutterState) {
    val (text, color) = when (shutterState) {
        ShutterState.READY -> "CAM READY" to Color(0xFF7AA2F7)
        ShutterState.ACTIVE -> "SHOOTING" to Color(0xFFBB9AF7)
        ShutterState.RECORDING -> "REC ●" to Color(0xFFFF5370)
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun CentralShutterButton(
    shutterState: ShutterState,
    onDown: () -> Unit,
    onUp: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val buttonColor = if (shutterState == ShutterState.ACTIVE) Color(0xFFBB9AF7) else MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(buttonColor)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDown()
                        tryAwaitRelease()
                        onUp()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.8f))
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "SHUTTER",
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun HoldableCircleButton(
    text: String,
    onDown: () -> Unit,
    onUp: () -> Unit,
    size: androidx.compose.ui.unit.Dp,
    containerColor: Color
) {
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDown()
                        tryAwaitRelease()
                        onUp()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
