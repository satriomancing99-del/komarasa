package id.komarasa.pos.data.dao

import androidx.room.*
import id.komarasa.pos.data.model.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE isSynced = 0")
    suspend fun getUnsyncedTransactions(): List<TransactionEntity>

    @Query("UPDATE transactions SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    @Transaction
    suspend fun executeCheckoutTransaction(
        transaction: TransactionEntity,
        deductions: List<StockDeduction>,
        productDao: ProductDao
    ) {
        for (deduction in deductions) {
            val product = productDao.getProductById(deduction.productId)
                ?: throw IllegalArgumentException("Product not found: ID ${deduction.productId}")
            if (product.stock < deduction.quantity) {
                throw IllegalStateException("Stok produk '${product.name}' tidak mencukupi (Tersedia: ${product.stock}, Diminta: ${deduction.quantity})")
            }
        }
        for (deduction in deductions) {
            productDao.reduceStock(deduction.productId, deduction.quantity)
        }
        insertTransaction(transaction)
    }
}
