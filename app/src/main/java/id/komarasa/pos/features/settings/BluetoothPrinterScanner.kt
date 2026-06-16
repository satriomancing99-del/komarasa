package id.komarasa.pos.features.settings

import android.content.Context
import id.komarasa.pos.printer.EscPosPrinterHelper
import id.komarasa.pos.printer.PrintItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

object BluetoothPrinterScanner {

    fun startBluetoothScan(
        context: Context,
        isScanning: MutableStateFlow<Boolean>,
        scannedDevices: MutableStateFlow<List<Pair<String, String>>>,
        addLog: (String) -> Unit
    ) {
        if (isScanning.value) return
        isScanning.value = true
        scannedDevices.value = emptyList()
        addLog("Loading paired Bluetooth devices...")

        val adapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter()
        if (adapter == null) {
            addLog("Bluetooth is not supported on this device.")
            isScanning.value = false
            return
        }

        if (!adapter.isEnabled) {
            addLog("Bluetooth is disabled. Please enable Bluetooth.")
            isScanning.value = false
            return
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val connect = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT)
            if (connect != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                addLog("Security Exception: BLUETOOTH_CONNECT permission denied.")
                isScanning.value = false
                return
            }
        }

        try {
            val bonded = adapter.bondedDevices
            val list = mutableListOf<Pair<String, String>>()
            for (device in bonded) {
                list.add(device.name to device.address)
            }
            scannedDevices.value = list
            addLog("Found ${list.size} paired Bluetooth device(s).")
        } catch (e: Exception) {
            addLog("Error loading paired devices: ${e.message}")
        } finally {
            isScanning.value = false
        }
    }

    fun testBluetoothPrinterConnection(
        context: Context,
        mac: String,
        isPrintingState: MutableStateFlow<Boolean>,
        printStatusState: MutableStateFlow<String>,
        addLog: (String) -> Unit,
        scope: CoroutineScope
    ): kotlinx.coroutines.Job {
        return scope.launch {
            if (isPrintingState.value) return@launch
            
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val connect = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT)
                if (connect != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    addLog("Test Print Failed: Bluetooth permission is not granted.")
                    printStatusState.value = "PERMISSION_DITOLAK"
                    return@launch
                }
            }

            val adapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter()
            if (adapter == null || !adapter.isEnabled) {
                addLog("Bluetooth adapter not available or disabled.")
                printStatusState.value = "PRINTER_NOT_FOUND"
                return@launch
            }
            
            val bondedDevices = try { adapter.bondedDevices } catch (e: SecurityException) {
                printStatusState.value = "PERMISSION_DITOLAK"
                return@launch
            }
            
            val deviceExists = bondedDevices.any { it.address.equals(mac, ignoreCase = true) }
            if (!deviceExists) {
                addLog("Printer with MAC $mac is not in the bonded list.")
                printStatusState.value = "PRINTER_NOT_FOUND"
                return@launch
            }

            addLog("Testing thermal connection line to MAC: $mac...")
            isPrintingState.value = true
            printStatusState.value = "PRINTING"
            
            var success = false
            var attempts = 0
            val maxRetry = 3
            var lastError: Exception? = null
            
            while (!success && attempts < maxRetry) {
                attempts++
                addLog("Sending test print (attempt $attempts of $maxRetry)...")
                try {
                    success = EscPosPrinterHelper.printReceiptToBluetoothDevice(
                        macAddress = mac,
                        storeName = "KOMARASA POS TEST",
                        address = "Stasiun Kopi, Bandung",
                        phone = "081234567890",
                        header = "ESC/POS Interface Verification",
                        footer = "Diagnostics: SUCCESS!",
                        cashier = "Sys Diagnostics",
                        paymentMethod = "SELF-TEST",
                        items = listOf(PrintItem("Printer Connectivity", 1, 0L, 0L)),
                        subtotal = 0L,
                        discount = 0L,
                        tax = 0L,
                        total = 0L,
                        received = 0L,
                        change = 0L
                    )
                } catch (e: Exception) {
                    lastError = e
                    if (attempts < maxRetry) {
                        kotlinx.coroutines.delay(1000L)
                    }
                }
            }
            
            isPrintingState.value = false
            if (success) {
                addLog("Test succeeded! Connection confirmed on $mac.")
                printStatusState.value = "SUKSES"
            } else {
                printStatusState.value = "GAGAL"
            }
        }
    }
}
