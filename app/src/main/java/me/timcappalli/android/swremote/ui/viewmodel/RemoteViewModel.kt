package me.timcappalli.android.swremote.ui.viewmodel

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGattCharacteristic
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.timcappalli.android.swremote.ble.ConnectionEventListener
import me.timcappalli.android.swremote.ble.ConnectionManager
import me.timcappalli.android.swremote.ble.toHexString
import timber.log.Timber
import java.util.UUID

const val notificationChrUUID = "0000ff02-0000-1000-8000-00805f9b34fb"
const val commandChrUUID = "0000ff01-0000-1000-8000-00805f9b34fb"

val notificationFocusLost = byteArrayOf(0x02, 0x3F, 0x00)
val notificationFocusReady = byteArrayOf(0x02, 0x3F, 0x20)
val notificationFocusBusy = byteArrayOf(0x02, 0x3F, 0x40)
val notificationShutterReady = byteArrayOf(0x02, 0xA0.toByte(), 0x00)
val notificationShutterActive = byteArrayOf(0x02, 0xA0.toByte(), 0x20)
val notificationRecordingStopped = byteArrayOf(0x02, 0xD5.toByte(), 0x00)
val notificationRecordingStarted = byteArrayOf(0x02, 0xD5.toByte(), 0x20)

var cmdFocusUp = byteArrayOf(0x01, 0x06)
var cmdFocusDown = byteArrayOf(0x01, 0x07)
var cmdShutterUp = byteArrayOf(0x01, 0x08)
var cmdShutterDown = byteArrayOf(0x01, 0x09)
var cmdC1Up = byteArrayOf(0x01, 0x20)
var cmdC1Down = byteArrayOf(0x01, 0x21)
var cmdRecordUp = byteArrayOf(0x01, 0x0e)
var cmdRecordDown = byteArrayOf(0x01, 0x0f)
var cmdAfOnUp = byteArrayOf(0x01, 0x14)
var cmdAfOnDown = byteArrayOf(0x01, 0x15)
var cmdZoomInUp = byteArrayOf(0x02, 0x44, 0x00)
var cmdZoomInDown = byteArrayOf(0x02, 0x45, 0x20)
var cmdZoomOutUp = byteArrayOf(0x02, 0x46, 0x00)
var cmdZoomOutDown = byteArrayOf(0x02, 0x47, 0x20)
var cmdFocusOutUp = byteArrayOf(0x02, 0x6a, 0x00)
var cmdFocusOutDown = byteArrayOf(0x02, 0x6b, 0x20)
var cmdFocusInUp = byteArrayOf(0x02, 0x6c, 0x00)
var cmdFocusInDown = byteArrayOf(0x02, 0x6d, 0x20)

enum class FocusState {
    IDLE, READY, BUSY, LOST
}

enum class ShutterState {
    READY, ACTIVE, RECORDING
}

sealed class ConnectionUiState {
    object Connecting : ConnectionUiState()
    object Connected : ConnectionUiState()
    data class Disconnected(val reason: String = "Disconnected") : ConnectionUiState()
}

@SuppressLint("MissingPermission")
class RemoteViewModel : ViewModel() {

    private var activeDevice: BluetoothDevice? = null

    private val _connectionState = MutableStateFlow<ConnectionUiState>(ConnectionUiState.Connecting)
    val connectionState: StateFlow<ConnectionUiState> = _connectionState.asStateFlow()

    private val _focusState = MutableStateFlow(FocusState.IDLE)
    val focusState: StateFlow<FocusState> = _focusState.asStateFlow()

    private val _shutterState = MutableStateFlow(ShutterState.READY)
    val shutterState: StateFlow<ShutterState> = _shutterState.asStateFlow()

    private var notificationCharacteristic: BluetoothGattCharacteristic? = null
    private var commandCharacteristic: BluetoothGattCharacteristic? = null

    private val connectionEventListener = ConnectionEventListener().apply {
        onConnectionSetupComplete = { gatt ->
            activeDevice = gatt.device
            _connectionState.value = ConnectionUiState.Connected
            initCharacteristics(gatt.device)
        }

        onDisconnect = { device ->
            if (device == activeDevice) {
                _connectionState.value = ConnectionUiState.Disconnected("Disconnected from camera")
            }
        }

        onCharacteristicChanged = { _, _, value ->
            when {
                value.contentEquals(notificationFocusLost) -> _focusState.value = FocusState.LOST
                value.contentEquals(notificationFocusReady) -> _focusState.value = FocusState.READY
                value.contentEquals(notificationFocusBusy) -> _focusState.value = FocusState.BUSY
                value.contentEquals(notificationShutterActive) -> _shutterState.value = ShutterState.ACTIVE
                value.contentEquals(notificationShutterReady) -> _shutterState.value = ShutterState.READY
                value.contentEquals(notificationRecordingStarted) -> _shutterState.value = ShutterState.RECORDING
                value.contentEquals(notificationRecordingStopped) -> _shutterState.value = ShutterState.READY
                else -> Timber.d("Received GATT char change: ${value.toHexString()}")
            }
        }
    }

    init {
        ConnectionManager.registerListener(connectionEventListener)
    }

    fun bindDevice(device: BluetoothDevice) {
        activeDevice = device
        val services = ConnectionManager.servicesOnDevice(device)
        if (!services.isNullOrEmpty()) {
            _connectionState.value = ConnectionUiState.Connected
            initCharacteristics(device)
        } else {
            _connectionState.value = ConnectionUiState.Connecting
        }
    }

    private fun initCharacteristics(device: BluetoothDevice) {
        val characteristics = ConnectionManager.servicesOnDevice(device)?.flatMap { service ->
            service.characteristics ?: listOf()
        } ?: listOf()

        notificationCharacteristic = characteristics.find { it.uuid == UUID.fromString(notificationChrUUID) }
        commandCharacteristic = characteristics.find { it.uuid == UUID.fromString(commandChrUUID) }

        notificationCharacteristic?.let {
            ConnectionManager.enableNotifications(device, it)
        }
    }

    private fun sendCommand(command: ByteArray) {
        val device = activeDevice
        val char = commandCharacteristic
        if (device != null && char != null) {
            ConnectionManager.writeCharacteristic(device, char, command)
        } else {
            Timber.w("Cannot send command, device or characteristic not initialized")
        }
    }

    fun onShutterDown() {
        sendCommand(cmdFocusDown)
        sendCommand(cmdShutterDown)
    }

    fun onShutterUp() {
        sendCommand(cmdShutterUp)
        sendCommand(cmdFocusUp)
    }

    fun onCustomDown() = sendCommand(cmdC1Down)
    fun onCustomUp() = sendCommand(cmdC1Up)

    fun onZoomInDown() = sendCommand(cmdZoomInDown)
    fun onZoomInUp() = sendCommand(cmdZoomInUp)

    fun onZoomOutDown() = sendCommand(cmdZoomOutDown)
    fun onZoomOutUp() = sendCommand(cmdZoomOutUp)

    fun onRecordDown() = sendCommand(cmdRecordDown)
    fun onRecordUp() = sendCommand(cmdRecordUp)

    fun onAfOnDown() = sendCommand(cmdAfOnDown)
    fun onAfOnUp() = sendCommand(cmdAfOnUp)

    fun disconnect() {
        activeDevice?.let { device ->
            ConnectionManager.teardownConnection(device)
        }
    }

    override fun onCleared() {
        super.onCleared()
        ConnectionManager.unregisterListener(connectionEventListener)
    }
}
