package id.komarasa.pos.features.settings

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.model.AuditLog
import id.komarasa.pos.data.model.StoreSettings
import id.komarasa.pos.data.repository.PosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PosRepository

    val settingsFlow: StateFlow<StoreSettings>
    val syncLogs = MutableStateFlow<List<String>>(emptyList())

    val scannedDevices = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val isScanning = MutableStateFlow<Boolean>(false)
    val printStatusState = MutableStateFlow<String>("IDLE")
    val isPrintingState = MutableStateFlow<Boolean>(false)

    var roleErrorMessage by mutableStateOf<String?>(null)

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

        settingsFlow = repository.getSettingsFlow().stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = StoreSettings()
        )
    }

    fun addLog(msg: String) {
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        syncLogs.value = listOf("[$stamp] $msg") + syncLogs.value
    }

    fun clearRoleError() {
        roleErrorMessage = null
    }

    fun saveStoreSettings(
        name: String,
        address: String,
        phone: String,
        taxPercent: Double,
        header: String,
        footer: String,
        printerMac: String,
        autoLockMinutes: Int,
        userRole: String,
        username: String
    ): kotlinx.coroutines.Job {
        if (userRole != "ADMIN") {
            roleErrorMessage = "Akses Ditolak: Hanya Admin yang dapat mengubah settings toko."
            return viewModelScope.launch {}
        }
        return viewModelScope.launch {
            val oldSettings = repository.getSettings()
            val newSettings = StoreSettings(
                name = name,
                address = address,
                phone = phone,
                taxRate = taxPercent,
                receiptHeader = header,
                receiptFooter = footer,
                googleSheetsUrl = "",
                autoSyncEnabled = false,
                printerMacAddress = printerMac,
                autoLockTimeoutMinutes = autoLockMinutes
            )
            repository.updateSettings(newSettings)
            
            val oldJson = JSONObject().apply {
                put("name", oldSettings.name)
                put("address", oldSettings.address)
                put("phone", oldSettings.phone)
                put("taxRate", oldSettings.taxRate)
                put("receiptHeader", oldSettings.receiptHeader)
                put("receiptFooter", oldSettings.receiptFooter)
                put("printerMacAddress", oldSettings.printerMacAddress)
                put("autoLockTimeoutMinutes", oldSettings.autoLockTimeoutMinutes)
            }.toString()
            
            val newJson = JSONObject().apply {
                put("name", newSettings.name)
                put("address", newSettings.address)
                put("phone", newSettings.phone)
                put("taxRate", newSettings.taxRate)
                put("receiptHeader", newSettings.receiptHeader)
                put("receiptFooter", newSettings.receiptFooter)
                put("printerMacAddress", newSettings.printerMacAddress)
                put("autoLockTimeoutMinutes", newSettings.autoLockTimeoutMinutes)
            }.toString()
            
            addLog("System Store settings updated successfully.")
            repository.insertAuditLog(
                AuditLog(
                    timestamp = System.currentTimeMillis(),
                    userId = null,
                    username = username,
                    role = userRole,
                    eventType = "STORE_SETTINGS_CHANGE",
                    description = "Store settings updated.",
                    dataBefore = oldJson,
                    dataAfter = newJson
                )
            )
        }
    }

    fun startBluetoothScan(context: Context) {
        BluetoothPrinterScanner.startBluetoothScan(context, isScanning, scannedDevices, ::addLog)
    }

    fun testBluetoothPrinterConnection(context: Context, mac: String): kotlinx.coroutines.Job {
        return BluetoothPrinterScanner.testBluetoothPrinterConnection(
            context, mac, isPrintingState, printStatusState, ::addLog, viewModelScope
        )
    }
}
