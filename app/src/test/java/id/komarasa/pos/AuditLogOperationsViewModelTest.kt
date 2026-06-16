package id.komarasa.pos

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.model.AuditLog
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.features.auditlog.AuditLogViewModel
import id.komarasa.pos.features.pos.CartViewModel
import id.komarasa.pos.features.pos.CheckoutViewModel
import id.komarasa.pos.features.products.ProductViewModel
import id.komarasa.pos.features.settings.BackupViewModel
import id.komarasa.pos.features.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AuditLogOperationsViewModelTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var productViewModel: ProductViewModel
    private lateinit var cartViewModel: CartViewModel
    private lateinit var checkoutViewModel: CheckoutViewModel
    private lateinit var settingsViewModel: SettingsViewModel
    private lateinit var backupViewModel: BackupViewModel
    private lateinit var auditLogViewModel: AuditLogViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        context = ApplicationProvider.getApplicationContext()
        AppDatabase.closeDatabase()
        val dbFile = context.getDatabasePath("komarasa_pos_db")
        if (dbFile.exists()) dbFile.delete()
        db = AppDatabase.getDatabase(context)

        val app = ApplicationProvider.getApplicationContext<Application>()
        productViewModel = ProductViewModel(app)
        cartViewModel = CartViewModel(app)
        checkoutViewModel = CheckoutViewModel(app)
        settingsViewModel = SettingsViewModel(app)
        backupViewModel = BackupViewModel(app)
        auditLogViewModel = AuditLogViewModel(app)
    }

    @After
    fun tearDown() {
        AppDatabase.closeDatabase()
        val dbFile = context.getDatabasePath("komarasa_pos_db")
        if (dbFile.exists()) dbFile.delete()
        Dispatchers.resetMain()
    }

    private suspend fun waitForCondition(timeoutMs: Long = 5000, condition: suspend () -> Boolean) {
        val start = System.currentTimeMillis()
        while (!condition() && System.currentTimeMillis() - start < timeoutMs) {
            delay(20)
        }
    }

    @Test
    fun testProductOperationsLogging() {
        runBlocking {
            productViewModel.addProduct("Nasi Padang", "Food", 20000L, 50, 5, "ADMIN", "admin_prod")
            waitForCondition { auditLogViewModel.auditLogsFlow.value.any { it.eventType == "ADD_PRODUCT" } }

            var logs = auditLogViewModel.auditLogsFlow.value
            val addLog = logs.find { it.eventType == "ADD_PRODUCT" }
            assertNotNull(addLog)
            assertTrue(addLog!!.description.contains("Nasi Padang"))

            val product = productViewModel.productsFlow.first().find { it.name == "Nasi Padang" }
            assertNotNull(product)

            productViewModel.editProduct(product!!.id, "Nasi Padang Jumbo", "Food", 25000L, 30, 5, "ADMIN", "admin_prod")
            waitForCondition { auditLogViewModel.auditLogsFlow.value.any { it.eventType == "EDIT_PRODUCT" } }
            logs = auditLogViewModel.auditLogsFlow.value

            assertNotNull(logs.find { it.eventType == "EDIT_PRODUCT" })
            assertEquals("20000", logs.find { it.eventType == "PRICE_CHANGE" }?.dataBefore)
            assertEquals("50", logs.find { it.eventType == "STOCK_CHANGE" }?.dataBefore)

            productViewModel.deleteProduct(product.copy(name = "Nasi Padang Jumbo", price = 25000L, stock = 30), "ADMIN", "admin_prod")
            waitForCondition { auditLogViewModel.auditLogsFlow.value.any { it.eventType == "DELETE_PRODUCT" } }
            assertTrue(auditLogViewModel.auditLogsFlow.value.any { it.eventType == "DELETE_PRODUCT" })
        }
    }

    @Test
    fun testCheckoutLogging() {
        runBlocking {
            val prod = Product(id = 10, name = "Sate Ayam", category = "Food", price = 15000L, stock = 10)
            db.productDao().insertProduct(prod)

            cartViewModel.addToCart(prod)
            cartViewModel.addToCart(prod)
            val success = checkoutViewModel.processCheckout(cartViewModel.activeCart, "cashier_test") {
                cartViewModel.clearCart()
            }
            assertTrue(success)
            waitForCondition { auditLogViewModel.auditLogsFlow.value.any { it.eventType == "CHECKOUT" } }

            val checkoutLog = auditLogViewModel.auditLogsFlow.value.find { it.eventType == "CHECKOUT" }
            assertNotNull(checkoutLog)
            assertTrue(checkoutLog!!.description.contains("completed"))
            assertTrue(checkoutLog.dataAfter!!.contains("Sate Ayam"))
        }
    }

    @Test
    fun testSettingsChangeLogging() {
        runBlocking {
            settingsViewModel.saveStoreSettings("KomaRasa Super", "Bandung", "088", 12.0, "Header", "Footer", "AA:BB", 10, "ADMIN", "admin_set")
            waitForCondition { auditLogViewModel.auditLogsFlow.value.any { it.eventType == "STORE_SETTINGS_CHANGE" } }

            val settingsLog = auditLogViewModel.auditLogsFlow.value.find { it.eventType == "STORE_SETTINGS_CHANGE" }
            assertNotNull(settingsLog)
            assertTrue(settingsLog!!.dataAfter!!.contains("KomaRasa Super"))
        }
    }

    @Test
    fun testBackupAndRestoreLogging() {
        runBlocking {
            val tempFile = File.createTempFile("test_audit_backup", ".db", context.cacheDir)
            val uri = Uri.fromFile(tempFile)

            var backupSuccess = false
            backupViewModel.backupDatabase(context, uri, "ADMIN", {}) { success, _ -> backupSuccess = success }
            waitForCondition { backupSuccess }
            assertTrue(backupSuccess)
            waitForCondition { auditLogViewModel.auditLogsFlow.value.any { it.eventType == "DATABASE_BACKUP" } }

            var restoreSuccess = false
            backupViewModel.restoreDatabase(context, uri, "ADMIN", {}) { success, _ -> restoreSuccess = success }
            waitForCondition { restoreSuccess }
            assertTrue(restoreSuccess)

            val newDb = AppDatabase.getDatabase(context)
            var restoreLogs: List<AuditLog> = emptyList()
            waitForCondition {
                restoreLogs = newDb.auditLogDao().getAllAuditLogs().first()
                restoreLogs.any { it.eventType == "DATABASE_RESTORE" }
            }
            assertNotNull(restoreLogs.find { it.eventType == "DATABASE_RESTORE" })
            tempFile.delete()
        }
    }

    @Test
    fun testAuditLogFilteringFlow() {
        runBlocking {
            val now = System.currentTimeMillis()
            db.auditLogDao().insertAuditLog(AuditLog(timestamp = now, userId = 1, username = "admin", role = "ADMIN", eventType = "ADD_PRODUCT", description = "Add"))
            db.auditLogDao().insertAuditLog(AuditLog(timestamp = now - 3600000, userId = 1, username = "admin", role = "ADMIN", eventType = "PRICE_CHANGE", description = "Price"))
            db.auditLogDao().insertAuditLog(AuditLog(timestamp = now - 86400000, userId = 1, username = "admin", role = "ADMIN", eventType = "CHECKOUT", description = "Checkout"))

            auditLogViewModel.setFilterEventType("PRICE_CHANGE")
            waitForCondition {
                val curr = auditLogViewModel.filteredAuditLogs.value
                curr.any { it.eventType == "PRICE_CHANGE" } && curr.none { it.eventType == "ADD_PRODUCT" }
            }

            auditLogViewModel.setFilterEventType("ALL")
            auditLogViewModel.setFilterDateRange(now - 7200000, now + 1000)
            waitForCondition {
                val curr = auditLogViewModel.filteredAuditLogs.value
                curr.any { it.eventType == "ADD_PRODUCT" } && curr.none { it.eventType == "CHECKOUT" }
            }

            auditLogViewModel.resetFilters()
            waitForCondition { auditLogViewModel.filteredAuditLogs.value.any { it.eventType == "CHECKOUT" } }
        }
    }
}
