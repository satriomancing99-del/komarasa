package id.komarasa.pos.features.pos

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.dao.StockDeduction
import id.komarasa.pos.data.model.CartItem
import id.komarasa.pos.data.model.StoreSettings
import id.komarasa.pos.data.model.TransactionEntity
import id.komarasa.pos.data.model.AuditLog
import id.komarasa.pos.data.repository.PosRepository
import id.komarasa.pos.printer.EscPosPrinterHelper
import id.komarasa.pos.printer.PrintItem
import id.komarasa.pos.printer.ReceiptFormatter
import id.komarasa.pos.util.ErrorMapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class CheckoutViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PosRepository
    val settingsFlow: StateFlow<StoreSettings>
    val printStatusState = MutableStateFlow("IDLE")
    var selectedPaymentMethod by mutableStateOf("CASH")
    var cashReceivedInput by mutableStateOf("")
    var discountInput by mutableStateOf("")
    var checkoutErrorMessage by mutableStateOf<String?>(null)
        private set
    var showReceiptReceiptText by mutableStateOf<String?>(null)
    var showDebugPrinterTrace by mutableStateOf<String?>(null)
    var lastReceiptParams by mutableStateOf<ReceiptPrintParams?>(null)
    private var isPrinting = false

    init {
        val database = AppDatabase.getDatabase(application)
        repository = PosRepository(
            database.productDao(), database.transactionDao(), database.storeSettingsDao(),
            database.userDao(), database.categoryDao(), database.auditLogDao()
        )
        settingsFlow = repository.getSettingsFlow().stateIn(
            scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = StoreSettings()
        )
    }

    fun clearCheckoutError() { checkoutErrorMessage = null }

    fun processCheckout(cartItems: List<CartItem>, cashierName: String, onClearCart: () -> Unit): Boolean {
        if (cartItems.isEmpty()) return false
        val subtotal = cartItems.sumOf { it.subtotal }
        val discount = (discountInput.toDoubleOrNull() ?: 0.0).toLong()

        if (discount < 0) {
            checkoutErrorMessage = "Diskon tidak boleh negatif."
            return false
        }
        if (discount > subtotal) {
            checkoutErrorMessage = "Diskon tidak boleh lebih besar dari subtotal."
            return false
        }

        val activeSettings = settingsFlow.value
        val taxRate = activeSettings.taxRate
        val tax = Math.round((subtotal - discount) * (taxRate / 100.0))
        if (tax < 0) {
            checkoutErrorMessage = "Pajak tidak boleh negatif."
            return false
        }

        val finalTotal = (subtotal - discount) + tax
        if (finalTotal < 0) {
            checkoutErrorMessage = "Total tidak boleh negatif."
            return false
        }

        val cashPaid = if (selectedPaymentMethod == "CASH") {
            (cashReceivedInput.toDoubleOrNull() ?: finalTotal.toDouble()).toLong()
        } else {
            finalTotal
        }

        if (cashPaid < finalTotal) return false

        val change = cashPaid - finalTotal
        val timestamp = System.currentTimeMillis()
        val secureSuffix = UUID.randomUUID().toString().substring(0, 8).uppercase()
        val txnId = "TXN-$timestamp-$secureSuffix"

        val cartJsonArray = JSONArray()
        for (item in cartItems) {
            cartJsonArray.put(JSONObject().apply {
                put("productId", item.product.id)
                put("name", item.product.name)
                put("price", item.product.price)
                put("quantity", item.quantity)
                put("note", item.note)
            })
        }

        viewModelScope.launch {
            val deductions = cartItems.map { StockDeduction(it.product.id, it.quantity) }
            val entity = TransactionEntity(
                id = txnId, timestamp = timestamp, cashierName = cashierName, paymentMethod = selectedPaymentMethod,
                subtotal = subtotal, discount = discount, tax = tax, total = finalTotal, amountPaid = cashPaid,
                change = change, itemsJson = cartJsonArray.toString(), isSynced = false
            )

            try {
                repository.executeCheckoutTransaction(entity, deductions)
                val printList = cartItems.map { PrintItem(it.product.name, it.quantity, it.product.price, it.subtotal) }
                showReceiptReceiptText = ReceiptFormatter.createReceiptPreviewText(
                    activeSettings.name, activeSettings.address, activeSettings.phone, activeSettings.receiptHeader,
                    activeSettings.receiptFooter, cashierName, selectedPaymentMethod, printList,
                    subtotal, discount, tax, finalTotal, cashPaid, change
                )
                lastReceiptParams = ReceiptPrintParams(
                    activeSettings.name, activeSettings.address, activeSettings.phone, activeSettings.receiptHeader,
                    activeSettings.receiptFooter, cashierName, selectedPaymentMethod, printList,
                    subtotal, discount, tax, finalTotal, cashPaid, change
                )
                showDebugPrinterTrace = EscPosPrinterHelper.getDebugEscPosCommandTraces()

                val txnJson = JSONObject().apply {
                    put("id", entity.id)
                    put("cashierName", entity.cashierName)
                    put("paymentMethod", entity.paymentMethod)
                    put("subtotal", entity.subtotal)
                    put("discount", entity.discount)
                    put("tax", entity.tax)
                    put("total", entity.total)
                    put("itemsJson", entity.itemsJson)
                }.toString()
                repository.insertAuditLog(
                    AuditLog(
                        timestamp = System.currentTimeMillis(), userId = null, username = cashierName, role = null,
                        eventType = "CHECKOUT", description = "Checkout transaction '${entity.id}' completed. Total: ${entity.total}.",
                        dataAfter = txnJson
                    )
                )

                checkoutErrorMessage = null
                discountInput = ""
                cashReceivedInput = ""
                onClearCart()
            } catch (e: Exception) {
                checkoutErrorMessage = ErrorMapper.toFriendlyMessage(e)
            }
        }
        return true
    }

    fun triggerPhysicalBluetoothPrint(context: Context): kotlinx.coroutines.Job {
        return viewModelScope.launch {
            if (isPrinting) return@launch
            val params = lastReceiptParams ?: return@launch
            val activeSettings = settingsFlow.value
            val mac = activeSettings.printerMacAddress
            
            isPrinting = true
            CheckoutPrinterHelper.printReceipt(context, params, mac, printStatusState)
            isPrinting = false
        }
    }
}
