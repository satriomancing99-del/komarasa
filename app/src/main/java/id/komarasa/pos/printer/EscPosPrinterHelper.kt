package id.komarasa.pos.printer

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import id.komarasa.pos.util.CurrencyFormatter
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

object EscPosPrinterHelper {

    // ESC/POS Command Constants
    val ESC_ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)
    val ESC_ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01)
    val ESC_ALIGN_RIGHT = byteArrayOf(0x1B, 0x61, 0x02)
    
    val ESC_FONT_NORMAL = byteArrayOf(0x1B, 0x21, 0x00)
    val ESC_FONT_BOLD = byteArrayOf(0x1B, 0x21, 0x08)
    val ESC_FONT_DOUBLE_HEIGHT = byteArrayOf(0x1B, 0x21, 0x10)
    val ESC_FONT_DOUBLE_WIDTH = byteArrayOf(0x1B, 0x21, 0x20)
    val ESC_FONT_LARGE = byteArrayOf(0x1B, 0x21, 0x30) // Combined Large

    val ESC_INITIALIZE = byteArrayOf(0x1B, 0x40)
    val ESC_FEED_AND_CUT = byteArrayOf(0x1D, 0x56, 0x41, 0x03) // GS V A 3 feeds and cuts

    // Standard SPP UUID for Bluetooth serial board connection
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    /**
     * Physical Connection Example: Connects to a physical thermal Bluetooth printer,
     * formats the receipt using exact ESC/POS command bytes, streams the data, and closes.
     */
    suspend fun printReceiptToBluetoothDevice(
        macAddress: String,
        storeName: String,
        address: String,
        phone: String,
        header: String,
        footer: String,
        cashier: String,
        paymentMethod: String,
        items: List<PrintItem>,
        subtotal: Long,
        discount: Long,
        tax: Long,
        total: Long,
        received: Long,
        change: Long
    ): Boolean = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        var socket: BluetoothSocket? = null
        var outputStream: OutputStream? = null

        try {
            val bluetoothAdapter: BluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
                ?: return@withContext false
            
            if (!bluetoothAdapter.isEnabled) return@withContext false
            
            val device: BluetoothDevice = bluetoothAdapter.getRemoteDevice(macAddress)
            
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            bluetoothAdapter.cancelDiscovery()
            try {
                kotlinx.coroutines.withTimeout(5000L) {
                    socket.connect()
                }
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                try { socket?.close() } catch (ex: IOException) {}
                throw IOException("Printer connection timed out.")
            }
            
            outputStream = socket.outputStream

            // 1. Initialize printer state
            outputStream.write(ESC_INITIALIZE)

            // 2. Logo/Header (Centered and Bold Sized)
            outputStream.write(ESC_ALIGN_CENTER)
            outputStream.write(ESC_FONT_LARGE)
            outputStream.write(("$storeName\n").toByteArray())
            
            outputStream.write(ESC_FONT_NORMAL)
            outputStream.write(("$address\n").toByteArray())
            outputStream.write(("Tel: $phone\n").toByteArray())
            outputStream.write(("$header\n").toByteArray())
            outputStream.write(("--------------------------------\n").toByteArray())

            // 3. Metadata (Left aligned)
            outputStream.write(ESC_ALIGN_LEFT)
            outputStream.write(("Cashier: $cashier\n").toByteArray())
            outputStream.write(("Pay Method: $paymentMethod\n").toByteArray())
            outputStream.write(("--------------------------------\n").toByteArray())

            // 4. Cart Items (Aligned columns)
            outputStream.write(ESC_ALIGN_LEFT)
            for (item in items) {
                val nameLines = ReceiptFormatter.wrapText(item.name, 32)
                for (line in nameLines) {
                    outputStream.write(("$line\n").toByteArray())
                }
                
                val qtyStr = "  ${item.quantity} x ${CurrencyFormatter.formatRupiah(item.price)}"
                val totalStr = CurrencyFormatter.formatRupiah(item.subtotal)
                val spaceCount = 32 - qtyStr.length - totalStr.length
                val paddedSpaces = if (spaceCount > 0) " ".repeat(spaceCount) else " "
                
                outputStream.write(("$qtyStr$paddedSpaces$totalStr\n").toByteArray())
            }
            outputStream.write(("--------------------------------\n").toByteArray())

            // 5. Calculations
            outputStream.write(ESC_ALIGN_LEFT)
            
            fun writeLine(label: String, amountStr: String) {
                val spaceCount = 32 - label.length - amountStr.length
                val paddedSpaces = if (spaceCount > 0) " ".repeat(spaceCount) else " "
                outputStream.write(("${label}${paddedSpaces}${amountStr}\n").toByteArray())
            }

            writeLine("Subtotal:", CurrencyFormatter.formatRupiah(subtotal))
            if (discount > 0) {
                writeLine("Discount:", "-" + CurrencyFormatter.formatRupiah(discount))
            }
            writeLine("Tax Rate:", CurrencyFormatter.formatRupiah(tax))
            
            outputStream.write(ESC_FONT_BOLD)
            writeLine("TOTAL PAYMENT:", CurrencyFormatter.formatRupiah(total))
            outputStream.write(ESC_FONT_NORMAL)
            
            writeLine("Cash Received:", CurrencyFormatter.formatRupiah(received))
            writeLine("Change Given:", CurrencyFormatter.formatRupiah(change))
            outputStream.write(("--------------------------------\n").toByteArray())

            // 6. Footer
            outputStream.write(ESC_ALIGN_CENTER)
            outputStream.write(("$footer\n\n\n").toByteArray())
            
            outputStream.write(ESC_FEED_AND_CUT)
            outputStream.flush()
            
            true
        } catch (e: Exception) {
            android.util.Log.e("Printer", "Print error: ${e.message}", e)
            throw e
        } finally {
            try {
                outputStream?.close()
            } catch (e: Exception) {
                // ignore
            }
            try {
                socket?.close()
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    /**
     * Translates coordinates to hex string of exact ESC/POS sequences for visual/educational logs
     */
    fun getDebugEscPosCommandTraces(): String {
        return """
            [ESC/POS Command Traces Enqueued]
            Initialize Printer: 1B 40
            Center Text Align : 1B 61 01
            Set Heading Bold  : 1B 21 30
            Restore Text Align: 1B 61 00
            Restore Font Size : 1B 21 00
            Line Divider Char : (2D)x32
            Set Cashier Text  : 43 61 73 68 69 65 72
            Set Total Bold Size: 1B 21 08
            Feed & Cut Paper  : 1D 56 41 03
            [Transmitted Succesfully: Connection Emulated]
        """.trimIndent()
    }
}
