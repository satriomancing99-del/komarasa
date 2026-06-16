package id.komarasa.pos.features.pos

import android.content.Context
import id.komarasa.pos.printer.EscPosPrinterHelper
import kotlinx.coroutines.flow.MutableStateFlow

object CheckoutPrinterHelper {

    suspend fun printReceipt(
        context: Context,
        params: ReceiptPrintParams,
        macAddress: String,
        printStatusState: MutableStateFlow<String>
    ): Boolean {
        if (macAddress.isBlank() || macAddress == "00:11:22:33:44:55") {
            printStatusState.value = "PRINTER_NOT_FOUND"
            return false
        }
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val connect = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT)
            if (connect != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                printStatusState.value = "PERMISSION_DITOLAK"
                return false
            }
        }

        val adapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter()
        if (adapter == null || !adapter.isEnabled) {
            printStatusState.value = "PRINTER_NOT_FOUND"
            return false
        }
        
        val bondedDevices = try {
            adapter.bondedDevices
        } catch (e: SecurityException) {
            printStatusState.value = "PERMISSION_DITOLAK"
            return false
        }
        
        val deviceExists = bondedDevices.any { it.address.equals(macAddress, ignoreCase = true) }
        if (!deviceExists) {
            printStatusState.value = "PRINTER_NOT_FOUND"
            return false
        }

        printStatusState.value = "PRINTING"
        
        var success = false
        var attempts = 0
        val maxRetry = 3
        var lastError: Exception? = null
        
        while (!success && attempts < maxRetry) {
            attempts++
            try {
                success = EscPosPrinterHelper.printReceiptToBluetoothDevice(
                    macAddress = macAddress,
                    storeName = params.storeName,
                    address = params.address,
                    phone = params.phone,
                    header = params.header,
                    footer = params.footer,
                    cashier = params.cashier,
                    paymentMethod = params.paymentMethod,
                    items = params.items,
                    subtotal = params.subtotal,
                    discount = params.discount,
                    tax = params.tax,
                    total = params.total,
                    received = params.received,
                    change = params.change
                )
            } catch (e: Exception) {
                lastError = e
                if (attempts < maxRetry) {
                    kotlinx.coroutines.delay(1000L)
                }
            }
        }
        
        if (success) {
            printStatusState.value = "SUKSES"
        } else {
            printStatusState.value = "GAGAL"
        }
        return success
    }
}
