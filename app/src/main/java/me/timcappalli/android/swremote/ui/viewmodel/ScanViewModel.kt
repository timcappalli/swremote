package me.timcappalli.android.swremote.ui.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.timcappalli.android.swremote.sonyId
import timber.log.Timber

@SuppressLint("MissingPermission")
class ScanViewModel(application: Application) : AndroidViewModel(application) {

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = application.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        manager?.adapter
    }

    private val bleScanner by lazy {
        bluetoothAdapter?.bluetoothLeScanner
    }

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanResults = MutableStateFlow<List<ScanResult>>(emptyList())
    val scanResults: StateFlow<List<ScanResult>> = _scanResults.asStateFlow()

    private val scanFilters = listOf(
        ScanFilter.Builder()
            .setManufacturerData(sonyId, byteArrayOf())
            .build()
    )

    private val scanSettings = ScanSettings.Builder()
        .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
        .build()

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val currentList = _scanResults.value.toMutableList()
            val existingIndex = currentList.indexOfFirst { it.device.address == result.device.address }
            if (existingIndex != -1) {
                currentList[existingIndex] = result
            } else {
                currentList.add(result)
            }
            _scanResults.value = currentList
        }

        override fun onBatchScanResults(results: MutableList<ScanResult>) {
            val currentList = _scanResults.value.toMutableList()
            results.forEach { result ->
                val existingIndex = currentList.indexOfFirst { it.device.address == result.device.address }
                if (existingIndex != -1) {
                    currentList[existingIndex] = result
                } else {
                    currentList.add(result)
                }
            }
            _scanResults.value = currentList
        }

        override fun onScanFailed(errorCode: Int) {
            Timber.e("BLE Scan failed with error code: $errorCode")
            _isScanning.value = false
        }
    }

    fun startScan() {
        if (_isScanning.value) return
        val scanner = bleScanner
        if (scanner == null) {
            Timber.e("Bluetooth LE Scanner not available")
            return
        }
        _scanResults.value = emptyList()
        try {
            scanner.startScan(scanFilters, scanSettings, scanCallback)
            _isScanning.value = true
            Timber.d("Started BLE scan for Sony devices")
        } catch (e: Exception) {
            Timber.e(e, "Error starting BLE scan")
        }
    }

    fun stopScan() {
        if (!_isScanning.value) return
        try {
            bleScanner?.stopScan(scanCallback)
            _isScanning.value = false
            Timber.d("Stopped BLE scan")
        } catch (e: Exception) {
            Timber.e(e, "Error stopping BLE scan")
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopScan()
    }
}
