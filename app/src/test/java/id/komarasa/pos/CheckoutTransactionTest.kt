package id.komarasa.pos

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.dao.ProductDao
import id.komarasa.pos.data.dao.TransactionDao
import id.komarasa.pos.data.dao.StockDeduction
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.data.model.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class CheckoutTransactionTest {

    private lateinit var db: AppDatabase
    private lateinit var productDao: ProductDao
    private lateinit var transactionDao: TransactionDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        productDao = db.productDao()
        transactionDao = db.transactionDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun testCheckoutSuccess() = runBlocking {
        val product = Product(id = 1, name = "Kopi Susu", category = "Beverage", price = 15000L, stock = 10)
        productDao.insertProduct(product)

        val transaction = TransactionEntity(
            id = "TXN-SUCCESS-123", timestamp = System.currentTimeMillis(), cashierName = "kasir1", paymentMethod = "CASH",
            subtotal = 15000L, discount = 0L, tax = 1500L, total = 16500L, amountPaid = 20000L, change = 3500L, itemsJson = "[]"
        )
        val deductions = listOf(StockDeduction(productId = 1, quantity = 2))
        transactionDao.executeCheckoutTransaction(transaction, deductions, productDao)

        val updatedProduct = productDao.getAllProducts().first().find { it.id == 1 }
        assertNotNull(updatedProduct)
        assertEquals(8, updatedProduct!!.stock)

        val allTxns = transactionDao.getAllTransactions().first()
        assertEquals(1, allTxns.size)
        assertEquals("TXN-SUCCESS-123", allTxns[0].id)
    }

    @Test
    fun testCheckoutStockShortage() = runBlocking {
        val product = Product(id = 1, name = "Kopi Susu", category = "Beverage", price = 15000L, stock = 10)
        productDao.insertProduct(product)

        val transaction = TransactionEntity(
            id = "TXN-SHORTAGE-123", timestamp = System.currentTimeMillis(), cashierName = "kasir1", paymentMethod = "CASH",
            subtotal = 15000L, discount = 0L, tax = 1500L, total = 16500L, amountPaid = 20000L, change = 3500L, itemsJson = "[]"
        )
        val deductions = listOf(StockDeduction(productId = 1, quantity = 11))

        try {
            transactionDao.executeCheckoutTransaction(transaction, deductions, productDao)
            fail("Should have thrown IllegalStateException due to stock shortage")
        } catch (e: IllegalStateException) {
            assertTrue(e.message!!.contains("tidak mencukupi"))
        }

        val updatedProduct = productDao.getAllProducts().first().find { it.id == 1 }
        assertEquals(10, updatedProduct!!.stock)

        val allTxns = transactionDao.getAllTransactions().first()
        assertTrue(allTxns.isEmpty())
    }

    @Test
    fun testCheckoutAtomicityAndRollback() = runBlocking {
        val prodA = Product(id = 1, name = "Product A", category = "Beverage", price = 10000L, stock = 10)
        val prodB = Product(id = 2, name = "Product B", category = "Snack", price = 5000L, stock = 5)
        productDao.insertProduct(prodA)
        productDao.insertProduct(prodB)

        val transaction = TransactionEntity(
            id = "TXN-ROLLBACK-123", timestamp = System.currentTimeMillis(), cashierName = "kasir1", paymentMethod = "CASH",
            subtotal = 15000L, discount = 0L, tax = 1500L, total = 16500L, amountPaid = 20000L, change = 3500L, itemsJson = "[]"
        )
        val deductions = listOf(
            StockDeduction(productId = 1, quantity = 2),
            StockDeduction(productId = 2, quantity = 6)
        )

        try {
            transactionDao.executeCheckoutTransaction(transaction, deductions, productDao)
            fail("Should have thrown IllegalStateException due to stock shortage on Product B")
        } catch (e: IllegalStateException) {
            assertTrue(e.message!!.contains("tidak mencukupi"))
        }

        val updatedProdA = productDao.getAllProducts().first().find { it.id == 1 }
        assertEquals(10, updatedProdA!!.stock)
        val updatedProdB = productDao.getAllProducts().first().find { it.id == 2 }
        assertEquals(5, updatedProdB!!.stock)

        val allTxns = transactionDao.getAllTransactions().first()
        assertTrue(allTxns.isEmpty())
    }
}
