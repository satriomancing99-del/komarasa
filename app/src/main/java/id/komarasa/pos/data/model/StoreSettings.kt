package id.komarasa.pos.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "store_settings")
data class StoreSettings(
    @PrimaryKey val id: Int = 1, // Only 1 row ever
    val name: String = "KomaRasa F&B",
    val address: String = "Jl. Kopi No. 42, Bandung",
    val phone: String = "081234567890",
    val taxRate: Double = 10.0, // in %
    val receiptHeader: String = "Welcome to KomaRasa!",
    val receiptFooter: String = "Thank you for dining with us!",
    val googleSheetsUrl: String = "", // Google Sheets script / connection URL
    val autoSyncEnabled: Boolean = false,
    val printerMacAddress: String = "00:11:22:33:44:55",
    val autoLockTimeoutMinutes: Int = 0 // 0 = Disabled, 1, 3, 5, 10, etc.
)
