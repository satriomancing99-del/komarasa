package id.komarasa.pos.features.transactions

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.model.AuditLog
import id.komarasa.pos.data.model.StoreSettings
import id.komarasa.pos.data.model.TransactionEntity
import id.komarasa.pos.data.repository.PosRepository
import id.komarasa.pos.features.pos.ReceiptPrintParams
import id.komarasa.pos.printer.EscPosPrinterHelper
import id.komarasa.pos.printer.PrintItem
import id.komarasa.pos.printer.ReceiptFormatter
import id.komarasa.pos.util.ErrorMapper
import id.komarasa.pos.util.ResultState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.IOException
import java.util.Calendar

class TransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PosRepository

    val transactionsFlow: StateFlow<List<TransactionEntity>>
    val settingsFlow: StateFlow<StoreSettings>

    var showReceiptReceiptText by mutableStateOf<String?>(null)
    var showDebugPrinterTrace by mutableStateOf<String?>(null)
    var lastReceiptParams by mutableStateOf<ReceiptPrintParams?>(null)

    var roleErrorMessage by mutableStateOf<String?>(null)
    var exportState by mutableStateOf<ResultState<Unit>>(ResultState.Idle)
        private set

    private var isGeneratingPdf = false

    init {
        val database = AppDatabase.getDatabase(application)
        repository = PosRepository(
            database.productDao(),
            database.transactionDao(),
            database.storeSettingsDao(),
            database.userDao(),
            database.categoryDao(),
            database.auditLogDao()
        )

        transactionsFlow = repository.allTransactions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )
        settingsFlow = repository.getSettingsFlow().stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = StoreSettings()
        )
    }

    fun clearRoleError() {
        roleErrorMessage = null
    }

    fun clearExportState() {
        exportState = ResultState.Idle
    }

    fun prepareReprintReceiptText(transaction: TransactionEntity, userRole: String, username: String): kotlinx.coroutines.Job {
        if (userRole != "ADMIN") {
            val todayStart = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            if (!transaction.cashierName.equals(username, ignoreCase = true) || transaction.timestamp < todayStart) {
                roleErrorMessage = "Akses Ditolak: Anda hanya dapat mencetak ulang transaksi Anda sendiri pada hari ini."
                return viewModelScope.launch {}
            }
        }
        return viewModelScope.launch {
            val activeSettings = settingsFlow.value
            val printList = mutableListOf<PrintItem>()
            
            try {
                val jsonArr = JSONArray(transaction.itemsJson)
                for (i in 0 until jsonArr.length()) {
                    val obj = jsonArr.getJSONObject(i)
                    val price = obj.optLong("price", 0L)
                    val qty = obj.optInt("quantity", 0)
                    printList.add(
                        PrintItem(
                            name = obj.optString("name", "F&B Item"),
                            quantity = qty,
                            price = price,
                            subtotal = price * qty
                        )
                    )
                }
            } catch (e: Exception) {
                // Fail-safe
            }

            showReceiptReceiptText = ReceiptFormatter.createReceiptPreviewText(
                storeName = activeSettings.name,
                address = activeSettings.address,
                phone = activeSettings.phone,
                header = activeSettings.receiptHeader,
                footer = activeSettings.receiptFooter,
                cashier = transaction.cashierName,
                paymentMethod = transaction.paymentMethod,
                items = printList,
                subtotal = transaction.subtotal,
                discount = transaction.discount,
                tax = transaction.tax,
                total = transaction.total,
                received = transaction.amountPaid,
                change = transaction.change
            )
            lastReceiptParams = ReceiptPrintParams(
                storeName = activeSettings.name,
                address = activeSettings.address,
                phone = activeSettings.phone,
                header = activeSettings.receiptHeader,
                footer = activeSettings.receiptFooter,
                cashier = transaction.cashierName,
                paymentMethod = transaction.paymentMethod,
                items = printList,
                subtotal = transaction.subtotal,
                discount = transaction.discount,
                tax = transaction.tax,
                total = transaction.total,
                received = transaction.amountPaid,
                change = transaction.change
            )
            showDebugPrinterTrace = EscPosPrinterHelper.getDebugEscPosCommandTraces()
            repository.insertAuditLog(
                AuditLog(
                    timestamp = System.currentTimeMillis(),
                    userId = null,
                    username = username,
                    role = userRole,
                    eventType = "REPRINT_RECEIPT",
                    description = "Reprint receipt for transaction '${transaction.id}'."
                )
            )
        }
    }

    fun exportSalesHistoryToPdf(context: Context, userRole: String, username: String): kotlinx.coroutines.Job {
        if (userRole != "ADMIN") {
            val errorMsg = "Akses Ditolak: Hanya Admin yang dapat mengekspor laporan penjualan."
            roleErrorMessage = errorMsg
            exportState = ResultState.Error(errorMsg)
            return viewModelScope.launch {}
        }
        if (isGeneratingPdf) return viewModelScope.launch {}
        isGeneratingPdf = true
        exportState = ResultState.Loading
        
        return viewModelScope.launch {
            try {
                val currentSettings = settingsFlow.value
                val txns = transactionsFlow.value
                val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
                val filteredTxns = txns.filter { it.timestamp >= thirtyDaysAgo }
                
                if (filteredTxns.isEmpty()) {
                    val friendlyMsg = "Tidak ada transaksi dalam 30 hari terakhir untuk diekspor."
                    exportState = ResultState.Error(friendlyMsg)
                    Toast.makeText(context, friendlyMsg, Toast.LENGTH_LONG).show()
                    return@launch
                }
                
                val success = SalesPdfReportGenerator.exportSalesHistoryToPdf(context, filteredTxns, currentSettings)
                if (success) {
                    exportState = ResultState.Success(Unit)
                } else {
                    throw IOException("Gagal membuat laporan PDF.")
                }
            } catch (e: Exception) {
                val friendlyMessage = ErrorMapper.toFriendlyMessage(e)
                exportState = ResultState.Error(friendlyMessage, e)
                Toast.makeText(context, friendlyMessage, Toast.LENGTH_LONG).show()
            } finally {
                isGeneratingPdf = false
            }
        }
    }
}
