package id.komarasa.pos

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.model.Product
import id.komarasa.pos.data.model.User
import id.komarasa.pos.security.PinHasher
import id.komarasa.pos.features.auth.AuthViewModel
import id.komarasa.pos.features.settings.BackupViewModel
import id.komarasa.pos.features.products.ProductViewModel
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
class BackupRestoreTest {

    private lateinit var context: Context
    private lateinit var authViewModel: AuthViewModel
    private lateinit var backupViewModel: BackupViewModel
    private lateinit var productViewModel: ProductViewModel
    private lateinit var db: AppDatabase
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
        authViewModel = AuthViewModel(app)
        backupViewModel = BackupViewModel(app)
        productViewModel = ProductViewModel(app)
    }

    @After
    fun tearDown() {
        AppDatabase.closeDatabase()
        val dbFile = context.getDatabasePath("komarasa_pos_db")
        if (dbFile.exists()) dbFile.delete()
        Dispatchers.resetMain()
    }

    private suspend fun registerAndLogin(username: String, role: String, pin: String) {
        val salt = PinHasher.generateSalt()
        val hashedPin = PinHasher.hashPin(pin, salt)
        val user = User(username = username, role = role, passwordHash = hashedPin, salt = salt)
        db.userDao().insertUser(user)
        val success = authViewModel.selectUserRole(username, pin)
        assertTrue("Login failed for $username", success)
    }

    private suspend fun waitForCondition(timeoutMs: Long = 5000, condition: suspend () -> Boolean) {
        val start = System.currentTimeMillis()
        while (!condition() && System.currentTimeMillis() - start < timeoutMs) {
            delay(20)
        }
    }

    @Test
    fun testCashierBlockedFromBackupAndExport() {
        runBlocking {
            registerAndLogin("kasir1", "CASHIER", "123456")
            val tempFile = File.createTempFile("test_export", ".csv", context.cacheDir)
            val uri = Uri.fromFile(tempFile)

            var called = false
            backupViewModel.exportToCsv(context, uri, "CASHIER", "products", {}) { success, msg ->
                assertFalse(success)
                assertTrue(msg.startsWith("Akses Ditolak"))
                called = true
            }
            waitForCondition { called }
            assertTrue(called)

            called = false
            backupViewModel.backupDatabase(context, uri, "CASHIER", {}) { success, msg ->
                assertFalse(success)
                assertTrue(msg.startsWith("Akses Ditolak"))
                called = true
            }
            waitForCondition { called }
            assertTrue(called)

            called = false
            backupViewModel.restoreDatabase(context, uri, "CASHIER", {}) { success, msg ->
                assertFalse(success)
                assertTrue(msg.startsWith("Akses Ditolak"))
                called = true
            }
            waitForCondition { called }
            assertTrue(called)

            tempFile.delete()
        }
    }

    @Test
    fun testAdminCanBackupAndCsvExport() {
        runBlocking {
            registerAndLogin("admin1", "ADMIN", "654321")
            val product = Product(id = 1, name = "Kopi Susu Aren", category = "Beverage", price = 15000L, stock = 100)
            db.productDao().insertProduct(product)
            waitForCondition { productViewModel.productsFlow.value.any { it.name == "Kopi Susu Aren" } }

            val tempCsvFile = File.createTempFile("products_export", ".csv", context.cacheDir)
            val uri = Uri.fromFile(tempCsvFile)

            var called = false
            backupViewModel.exportToCsv(context, uri, "ADMIN", "products", {}) { success, _ ->
                assertTrue(success)
                called = true
            }
            waitForCondition { called }
            assertTrue(called)

            val csvLines = tempCsvFile.readLines()
            assertTrue(csvLines.size >= 2)
            assertEquals("ID,Name,Category,Price,Stock,LowStockThreshold", csvLines[0])
            assertTrue(csvLines[1].contains("Kopi Susu Aren"))
            assertTrue(csvLines[1].contains("15000"))

            tempCsvFile.delete()
        }
    }

    @Test
    fun testDatabaseValidationSucceedsForValidDbAndFailsForInvalid() {
        runBlocking {
            registerAndLogin("admin1", "ADMIN", "654321")

            val badFile = File.createTempFile("bad_backup", ".db", context.cacheDir)
            badFile.writeText("Corrupt dummy database file content")
            val badUri = Uri.fromFile(badFile)

            val isValidBad = backupViewModel.validateDatabaseBackup(context, badUri)
            assertFalse(isValidBad)
            badFile.delete()

            val goodFile = File.createTempFile("good_backup", ".db", context.cacheDir)
            val goodUri = Uri.fromFile(goodFile)

            var backupDone = false
            backupViewModel.backupDatabase(context, goodUri, "ADMIN", {}) { success, _ ->
                assertTrue(success)
                backupDone = true
            }
            waitForCondition { backupDone }
            assertTrue(backupDone)

            val isValidGood = backupViewModel.validateDatabaseBackup(context, goodUri)
            assertTrue(isValidGood)
            goodFile.delete()
        }
    }
}
