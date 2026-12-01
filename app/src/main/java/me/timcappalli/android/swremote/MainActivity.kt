package me.timcappalli.android.swremote

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.TimeText
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import me.timcappalli.android.swremote.ui.RemoteScreen
import me.timcappalli.android.swremote.ui.ScanScreen
import me.timcappalli.android.swremote.ui.theme.SwRemoteTheme
import me.timcappalli.android.swremote.ui.viewmodel.RemoteViewModel
import me.timcappalli.android.swremote.ui.viewmodel.ScanViewModel
import timber.log.Timber

class MainActivity : ComponentActivity() {

    private val scanViewModel: ScanViewModel by viewModels()
    private val remoteViewModel: RemoteViewModel by viewModels()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            Timber.i("Bluetooth permissions granted")
        } else {
            Timber.e("Bluetooth permissions denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        if (BuildConfig.DEBUG && Timber.treeCount == 0) {
            Timber.plant(Timber.DebugTree())
        }

        checkAndRequestPermissions()

        setContent {
            SwRemoteTheme {
                AppScaffold(
                    timeText = { TimeText() }
                ) {
                    MainNavigation()
                }
            }
        }
    }

    private fun checkAndRequestPermissions() {
        if (!hasRequiredBluetoothPermissions()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.BLUETOOTH_CONNECT
                    )
                )
            } else {
                permissionLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
                )
            }
        }
    }

    @Composable
    private fun MainNavigation() {
        val navController = rememberSwipeDismissableNavController()

        SwipeDismissableNavHost(
            navController = navController,
            startDestination = "scan"
        ) {
            composable("scan") {
                ScanScreen(
                    viewModel = scanViewModel,
                    onDeviceSelected = { device ->
                        remoteViewModel.bindDevice(device)
                        navController.navigate("remote")
                    }
                )
            }
            composable("remote") {
                RemoteScreen(
                    viewModel = remoteViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
