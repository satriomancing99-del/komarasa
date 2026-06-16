package id.komarasa.pos.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String, // format: "TXN-{timestamp}"
    val timestamp: Long,
    val cashierName: String,
    val paymentMethod: String, // "CASH", "QRIS", "BANK_TRANSFER", "E_WALLET"
    val subtotal: Long,
    val discount: Long,
    val tax: Long,
    val total: Long,
    val amountPaid: Long,
    val change: Long,
    val itemsJson: String, // JSON array of CartItem representation
    val isSynced: Boolean = false
) {
    init {
        require(discount >= 0) { "Diskon tidak boleh negatif." }
        require(discount <= subtotal) { "Diskon tidak boleh lebih besar dari subtotal." }
        require(tax >= 0) { "Pajak tidak boleh negatif." }
        require(total >= 0) { "Total tidak boleh negatif." }
    }
}
