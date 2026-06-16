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
class CheckoutTransactionValidationTest {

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
    fun testCheckoutMultipleItemsSuccess() = runBlocking {
        val prodA = Product(id = 1, name = "Product A", category = "Beverage", price = 10000L, stock = 10)
        val prodB = Product(id = 2, name = "Product B", category = "Snack", price = 5000L, stock = 10)
        productDao.insertProduct(prodA)
        productDao.insertProduct(prodB)

        val transaction = TransactionEntity(
            id = "TXN-MULTI-123", timestamp = System.currentTimeMillis(), cashierName = "kasir1", paymentMethod = "CASH",
            subtotal = 15000L, discount = 0L, tax = 1500L, total = 16500L, amountPaid = 20000L, change = 3500L, itemsJson = "[]"
        )
        val deductions = listOf(
            StockDeduction(productId = 1, quantity = 3),
            StockDeduction(productId = 2, quantity = 4)
        )
        transactionDao.executeCheckoutTransaction(transaction, deductions, productDao)

        val updatedProdA = productDao.getAllProducts().first().find { it.id == 1 }
        assertEquals(7, updatedProdA!!.stock)
        val updatedProdB = productDao.getAllProducts().first().find { it.id == 2 }
        assertEquals(6, updatedProdB!!.stock)

        val allTxns = transactionDao.getAllTransactions().first()
        assertEquals(1, allTxns.size)
    }

    @Test
    fun testTransactionEntityValidations() {
        try {
            TransactionEntity(
                id = "TXN-TEST-1", timestamp = System.currentTimeMillis(), cashierName = "kasir1", paymentMethod = "CASH",
                subtotal = 10000L, discount = -500L, tax = 1000L, total = 10500L, amountPaid = 15000L, change = 4500L, itemsJson = "[]"
            )
            fail("Should have thrown IllegalArgumentException due to negative discount")
        } catch (e: IllegalArgumentException) {
            assertEquals("Diskon tidak boleh negatif.", e.message)
        }

        try {
            TransactionEntity(
                id = "TXN-TEST-2", timestamp = System.currentTimeMillis(), cashierName = "kasir1", paymentMethod = "CASH",
                subtotal = 10000L, discount = 12000L, tax = 1000L, total = 0L, amountPaid = 15000L, change = 15000L, itemsJson = "[]"
            )
            fail("Should have thrown IllegalArgumentException due to discount exceeding subtotal")
        } catch (e: IllegalArgumentException) {
            assertEquals("Diskon tidak boleh lebih besar dari subtotal.", e.message)
        }
    }

    @Test
    fun testTaxCalculationLongRounding() {
        val subtotal = 25000L
        val discount = 1500L
        val taxRate = 10.0
        val tax = Math.round((subtotal - discount) * (taxRate / 100.0))
        assertEquals(2350L, tax)
    }
}
