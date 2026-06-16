package id.komarasa.pos.data.repository

import id.komarasa.pos.data.dao.ProductDao
import id.komarasa.pos.data.dao.TransactionDao
import id.komarasa.pos.data.dao.StoreSettingsDao
import id.komarasa.pos.data.dao.UserDao
import id.komarasa.pos.data.dao.CategoryDao
import id.komarasa.pos.data.dao.AuditLogDao
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.data.model.TransactionEntity
import id.komarasa.pos.data.model.StoreSettings
import id.komarasa.pos.data.model.User
import id.komarasa.pos.data.model.CategoryEntity
import id.komarasa.pos.data.model.AuditLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

import id.komarasa.pos.data.dao.StockDeduction

class PosRepository(
    private val productDao: ProductDao,
    private val transactionDao: TransactionDao,
    private val storeSettingsDao: StoreSettingsDao,
    private val userDao: UserDao,
    private val categoryDao: CategoryDao,
    private val auditLogDao: AuditLogDao
) {
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val lowStockProducts: Flow<List<Product>> = productDao.getLowStockProducts()
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    val allCategories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()
    val allAuditLogs: Flow<List<AuditLog>> = auditLogDao.getAllAuditLogs()

    fun getSettingsFlow(): Flow<StoreSettings> {
        return storeSettingsDao.getSettingsFlow().map { it ?: StoreSettings() }
    }

    suspend fun getSettings(): StoreSettings {
        return storeSettingsDao.getSettings() ?: StoreSettings()
    }

    suspend fun updateSettings(settings: StoreSettings) {
        storeSettingsDao.insertOrUpdateSettings(settings)
    }

    suspend fun insertProduct(product: Product) {
        productDao.insertProduct(product)
    }

    suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product)
    }

    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
    }

    suspend fun getProductById(id: Int): Product? {
        return productDao.getProductById(id)
    }

    suspend fun insertTransaction(transaction: TransactionEntity) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun executeCheckoutTransaction(
        transaction: TransactionEntity,
        deductions: List<StockDeduction>
    ) {
        transactionDao.executeCheckoutTransaction(transaction, deductions, productDao)
    }

    suspend fun getUnsyncedTransactions(): List<TransactionEntity> {
        return transactionDao.getUnsyncedTransactions()
    }

    suspend fun markTransactionAsSynced(id: String) {
        transactionDao.markAsSynced(id)
    }

    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user)
    }

    suspend fun insertAuditLog(log: AuditLog) {
        auditLogDao.insertAuditLog(log)
    }

    suspend fun getUserByUsername(username: String): User? {
        return userDao.getUserByUsername(username)
    }

    suspend fun insertCategory(name: String) {
        categoryDao.insertCategory(CategoryEntity(name))
    }

    suspend fun deleteCategory(name: String) {
        categoryDao.deleteCategory(CategoryEntity(name))
    }

    suspend fun renameCategory(oldName: String, newName: String) {
        categoryDao.renameCategory(oldName, newName, productDao)
    }

    // Deducts stock for each item in the transaction
    suspend fun processStockDeduction(productId: Int, quantity: Int) {
        productDao.reduceStock(productId, quantity)
    }

    // Self-population logic to provide a ready-configured F&B experience upon initial boot
    suspend fun initializeDefaultDataIfNeeded() {
        val categoriesCount = allCategories.map { it.size }.firstOrNull() ?: 0
        if (categoriesCount == 0) {
            val defaultCategories = listOf("Food", "Beverage", "Snack")
            for (cat in defaultCategories) {
                categoryDao.insertCategory(CategoryEntity(cat))
            }
        }

        val currentProducts = allProducts.map { it.size }.firstOrNull() ?: 0
        if (currentProducts == 0) {
            val defaultProducts = listOf(
                Product(name = "Nasi Goreng Koma", category = "Food", price = 25000L, stock = 50, lowStockThreshold = 5),
                Product(name = "Mie Goreng Koma", category = "Food", price = 22000L, stock = 40, lowStockThreshold = 5),
                Product(name = "Ayam Bakar Madu", category = "Food", price = 28000L, stock = 30, lowStockThreshold = 5),
                Product(name = "Es Kopi Susu Aren", category = "Beverage", price = 18000L, stock = 120, lowStockThreshold = 10),
                Product(name = "Strawberry Macchiato", category = "Beverage", price = 24000L, stock = 4, lowStockThreshold = 5), // will alert low stock (4 <= 5)
                Product(name = "Teh Manis Melati Dingin", category = "Beverage", price = 6000L, stock = 150, lowStockThreshold = 10),
                Product(name = "Kentang Goreng Keju", category = "Snack", price = 15000L, stock = 28, lowStockThreshold = 5),
                Product(name = "Pisang Crispy Keju Coklat", category = "Snack", price = 14000L, stock = 22, lowStockThreshold = 5)
            )
            for (p in defaultProducts) {
                productDao.insertProduct(p)
            }
        }


        val settings = storeSettingsDao.getSettings()
        if (settings == null) {
            storeSettingsDao.insertOrUpdateSettings(StoreSettings())
        }
    }
}
