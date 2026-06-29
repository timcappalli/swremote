package me.timcappalli.android.swremote.ui

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.le.ScanResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import me.timcappalli.android.swremote.ble.ConnectionManager
import me.timcappalli.android.swremote.ui.viewmodel.ScanViewModel

@SuppressLint("MissingPermission")
@Composable
fun ScanScreen(
    viewModel: ScanViewModel,
    onDeviceSelected: (BluetoothDevice) -> Unit
) {
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val scanResults by viewModel.scanResults.collectAsStateWithLifecycle()
    val listState = rememberScalingLazyListState()
    val context = LocalContext.current

    Scaffold(
        timeText = { TimeText() }
    ) {
        ScalingLazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 36.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                ListHeader {
                    Text(
                        text = "Sony Remote",
                        style = MaterialTheme.typography.title2,
                        textAlign = TextAlign.Center
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        if (isScanning) viewModel.stopScan() else viewModel.startScan()
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(40.dp),
                    colors = if (isScanning) {
                        ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.error)
                    } else {
                        ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.primary)
                    }
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(16.dp)
                                .padding(end = 4.dp),
                            strokeWidth = 2.dp
                        )
                        Text("Stop Scan", style = MaterialTheme.typography.button)
                    } else {
                        Text("Scan Cameras", style = MaterialTheme.typography.button)
                    }
                }
            }

            if (scanResults.isEmpty()) {
                item {
                    Text(
                        text = if (isScanning) "Searching for cameras..." else "Tap scan to discover cameras in pairing mode",
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            } else {
                items(scanResults, key = { it.device.address }) { result ->
                    ScanResultChip(
                        result = result,
                        onClick = {
                            viewModel.stopScan()
                            ConnectionManager.connect(result.device, context)
                            onDeviceSelected(result.device)
                        }
                    )
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun ScanResultChip(
    result: ScanResult,
    onClick: () -> Unit
) {
    val deviceName = result.device.name ?: "Sony Camera"
    val deviceAddress = result.device.address
    val rssi = result.rssi

    Chip(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(0.92f),
        colors = ChipDefaults.chipColors(
            backgroundColor = MaterialTheme.colors.surface
        ),
        label = {
            Text(
                text = deviceName,
                style = MaterialTheme.typography.title3,
                color = MaterialTheme.colors.onSurface
            )
        },
        secondaryLabel = {
            Text(
                text = "$deviceAddress ($rssi dBm)",
                style = MaterialTheme.typography.caption2,
                color = MaterialTheme.colors.onSurfaceVariant
            )
        }
    )
}
